package com.hk.common.core.excel.importer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.common.core.annotation.Excel;
import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.core.context.SecurityContextHolder;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.excel.converter.ExcelModelMapper;
import com.hk.common.core.excel.export.ExportStrategy;
import com.hk.common.core.excel.importer.model.ImportResult;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.strategy.ImportStrategy;
import com.hk.common.core.excel.processor.ExcelFieldDefinition;
import com.hk.common.core.excel.processor.ExcelProcessor;
import com.hk.common.core.excel.processor.ExcelProcessorType;
import com.hk.common.core.excel.processor.UseExcelProcessor;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.ServletUtils;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.web.domain.BaseEntity;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Validator;
import org.springframework.core.ResolvableType;
import org.springframework.util.ClassUtils;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.*;
import java.util.function.Function;

/**
 * 公共 Excel 导入导出抽象服务。
 * 由具体业务子类注册为 Spring Bean，并通过构造方法传入业务服务。
 *
 * @param <E> Excel导入导出模型类型
 * @param <P> 继承基础实体的数据库持久化实体类型
 * @author hk
 * @date 2026-10-30 10:30:00
 */
public abstract class AbstractExcelService<E, P extends BaseEntity> implements ImportStrategy<E>, ExportStrategy<E> {

    /**
     * 当前导入批次统一使用的重复校验索引名称。
     */
    private static final String BATCH_UNIQUE_CACHE_KEY = "batch_unique";

    private final IService<P> service;

    /**
     * 业务实体到字段校验对象的转换方法，未注册时直接校验实体。
     */
    private final Function<P, ?> validationMapper;

    /**
     * 导入导出业务编码。
     */
    private final String businessType;

    /**
     * 导入导出工作表名称。
     */
    private final String sheetName;

    /**
     * 从业务泛型解析并缓存的 Excel 模型类型。
     */
    private final Class<E> entityClass;

    /**
     * 从业务泛型解析并缓存的数据库实体类型。
     */
    private final Class<P> persistenceClass;

    @Resource
    protected Validator validator;

    @Resource
    protected ImportLogService importLogService;

    @Resource
    private List<ExcelProcessor> excelProcessors;

    /**
     * 注册业务服务和工作表信息，并一次性解析实际业务泛型。
     *
     * @param service 业务实体服务
     * @param businessType 导入导出业务编码
     * @param sheetName 工作表名称
     * @throws NullPointerException 业务服务为空时抛出
     * @throws IllegalArgumentException 业务信息为空或泛型类型未明确时抛出
     */
    protected AbstractExcelService(IService<P> service, String businessType, String sheetName) {
        this(service, businessType, sheetName, null);
    }

    /**
     * 注册业务信息及现有 Convert 的 DTO 转换方法，复用请求字段约束进行导入校验。
     *
     * @param service 业务实体服务
     * @param businessType 导入导出业务编码
     * @param sheetName 工作表名称
     * @param validationMapper 字段校验对象转换方法，未注册时直接校验实体
     * @throws NullPointerException 业务服务为空时抛出
     * @throws IllegalArgumentException 业务信息为空或泛型类型未明确时抛出
     */
    protected AbstractExcelService(IService<P> service, String businessType, String sheetName,
                                   Function<P, ?> validationMapper) {
        this.service = Objects.requireNonNull(service, "Excel业务服务不能为空");
        this.validationMapper = validationMapper;
        if (!StringUtils.hasText(businessType) || !StringUtils.hasText(sheetName)) {
            throw new IllegalArgumentException("Excel业务编码和工作表名称不能为空");
        }
        this.businessType = businessType;
        this.sheetName = sheetName;
        ResolvableType type = ResolvableType.forClass(ClassUtils.getUserClass(getClass()))
                .as(AbstractExcelService.class);
        Class<?> excelType = type.getGeneric(0).resolve();
        Class<?> persistenceType = type.getGeneric(1).resolve();
        if (excelType == null || persistenceType == null
                || excelType == Object.class || persistenceType == Object.class) {
            throw new IllegalArgumentException("Excel业务必须明确模型与持久化实体泛型：" + getClass().getName());
        }
        this.entityClass = (Class<E>) excelType;
        this.persistenceClass = (Class<P>) persistenceType;
    }

