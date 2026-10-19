package com.hk.common.core.mybatis.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.github.pagehelper.PageHelper;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import org.apache.ibatis.session.Configuration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Map;
import java.util.function.Supplier;

/**
 * 统一业务服务基础实现，提供批量持久化与显式数据权限查询能力。
 *
 * @param <M> 批量数据访问接口类型
 * @param <T> 数据库实体类型
 * @author hk
 * @date 2026-10-15 16:00:00
 */
public abstract class BaseServiceImpl<M extends BatchMapper<T>, T> extends ServiceImpl<M, T> {

    @Autowired(required = false)
    private PermissionQueryExecutor permissionQueryExecutor;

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
        return SqlHelper.retBool(getBaseMapper().batchInsert(entityList));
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
        return SqlHelper.retBool(getBaseMapper().batchUpdate(entityList));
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
