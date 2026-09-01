package com.hk.common.core.mybatis.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * 单条多值 SQL 批量服务基础实现。
 *
 * @param <M> 批量数据访问接口类型
 * @param <T> 数据库实体类型
 * @author hk
 * @date 2026-08-25 10:35:00
 */
public abstract class BatchServiceImpl<M extends BatchMapper<T>, T> extends ServiceImpl<M, T> {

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
}