    /**
     * 获取业务实体服务。
     *
     * @return 业务实体服务
     */
    protected IService<P> getService() {
        return service;
    }

    /**
     * 获取构造时注册的业务编码。
     *
     * @return 业务编码
     */
    @Override
    public String getBusinessType() {
        return businessType;
    }

    /**
     * 获取构造时注册的工作表名称。
     *
     * @return 工作表名称
     */
    @Override
    public String getSheetName() {
        return sheetName;
    }

    /**
     * 默认复制同名兼容属性，特殊字段映射由业务子类按需重写。
     *
     * @param source Excel模型
     * @return 持久化实体
     */
    protected P convertToPersistence(E source) {
        return ExcelModelMapper.map(source, getPersistenceClass());
    }

    /**
     * 默认复制持久化实体的同名兼容属性，特殊导出映射由业务子类按需重写。
     *
     * @param source 持久化实体
     * @return Excel模型
     */
    protected E convertToExcel(P source) {
        return ExcelModelMapper.map(source, getEntityClass());
    }

    /**
     * 获取持久化实体类型。
     *
     * @return 持久化实体类型
     */
    protected Class<P> getPersistenceClass() {
        return persistenceClass;
    }

    /**
     * 查询数据库导出数据。
     *
     * @param query 持久化查询对象
     * @return 持久化实体集合
     */
    protected abstract List<P> selectPersistenceData(P query);

    /**
     * 获取Excel导入导出模型类型。
     *
     * @return Excel模型类型
     */
    @Override
    public Class<E> getEntityClass() {
        return entityClass;
    }

    /**
     * 查询并转换导出数据。
     *
     * @param query Excel查询模型
     * @return Excel模型集合
     */
    @Override
    public List<E> selectExportData(E query) {
        P persistenceQuery = convertToPersistence(query);
        return selectPersistenceData(persistenceQuery).stream()
                .map(this::convertToExcel)
                .toList();
    }

    /**
     * 统一校验实体及 DTO 字段约束，注册 DTO 转换时为空启停状态填充启用值。
     * 子类仅在存在额外业务规则时重写，并调用父类实现。
     *
     * @param item    导入数据
     * @param context 校验上下文
     * @param errors  错误列表
     */
    protected void validateFieldLegal(P item, ImportValidationContext<P> context, List<String> errors) {
        if (validationMapper != null && (item.getStatus() == null || item.getStatus().isBlank())) {
            item.setStatus(CommonStatus.ENABLED.getCode());
        }
        Set<String> messages = new LinkedHashSet<>();
        validator.validate(item).forEach(violation -> messages.add(violation.getMessage()));
        if (validationMapper != null) {
            validator.validate(validationMapper.apply(item))
                    .forEach(violation -> messages.add(violation.getMessage()));
        }
        errors.addAll(messages);
    }

    /**
     * 规范化导入业务编码，忽略尾部空白及大小写，空值统一为空字符串。
     * 只用于索引比较，不改变实际业务字段。
     *
     * @param value 原始编码
     * @return 规范化编码
     */
    protected String normalize(String value) {
        return value == null ? "" : value.stripTrailing().toLowerCase(Locale.ROOT);
    }

    /**
     * 外键有效性校验
     *
     * @param item    导入数据
     * @param context 校验上下文
     * @param errors  错误列表
     */
    protected void validateForeignKey(P item, ImportValidationContext<P> context, List<String> errors) {
    }

    /**
     * 校验当前导入批次内的数据重复性。
     *
     * @param item    待校验的数据
     * @param context 导入校验上下文
     * @param errors  当前行错误集合
     */
    protected final void validateBatchUnique(P item, ImportValidationContext<P> context, List<String> errors) {
        Object uniqueValue = getBatchUniqueValue(item, context);
        if (uniqueValue == null || String.valueOf(uniqueValue).isEmpty()) {
            return;
        }
        Map<Object, Integer> uniqueCache = context.getUniqueCache(BATCH_UNIQUE_CACHE_KEY);
        Integer firstRowNum = uniqueCache.putIfAbsent(uniqueValue, context.rowNum());
        if (firstRowNum != null) {
            errors.add(getBatchUniqueLabel() + "重复，首次出现于第" + firstRowNum + "行");
        }
    }

