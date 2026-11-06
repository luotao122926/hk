package com.hk.common.core.mybatis.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.common.core.web.domain.BaseEntity;
import com.hk.common.core.utils.sql.SqlUtil;
import org.apache.ibatis.annotations.Param;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * 单条多值 SQL 批量数据访问接口。
 *
 * @param <T> 数据库实体类型
 * @author hk
 * @date 2026-08-21 16:30:00
 */
public interface BatchMapper<T extends BaseEntity> extends BaseMapper<T> {

    /**
     * 默认分批大小。
     */
    int DEFAULT_BATCH_SIZE = 500;

    /**
     * 使用默认分批大小批量新增数据。
     *
     * @param entities 待新增实体集合
     * @return 新增记录数
     */
    default int batchInsert(Collection<T> entities) {
        return batchInsert(entities, DEFAULT_BATCH_SIZE);
    }

    /**
     * 按指定分批大小批量新增数据。
     *
     * @param entities  待新增实体集合
     * @param batchSize 分批大小
     * @return 新增记录数
     */
    default int batchInsert(Collection<T> entities, int batchSize) {
        return executeInBatches(entities, batchSize, true, this::executeBatchInsert);
    }

    /**
     * 执行单批多值新增 SQL。
     *
     * @param entities 当前批次实体集合
     * @return 新增记录数
     */
    int executeBatchInsert(@Param("list") List<T> entities);

    /**
     * 使用默认分批大小批量修改数据。
     *
     * @param entities 待修改实体集合
     * @return 修改记录数
     */
    default int batchUpdate(Collection<T> entities) {
        return batchUpdate(entities, DEFAULT_BATCH_SIZE);
    }

    /**
     * 按指定分批大小批量修改数据。
     *
     * @param entities  待修改实体集合
     * @param batchSize 分批大小
     * @return 修改记录数
     */
    default int batchUpdate(Collection<T> entities, int batchSize) {
        return executeInBatches(entities, batchSize, false, this::executeBatchUpdate);
    }

    /**
     * 执行单批多值修改 SQL。
     *
     * @param entities 当前批次实体集合
     * @return 修改记录数
     */
    int executeBatchUpdate(@Param("list") List<T> entities);

    /**
     * 将实体集合切分后依次执行单条多值 SQL。
     *
     * @param entities  待处理实体集合
     * @param batchSize 分批大小
     * @param insert    是否新增，用于选择审计字段填充规则
     * @param executor  单批执行器
     * @return 累计影响记录数
     */
    private int executeInBatches(Collection<T> entities, int batchSize, boolean insert, BatchExecutor<T> executor) {
        if (entities == null || entities.isEmpty()) {
            return 0;
        }
        if (batchSize <= 0) {
            throw new IllegalArgumentException("分批大小必须大于0");
        }
        List<T> entityList = new ArrayList<>(entities);
        int affectedRows = 0;
        for (int start = 0; start < entityList.size(); start += batchSize) {
            int end = Math.min(start + batchSize, entityList.size());
            List<T> batch = entityList.subList(start, end);
            if (insert) {
                SqlUtil.fillInsertFields(batch);
            } else {
                SqlUtil.fillUpdateFields(batch);
            }
            affectedRows += executor.execute(batch);
        }
        return affectedRows;
    }

    /**
     * 单批 SQL 执行器。
     *
     * @param <E> 数据库实体类型
     */
    @FunctionalInterface
    interface BatchExecutor<E> {

        /**
         * 执行当前批次 SQL。
         *
         * @param entities 当前批次实体集合
         * @return 影响记录数
         */
        int execute(List<E> entities);
    }
}
