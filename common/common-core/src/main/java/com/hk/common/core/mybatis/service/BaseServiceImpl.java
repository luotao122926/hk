package com.hk.common.core.mybatis.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.github.pagehelper.PageHelper;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.common.core.web.domain.BaseEntity;
import jakarta.annotation.Resource;
import jakarta.validation.Validator;
import org.apache.ibatis.session.Configuration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * 统一业务服务基础实现，提供批量持久化、显式数据权限查询与关联数据组装能力。
 *
 * @param <M> 批量数据访问接口类型
 * @param <T> 数据库实体类型
 * @param <V> 当前业务查询结果的 VO 类型，无对应查询视图时使用 Void
 * @author hk
 * @date 2026-10-19 16:10:44
 */
public abstract class BaseServiceImpl<M extends BatchMapper<T>, T extends BaseEntity, V> extends ServiceImpl<M, T> {

    @Autowired(required = false)
    private PermissionQueryExecutor permissionQueryExecutor;

    @Resource
    protected Validator validator;


    /**
     * 组装当前业务查询结果的关联数据，默认不处理并返回原集合。
     * 业务子类按需重写，在主查询完成后显式调用，批量查询关联记录并回填到 VO。
     * 重写时应保留原集合实例、顺序及分页信息，不在循环中逐条查询数据库。
     * 此方法仅补充关联数据，不替代主查询的数据权限过滤。
     * 子类应根据 dataPermission 决定关联查询是否调用 queryWithDataPermission。
     *
     * @param rows           当前业务查询返回的 VO 集合
     * @param dataPermission 是否对关联查询启用数据权限过滤
     * @return 完成关联数据组装的 VO 集合，默认原样返回
     */
    protected List<V> invoke(List<V> rows, boolean dataPermission) {
        return rows;
    }

    /**
     * 自动取得当前业务的 Mapper 类型，仅对指定查询启用数据权限。
     *
     * @param queryMethod 当前业务 Mapper 的查询方法名
     * @param query       只执行目标主查询的回调
     * @param <R>         查询结果类型
     * @return 原查询结果
     */
    protected <R> R queryWithDataPermission(String queryMethod, Supplier<R> query) {
        return queryWithDataPermission(queryMethod, Map.of(), query);
    }

    /**
     * 按后端查询开关决定是否执行当前主查询的数据权限过滤。
     *
     * @param skipDataPermission 是否跳过权限，默认业务调用应传否
     * @param queryMethod 当前业务 Mapper 查询方法名
     * @param query 目标主查询回调
     * @param <R> 查询结果类型
     * @return 原查询结果
     */
    protected <R> R queryWithDataPermission(boolean skipDataPermission, String queryMethod, Supplier<R> query) {
        return queryWithDataPermission(skipDataPermission, getMapperClass(), queryMethod, null, null, Map.of(), query);
    }

    /**
     * 按后端开关执行指定 Mapper 的主查询。
     *
     * @param skipDataPermission 是否跳过权限过滤
     * @param mapperType 主查询所属 Mapper 类型
     * @param queryMethod 主查询方法名
     * @param query 目标主查询回调
     * @param <R> 查询结果类型
     * @return 原查询结果
     */
    protected <R> R queryWithDataPermission(boolean skipDataPermission, Class<?> mapperType,
                                            String queryMethod, Supplier<R> query) {
        return queryWithDataPermission(skipDataPermission, mapperType, queryMethod, null, null, Map.of(), query);
    }

    /**
     * 按后端开关执行复杂主查询，跳过权限时仍保留原始业务条件和分页。
     *
     * @param skipDataPermission 是否跳过权限过滤
     * @param mapperType 主查询所属 Mapper 类型
     * @param queryMethod 主查询方法名
     * @param mainEntity 显式主表实体，自动识别时为空
     * @param mainAlias 显式查询层别名，自动识别时为空
     * @param fieldMappings 后端可信字段映射
     * @param query 目标主查询回调
     * @param <R> 查询结果类型
     * @return 原查询结果
     */
    protected <R> R queryWithDataPermission(boolean skipDataPermission, Class<?> mapperType, String queryMethod,
                                            Class<?> mainEntity, String mainAlias,
                                            Map<String, String> fieldMappings, Supplier<R> query) {
        try {
            return skipDataPermission ? query.get()
                    : queryWithDataPermission(mapperType, queryMethod, mainEntity, mainAlias, fieldMappings, query);
        } catch (RuntimeException | Error exception) {
            PageHelper.clearPage();
            throw exception;
        }
    }

    /**
     * 自动取得当前业务的 Mapper 类型，并使用后端字段映射执行受控查询。
     *
     * @param queryMethod   当前业务 Mapper 的查询方法名
     * @param fieldMappings 业务属性与可信 SQL 表达式的映射
     * @param query         只执行目标主查询的回调
     * @param <R>           查询结果类型
     * @return 原查询结果
     */
    protected <R> R queryWithDataPermission(String queryMethod, Map<String, String> fieldMappings, Supplier<R> query) {
        try {
            return queryWithDataPermission(getMapperClass(), queryMethod, fieldMappings, query);
        } catch (RuntimeException | Error exception) {
            PageHelper.clearPage();
            throw exception;
        }
    }