    /**
     * 提供业务唯一性校验值，默认不启用批内重复校验。
     *
     * @param item    导入实体
     * @param context 当前批次上下文
     * @return 校验值，不参与校验时为空
     */
    protected Object getBatchUniqueValue(P item, ImportValidationContext<P> context) {
        return null;
    }

    /**
     * 提供重复错误中的业务字段名称。
     *
     * @return 唯一性规则名称
     */
    protected String getBatchUniqueLabel() {
        return "数据";
    }

    /**
     * 根据业务唯一键和字符串主键缓存校验已有记录，支持更新时回填统一主键。
     * 完整历史对象或特殊更新规则由业务子类按需重写。
     *
     * @param item    导入数据
     * @param context 校验上下文
     * @param errors  错误列表
     */
    protected void validateUniqueness(P item, ImportValidationContext<P> context, List<String> errors) {
        if (item == null) {
            return;
        }
        Object uniqueValue = getBatchUniqueValue(item, context);
        if (uniqueValue == null || String.valueOf(uniqueValue).isEmpty()) {
            return;
        }
        String id = context.getCache(ImportValidationContext.EXISTING, String.class)
                .get(String.valueOf(uniqueValue));
        if (id == null) {
            return;
        }
        if (context.updateSupport()) {
            item.setId(Long.valueOf(id));
        } else {
            errors.add(getBatchUniqueLabel() + "已存在");
        }
    }

    /**
     * 在逐行校验前准备批次级校验数据。
     *
     * <p>子类应在此处一次性加载唯一性和外键校验所需的数据，逐行校验阶段只允许读取上下文，
     * 不应再次访问数据库。</p>
     *
     * @param context 父类为本次导入创建的上下文，无预加载需求时无需重写
     */
    protected void prepareValidation(ImportValidationContext<P> context) {
    }

    /**
     * 导入前置处理
     *
     * @param dataList      导入数据
     * @param updateSupport 是否支持更新
     * @param operName      操作人
     */
    protected void beforeImport(List<P> dataList, boolean updateSupport, String operName) {
    }

    /**
     * 导入后置处理
     *
     * @param result 导入结果
     */
    protected void afterImport(ImportResult result) {
    }

