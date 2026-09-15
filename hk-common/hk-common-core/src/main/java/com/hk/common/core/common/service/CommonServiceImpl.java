package com.hk.common.core.common.service;

import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.utils.SpringUtils;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.lang.reflect.Method;
import java.util.*;

/**
 * 系统通用对象服务，负责通过受控反射调用业务 Service。
 *
 * @author hk
 * @date 2026-08-18 10:00:00
 */
@Service
public class CommonServiceImpl implements CommonService {

    /**
     * 对象转换器。
     */
    private final ObjectMapper objectMapper;

    /**
     * 创建通用对象服务。
     *
     * @param objectMapper 对象转换器
     */
    public CommonServiceImpl(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * 根据 DTO 查询并转换为 VO 集合。
     *
     * @param objectClass DTO 类型
     * @param query       DTO 查询参数
     * @return VO 集合
     */
    @Override
    public <V> AjaxResult<List<V>> queryByDto(Class<?> objectClass, Object query) {
        try {
            ResourceMetadata metadata = resolveMetadata(objectClass);
            Object dto = objectMapper.convertValue(query, metadata.dtoClass());
            String methodName = "select" + metadata.operationName() + "List";
            Object result = invokeQuery(metadata.serviceClass(), methodName, dto);
            return AjaxResult.ok(convertList(result, metadata.voClass()));
        } catch (ReflectiveOperationException | IllegalArgumentException exception) {
            return AjaxResult.fail("通用对象查询失败：" + exception.getMessage());
        }
    }

    /**
     * 根据 Map 查询并转换为 VO 集合。
     *
     * @param objectClass DTO 或实体类型
     * @param query       Map 查询参数
     * @return VO 集合
     */
    @Override
    public <V> AjaxResult<List<V>> queryByMap(Class<?> objectClass, Map<String, Object> query) {
        try {
            ResourceMetadata metadata = resolveMetadata(objectClass);
            String methodName = "select" + metadata.operationName() + "List";
            Object result = invokeMapQuery(metadata.serviceClass(), methodName,
                    query, metadata.entityClass());
            return AjaxResult.ok(convertList(result, metadata.voClass()));
        } catch (ReflectiveOperationException | IllegalArgumentException exception) {
            return AjaxResult.fail("通用 Map 查询失败：" + exception.getMessage());
        }
    }

    /**
     * 根据 Map 查询原始对象集合并转换为 Map。
     *
     * @param objectClass DTO 或实体类型
     * @param query       Map 查询参数
     * @return 原始对象 Map 集合
     */
    @Override
    public AjaxResult<List<Map<String, Object>>> queryMapRaw(Class<?> objectClass, Map<String, Object> query) {
        try {
            ResourceMetadata metadata = resolveMetadata(objectClass);
            String methodName = "select" + metadata.operationName() + "List";
            Object result = invokeMapQuery(metadata.serviceClass(), methodName,
                    query, metadata.entityClass());
            List<Map<String, Object>> rows = new ArrayList<>();
            for (Object item : toList(result)) {
                rows.add(objectMapper.convertValue(item, LinkedHashMap.class));
            }
            return AjaxResult.ok(rows);
        } catch (ReflectiveOperationException | IllegalArgumentException exception) {
            return AjaxResult.fail("通用 Map 查询失败：" + exception.getMessage());
        }
    }

    /**
     * 根据主键查询并转换为 VO。
     *
     * @param objectClass DTO 或实体类型
     * @param id          主键
     * @return VO 对象
     */
    @Override
    public <V> AjaxResult<V> getById(Class<?> objectClass, Long id) {
        try {
            ResourceMetadata metadata = resolveMetadata(objectClass);
            String methodName = "select" + metadata.operationName() + "ById";
            Object result = invoke(metadata.serviceClass(), methodName, id, "select", "get");
            V value = result == null ? null : (V) (Object) objectMapper.convertValue(result, metadata.voClass());
            return AjaxResult.ok(value);
        } catch (ReflectiveOperationException | IllegalArgumentException exception) {
            return AjaxResult.fail("通用详情查询失败：" + exception.getMessage());
        }
    }

    /**
     * 根据 DTO 新增业务对象。
     *
     * @param objectClass DTO 类型
     * @param object      新增 DTO
     * @return 是否新增成功
     */
    @Override
    public <T> AjaxResult<Boolean> add(Class<T> objectClass, T object) {
        return invokeDtoCommand(objectClass, object, "insert", "save");
    }

    /**
     * 根据 DTO 修改业务对象。
     *
     * @param objectClass DTO 类型
     * @param object      修改 DTO
     * @return 是否修改成功
     */
    @Override
    public <T> AjaxResult<Boolean> edit(Class<T> objectClass, T object) {
        return invokeDtoCommand(objectClass, object, "update");
    }

    /**
     * 根据主键数组批量删除业务对象。
     *
     * @param objectClass DTO 或实体类型
     * @param ids         主键数组
     * @return 是否删除成功
     */
    @Override
    public AjaxResult<Boolean> remove(Class<?> objectClass, Long[] ids) {
        try {
            ResourceMetadata metadata = resolveMetadata(objectClass);
            String methodName = "delete" + metadata.operationName() + "ByIds";
            Object result = invoke(metadata.serviceClass(), methodName, ids,
                    "delete", "remove");
            return AjaxResult.ok(isSuccessful(result));
        } catch (ReflectiveOperationException | IllegalArgumentException exception) {
            return AjaxResult.fail("通用删除失败：" + exception.getMessage());
        }
    }

    /**
     * 转换 DTO 并调用受控写操作。
     *
     * @param objectClass     DTO 类型
     * @param object          DTO 写操作参数
     * @param allowedPrefixes 允许的方法名前缀
     * @return 是否操作成功
     */
    private AjaxResult<Boolean> invokeDtoCommand(Class<?> objectClass, Object object, String... allowedPrefixes) {
        try {
            ResourceMetadata metadata = resolveMetadata(objectClass);
            Object entity = objectMapper.convertValue(object, metadata.entityClass());
            String methodName = allowedPrefixes[0].equals("update")
                    ? "update" + metadata.operationName() : "insert" + metadata.operationName();
            Object result;
            try {
                result = invoke(metadata.serviceClass(), methodName, entity, allowedPrefixes);
            } catch (NoSuchMethodException exception) {
                if (allowedPrefixes[0].equals("update")) {
                    result = invoke(metadata.serviceClass(), "updateById", entity, allowedPrefixes);
                } else {
                    result = invoke(metadata.serviceClass(), "save", entity, allowedPrefixes);
                }
            }
            return AjaxResult.ok(isSuccessful(result));
        } catch (ReflectiveOperationException | IllegalArgumentException exception) {
            return AjaxResult.fail("通用写操作失败：" + exception.getMessage());
        }
    }

    /**
     * 调用受控的 Service 方法。
     *
     * @param serviceClass    Service 接口类型
     * @param methodName      方法名
     * @param argument        方法入参
     * @param allowedPrefixes 允许的方法名前缀
     * @return 方法返回结果
     * @throws ReflectiveOperationException 反射调用失败时抛出
     */
    private Object invoke(Class<?> serviceClass, String methodName, Object argument,
                          String... allowedPrefixes) throws ReflectiveOperationException {
        validateServiceClass(serviceClass);
        if (!serviceClass.isInterface() || !hasAllowedPrefix(methodName, allowedPrefixes)) {
            throw new IllegalArgumentException("Service 或方法不符合通用调用约束");
        }
        Method method = findMethod(serviceClass, methodName, argument.getClass());
        return method.invoke(SpringUtils.getBean(serviceClass), argument);
    }

    /**
     * 判断方法名是否符合允许的前缀。
     *
     * @param methodName      方法名
     * @param allowedPrefixes 允许的方法名前缀
     * @return 是否允许调用
     */
    private boolean hasAllowedPrefix(String methodName, String... allowedPrefixes) {
        if (methodName == null) {
            return false;
        }
        for (String prefix : allowedPrefixes) {
            if (methodName.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 将 Service 返回值转换为操作成功状态。
     *
     * @param result Service 返回值
     * @return 是否操作成功
     */
    private boolean isSuccessful(Object result) {
        if (result instanceof Boolean value) {
            return value;
        }
        if (result instanceof Number value) {
            return value.longValue() > 0;
        }
        return result != null;
    }

    /**
     * 校验输入对象类型位于业务模块的 domain 包中。
     *
     * @param objectClass 输入对象类型
     */
    private void validateObjectClass(Class<?> objectClass) {
        String packageName = objectClass.getPackageName();
        if (!objectClass.getName().startsWith("com.hk.")
                || (!packageName.contains(".domain") && !packageName.contains(".api.domain"))) {
            throw new IllegalArgumentException("对象类型必须位于 com.hk 业务 domain 包中");
        }
    }

    /**
     * 校验动态解析出的 Service 类型属于业务 Service 包。
     *
     * @param serviceClass Service 接口类型
     */
    private void validateServiceClass(Class<?> serviceClass) {
        if (serviceClass == null || !serviceClass.isInterface()
                || !serviceClass.getName().startsWith("com.hk.")
                || !serviceClass.getPackageName().endsWith(".service")) {
            throw new IllegalArgumentException("Service 类型不符合通用调用约束");
        }
    }

    /**
     * 根据输入对象类型推导实体、VO 和 Service 类型。
     *
     * @param objectClass 输入对象类型
     * @return 对象元数据
     * @throws ClassNotFoundException 类型不存在时抛出
     */
    private ResourceMetadata resolveMetadata(Class<?> objectClass) throws ClassNotFoundException {
        if (objectClass == null) {
            throw new IllegalArgumentException("对象类型不能为空");
        }
        validateObjectClass(objectClass);
        String simpleName = objectClass.getSimpleName()
                .replaceFirst("DTO$", "")
                .replaceFirst("VO$", "");
        String operationName = simpleName;
        String packageName = objectClass.getPackageName();
        String entityPackage = packageName.replace(".dto", "").replace(".vo", "");
        String dtoClassName = entityPackage + ".dto." + simpleName + "DTO";
        String voClassName = entityPackage + ".vo." + simpleName + "VO";
        String modulePackage;
        int apiDomainIndex = packageName.indexOf(".api.domain");
        if (apiDomainIndex >= 0) {
            modulePackage = packageName.substring(0, apiDomainIndex);
            entityPackage = modulePackage + ".domain";
            dtoClassName = entityPackage + ".dto." + simpleName + "DTO";
            voClassName = modulePackage + ".api.domain.vo." + simpleName + "VO";
        } else {
            int domainIndex = entityPackage.indexOf(".domain");
            if (domainIndex < 0) {
                throw new IllegalArgumentException("对象类型必须位于业务 domain 包中");
            }
            modulePackage = entityPackage.substring(0, domainIndex);
        }
        Class<?> entityClass = Class.forName(entityPackage + "." + simpleName);
        Class<?> dtoClass = Class.forName(dtoClassName);
        Class<?> voClass = Class.forName(voClassName);
        Class<?> serviceClass = Class.forName(modulePackage + ".service.I" + simpleName + "Service");
        return new ResourceMetadata(simpleName, operationName, entityClass, dtoClass, voClass, serviceClass);
    }

    /**
     * 校验 Service 类型并反射调用查询方法。
     *
     * @param serviceClass Service 接口类型
     * @param methodName   查询方法名
     * @param argument     查询入参
     * @return 查询结果
     * @throws ReflectiveOperationException 反射调用失败时抛出
     */
    private Object invokeQuery(Class<?> serviceClass, String methodName, Object argument)
            throws ReflectiveOperationException {
        validateServiceClass(serviceClass);
        if (!serviceClass.isInterface() || methodName == null || !methodName.startsWith("select")) {
            throw new IllegalArgumentException("Service 或查询方法不符合通用调用约束");
        }
        Method method = findMethod(serviceClass, methodName, argument.getClass());
        return method.invoke(SpringUtils.getBean(serviceClass), argument);
    }

    /**
     * 调用 Map 查询方法，并兼容尚未提供 Map 重载的旧 Service。
     *
     * @param serviceClass Service 接口类型
     * @param methodName   查询方法名
     * @param params       查询参数
     * @param entityClass  实体类型
     * @return 查询结果
     * @throws ReflectiveOperationException 反射调用失败时抛出
     */
    private Object invokeMapQuery(Class<?> serviceClass, String methodName,
                                  Map<String, Object> params, Class<?> entityClass)
            throws ReflectiveOperationException {
        validateServiceClass(serviceClass);
        if (!serviceClass.isInterface() || methodName == null || !methodName.startsWith("select")) {
            throw new IllegalArgumentException("Service 或查询方法不符合通用调用约束");
        }
        Object service = SpringUtils.getBean(serviceClass);
        try {
            return findMethod(serviceClass, methodName, Map.class).invoke(service, params);
        } catch (NoSuchMethodException exception) {
            Object entity = objectMapper.convertValue(params, entityClass);
            return findMethod(serviceClass, methodName, entityClass).invoke(service, entity);
        }
    }

    /**
     * 查找能够接收指定参数类型的公开方法。
     *
     * @param serviceClass  Service 接口类型
     * @param methodName    方法名
     * @param argumentClass 入参类型
     * @return 匹配的方法
     * @throws NoSuchMethodException 未找到匹配方法时抛出
     */
    private Method findMethod(Class<?> serviceClass, String methodName, Class<?> argumentClass)
            throws NoSuchMethodException {
        for (Method method : serviceClass.getMethods()) {
            if (method.getName().equals(methodName) && method.getParameterCount() == 1
                    && method.getParameterTypes()[0].isAssignableFrom(argumentClass)) {
                return method;
            }
        }
        throw new NoSuchMethodException(serviceClass.getName() + "#" + methodName);
    }

    /**
     * 将查询结果转换为指定 VO 集合。
     *
     * @param result  查询结果
     * @param voClass VO 类型
     * @return VO 集合
     */
    @SuppressWarnings("unchecked")
    private <V> List<V> convertList(Object result, Class<?> voClass) {
        List<V> rows = new ArrayList<>();
        for (Object item : toList(result)) {
            rows.add((V) objectMapper.convertValue(item, voClass));
        }
        return rows;
    }

    /**
     * 统一处理单对象、集合和空查询结果。
     *
     * @param result 查询结果
     * @return 对象列表
     */
    private List<?> toList(Object result) {
        if (result == null) {
            return Collections.emptyList();
        }
        if (result instanceof List<?> list) {
            return list;
        }
        return List.of(result);
    }

    /**
     * 通用对象的反射元数据。
     *
     * @param simpleName    对象简单名称
     * @param operationName Service 方法使用的业务名称
     * @param entityClass   实体类型
     * @param dtoClass      DTO 类型
     * @param voClass       VO 类型
     * @param serviceClass  Service 类型
     */
    private record ResourceMetadata(String simpleName, String operationName, Class<?> entityClass,
                                    Class<?> dtoClass, Class<?> voClass, Class<?> serviceClass) {
    }
}