    /**
     * 使用查询投影及结果映射识别权限字段，仅过滤指定主查询。
     *
     * @param mapperType  主查询所属 Mapper 类型
     * @param queryMethod 主查询方法名
     * @param query       只执行主查询的回调
     * @param <R>         查询结果类型
     * @return 原查询结果
     */
    protected <R> R queryWithDataPermission(Class<?> mapperType, String queryMethod, Supplier<R> query) {
        return queryWithDataPermission(mapperType, queryMethod, Map.of(), query);
    }

    /**
     * 使用后端字段映射补充自动解析，映射和回调均只在本次调用内有效。
     *
     * @param mapperType    主查询所属 Mapper 类型
     * @param queryMethod   主查询方法名
     * @param fieldMappings 业务属性与可信 SQL 表达式的映射
     * @param query         只执行主查询的回调
     * @param <R>           查询结果类型
     * @return 原查询结果
     */
    protected <R> R queryWithDataPermission(Class<?> mapperType, String queryMethod,
                                            Map<String, String> fieldMappings, Supplier<R> query) {
        return queryWithDataPermission(mapperType, queryMethod, null, null, fieldMappings, query);
    }

    /**
     * 为派生表等复杂主查询指定实体与查询层别名，避免推断错误的归属字段。
     *
     * @param mapperType    主查询所属 Mapper 类型
     * @param queryMethod   主查询方法名
     * @param mainEntity    主表实体，自动识别时为空
     * @param mainAlias     指定查询层别名，自动识别时为空
     * @param fieldMappings 业务属性与可信 SQL 表达式的映射
     * @param query         只执行主查询的回调
     * @param <R>           查询结果类型
     * @return 原查询结果
     * @throws ServiceException 未安装权限组件或查询配置错误时抛出
     */
    protected <R> R queryWithDataPermission(Class<?> mapperType, String queryMethod,
                                            Class<?> mainEntity, String mainAlias,
                                            Map<String, String> fieldMappings, Supplier<R> query) {
        try {
            if (permissionQueryExecutor == null) {
                throw new ServiceException("数据权限查询组件未注册，不能执行受控查询");
            }
            return permissionQueryExecutor.execute(getSqlSessionFactory().getConfiguration(), mapperType,
                    queryMethod, mainEntity, mainAlias, fieldMappings, query);
        } catch (RuntimeException | Error exception) {
            PageHelper.clearPage();
            throw exception;
        }
    }

    /**
     * 使用默认分批大小批量新增数据。
     *
     * @param entityList 待新增实体集合
     * @return 全部分批均执行成功时返回 true
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveBatch(Collection<T> entityList) {
        return saveBatch(entityList, BatchMapper.DEFAULT_BATCH_SIZE);
    }

    /**
     * 按指定分批大小批量新增数据。
     *
     * @param entityList 待新增实体集合
     * @param batchSize  分批大小
     * @return 全部分批均执行成功时返回 true
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveBatch(Collection<T> entityList, int batchSize) {
        return SqlHelper.retBool(getBaseMapper().batchInsert(entityList, batchSize));
    }

    /**
     * 使用默认分批大小批量更新数据。
     *
     * @param entityList 待更新实体集合
     * @return 全部分批均执行成功时返回 true
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateBatchById(Collection<T> entityList) {
        return updateBatchById(entityList, BatchMapper.DEFAULT_BATCH_SIZE);
    }

    /**
     * 按指定分批大小批量更新数据。
     *
     * @param entityList 待更新实体集合
     * @param batchSize  分批大小
     * @return 全部分批均执行成功时返回 true
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateBatchById(Collection<T> entityList, int batchSize) {
        return SqlHelper.retBool(getBaseMapper().batchUpdate(entityList, batchSize));
    }

    /**
     * 权限组件提供的查询执行契约，核心服务不反向依赖安全模块。
     *
     * @author hk
     * @date 2026-10-15 16:00:00
     */
    public interface PermissionQueryExecutor {

        /**
         * 校验权限并在精确查询作用域中执行回调，结束时恢复外层状态。
         *
         * @param configuration 主查询所属会话配置
         * @param mapperType    主查询所属 Mapper 类型
         * @param queryMethod   主查询方法名
         * @param mainEntity    显式主表实体，自动识别时为空
         * @param mainAlias     显式主表别名，自动识别时为空
         * @param fieldMappings 后端业务字段映射
         * @param query         主查询回调
         * @param <R>           查询结果类型
         * @return 原查询结果
         */
        <R> R execute(Configuration configuration, Class<?> mapperType, String queryMethod,
                      Class<?> mainEntity, String mainAlias, Map<String, String> fieldMappings, Supplier<R> query);
    }
}