    /**
     * 从 Excel 文件解析实体并委托集合导入流程。
     *
     * @param file          导入文件
     * @param updateSupport 是否支持更新
     * @param operName      操作人
     * @return 导入结果
     * @throws IOException 文件读取失败时抛出
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ImportResult importData(MultipartFile file, boolean updateSupport, String operName) throws IOException {
        List<ExcelFieldDefinition> fields = resolveExcelFields(Set.of(), Excel.Type.IMPORT);
        List<E> excelData = getExcelProcessor().importExcel(
                file.getInputStream(), getEntityClass(), fields);
        List<P> dataList = excelData.stream().map(this::convertToPersistence).toList();
        return processImport(dataList, updateSupport, operName);
    }

    /**
     * 直接导入已经由文件或其他数据源转换完成的实体集合。
     *
     * @param excelData Excel模型集合
     * @param updateSupport 是否支持更新
     * @param operName      操作人
     * @return 导入结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ImportResult importData(List<E> excelData, boolean updateSupport, String operName) {
        List<P> dataList = excelData.stream().map(this::convertToPersistence).toList();
        return processImport(dataList, updateSupport, operName);
    }

    /**
     * 执行持久化实体集合的导入校验与保存。
     *
     * @param dataList      持久化实体集合
     * @param updateSupport 是否支持更新
     * @param operName      操作人
     * @return 导入结果
     */
    private ImportResult processImport(List<P> dataList, boolean updateSupport, String operName) {
        if (dataList == null || dataList.isEmpty()) {
            throw new ServiceException("导入数据不能为空");
        }
        beforeImport(dataList, updateSupport, operName);
        ImportResult result = new ImportResult();
        result.setBusinessType(getBusinessType());
        result.setTotalCount(dataList.size());
        result.setSuccessCount(0);
        result.setErrorCount(0);

        StringBuilder errorBuilder = new StringBuilder();
        ImportValidationContext<P> validationData =
                new ImportValidationContext<>(0, updateSupport, operName, dataList);
        prepareValidation(validationData);
        List<P> validData = new ArrayList<>();
        for (int i = 0; i < dataList.size(); i++) {
            P item = dataList.get(i);
            int rowNum = i + 2;
            ImportValidationContext<P> context =
                    new ImportValidationContext<>(rowNum, updateSupport, operName, dataList, validationData);
            List<String> errors = new ArrayList<>();
            if (item == null) {
                errors.add("导入实体不能为空");
            } else {
                validateBatchUnique(item, context, errors);
                validateForeignKey(item, context, errors);
                validateFieldLegal(item, context, errors);
                validateUniqueness(item, context, errors);
            }
            if (!errors.isEmpty()) {
                if (!errorBuilder.isEmpty()) {
                    errorBuilder.append("\n");
                }
                errorBuilder.append("第").append(rowNum).append("行: ").append(String.join("；", errors));
                result.setErrorCount(result.getErrorCount() + 1);
                continue;
            }
            validData.add(item);
        }
        if (!validData.isEmpty()) {
            try {
                saveData(validData, updateSupport, operName);
                result.setSuccessCount(validData.size());
            } catch (Exception ex) {
                if (!errorBuilder.isEmpty()) {
                    errorBuilder.append("\n");
                }
                errorBuilder.append("批量保存失败: ").append(resolveErrorMessage(ex));
                result.setErrorCount(result.getErrorCount() + validData.size());
            }
        }
        result.setErrorLog(errorBuilder.toString());
        result.setMessage("导入完成，共" + result.getTotalCount() + "条，成功" + result.getSuccessCount()
                + "条，失败" + result.getErrorCount() + "条");
        importLogService.save(result, operName);
        afterImport(result);
        return result;
    }

    /**
     * 输出当前业务的导入模板。
     *
     * @param response HTTP 响应
     * @throws IOException 模板写入失败时抛出
     */
    @Override
    public void importTemplate(HttpServletResponse response) throws IOException {
        List<ExcelFieldDefinition> fields = resolveExcelFields(Set.of(), Excel.Type.EXPORT);
        getExcelProcessor().exportTemplate(response, getEntityClass(), getSheetName(), fields);
    }

    /**
     * 导出指定业务实体集合。
     *
     * @param response HTTP 响应
     * @param data     Excel导出模型集合
     */
    @Override
    public void export(HttpServletResponse response, List<E> data) throws IOException {
        List<ExcelFieldDefinition> fields = resolveExportFields();
        List<E> excelData = data == null ? List.of() : data;
        getExcelProcessor().exportExcel(response, excelData, getEntityClass(),
                getSheetName(), fields);
    }

    /**
     * 输出当前业务的导出模板。
     *
     * @param response HTTP 响应
     */
    @Override
    public void exportTemplate(HttpServletResponse response) throws IOException {
        getExcelProcessor().exportTemplate(response, getEntityClass(), getSheetName(),
                resolveExportFields());
    }

    /**
     * 根据主键和更新开关批量新增或更新合法数据。
     *
     * @param dataList      合法实体集合
     * @param updateSupport 是否支持更新
     * @param operName      操作人
     */
    protected void saveData(List<P> dataList, boolean updateSupport, String operName) {
        List<P> inserts = new ArrayList<>();
        List<P> updates = new ArrayList<>();
        for (P item : dataList) {
            if (updateSupport && item.getId() != null) {
                setAuditUser(item, operName, false);
                updates.add(item);
            } else {
                setAuditUser(item, operName, true);
                inserts.add(item);
            }
        }
        if (!inserts.isEmpty()) {
            getService().saveBatch(inserts);
        }
        if (!updates.isEmpty()) {
            getService().updateBatchById(updates);
        }
    }

    /**
     * 获取当前Excel策略使用的文件处理器。
     *
     * @return Excel文件处理器
     */
    protected ExcelProcessor getExcelProcessor() {
        ExcelProcessorType processorType = ExcelProcessorType.POI;
        UseExcelProcessor annotation = getClass().getAnnotation(UseExcelProcessor.class);
        if (annotation != null) {
            processorType = annotation.value();
        }
        ExcelProcessorType selectedType = processorType;
        return excelProcessors.stream()
                .filter(processor -> processor.getType() == selectedType)
                .findFirst()
                .orElseThrow(() -> new ServiceException("未找到Excel文件处理器: " + selectedType));
    }

    /**
     * 获取当前页面允许导出的字段定义。
     *
     * @return 已完成权限过滤的Excel字段
     */
    protected List<ExcelFieldDefinition> resolveExportFields() {
        String scopeKey = requiredHeader("X-System-Id") + ":" + requiredHeader("X-Menu-Id") + ":" + requiredHeader("X-Page-Id");
        Map<String, Set<String>> scopes = SecurityContextHolder.get(
                SecurityConstants.COLUMN_PERMISSION_SCOPES, Map.class);
        Set<String> allowedCodes = scopes == null ? Set.of() : scopes.getOrDefault(scopeKey, Set.of());
        List<ExcelFieldDefinition> fields = resolveExcelFields(allowedCodes, Excel.Type.EXPORT);
        if (fields.isEmpty()) {
            throw new ServiceException("当前页面没有可导出的列权限");
        }
        return fields;
    }

    /**
     * 扫描Excel模型字段并完成字段权限过滤。
     *
     * @param allowedFields 允许使用的属性名称，空集合表示不进行权限过滤
     * @param operationType Excel字段使用类型
     * @return Excel字段定义
     */
    protected List<ExcelFieldDefinition> resolveExcelFields(
            Set<String> allowedFields, Excel.Type operationType) {
        List<ExcelFieldDefinition> definitions = new ArrayList<>();
        int defaultOrder = 0;
        for (Class<?> type = getEntityClass(); type != null && type != Object.class;
             type = type.getSuperclass()) {
            Field[] declaredFields = type.getDeclaredFields();
            for (Field field : declaredFields) {
                if (field.isSynthetic() || Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (!allowedFields.isEmpty() && !allowedFields.contains(field.getName())) {
                    continue;
                }
                Excel excel = field.getAnnotation(Excel.class);
                if (excel != null && excel.type() != Excel.Type.ALL
                        && excel.type() != operationType) {
                    continue;
                }
                String headerName = excel == null || StringUtils.isEmpty(excel.name())
                        ? field.getName() : excel.name();
                int order = excel == null || excel.sort() == Integer.MAX_VALUE
                        ? Integer.MAX_VALUE / 2 + defaultOrder : excel.sort();
                definitions.add(new ExcelFieldDefinition(
                        field.getName(), headerName, order, field, excel));
                defaultOrder++;
            }
        }
        definitions.sort(Comparator.comparingInt(ExcelFieldDefinition::order));
        return definitions;
    }

    /**
     * 设置新增或更新操作人。
     *
     * @param item     业务实体
     * @param operName 操作人
     * @param insert   是否为新增操作
     */
    private void setAuditUser(P item, String operName, boolean insert) {
        if (insert) {
            item.setCreateBy(operName);
        } else {
            item.setUpdateBy(operName);
        }
    }

    /**
     * 获取并校验页面权限请求头。
     *
     * @param name 请求头名称
     * @return 标准化后的请求头值
     */
    private String requiredHeader(String name) {
        String value = Objects.requireNonNull(ServletUtils.getRequest()).getHeader(name);
        if (!StringUtils.hasText(value)) {
            throw new ServiceException("导出请求缺少页面权限上下文: " + name);
        }
        try {
            return Long.valueOf(value).toString();
        } catch (NumberFormatException ex) {
            throw new ServiceException("无效的页面权限上下文: " + name);
        }
    }

    /**
     * 获取可展示的异常消息。
     *
     * @param ex 导入异常
     * @return 异常消息
     */
    private String resolveErrorMessage(Exception ex) {
        String message = ex.getMessage();
        return StringUtils.isEmpty(message) ? "未知错误" : message;
    }

}
