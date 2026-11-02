package com.hk.common.core.mybatis.mapper;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.hk.common.core.context.SecurityContextHolder;
import com.hk.common.core.web.domain.BaseEntity;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.SystemMetaObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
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
     * 无登录上下文时的默认操作人。
     */
    String DEFAULT_OPERATOR = "system";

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
        String username = SecurityContextHolder.getUserName();
        String operator = username == null || username.isBlank() ? DEFAULT_OPERATOR : username;
        Date now = new Date();
        int affectedRows = 0;
        for (int start = 0; start < entityList.size(); start += batchSize) {
            int end = Math.min(start + batchSize, entityList.size());
            List<T> batch = entityList.subList(start, end);
            for (T entity : batch) {
                if (entity == null) {
                    throw new IllegalArgumentException("批量持久化实体不能为空");
                }
                if (insert) {
                    fillInsertId(entity);
                    if (entity.getCreateBy() == null || entity.getCreateBy().isBlank()) {
                        entity.setCreateBy(operator);
                    }
                    if (entity.getCreateTime() == null) {
                        entity.setCreateTime(now);
                    }
                    if (entity.getUpdateBy() == null || entity.getUpdateBy().isBlank()) {
                        entity.setUpdateBy(operator);
                    }
                    if (entity.getUpdateTime() == null) {
                        entity.setUpdateTime(now);
                    }
                } else {
                    entity.setUpdateBy(operator);
                    entity.setUpdateTime(now);
                }
            }
            affectedRows += executor.execute(batch);
        }
        return affectedRows;
    }

    /**
     * 按实体主键策略为批量新增补齐主键，保留已有值。
     * 数据库自增主键由数据库生成，联合主键和手工输入主键不自动生成。
     *
     * @param entity 待新增实体
     */
    private void fillInsertId(T entity) {
        TableInfo tableInfo = TableInfoHelper.getTableInfo(entity.getClass());
        if (tableInfo == null || tableInfo.getKeyProperty() == null || tableInfo.getKeyProperty().isBlank()) {
            return;
        }
        IdType idType = tableInfo.getIdType();
        if (idType != IdType.ASSIGN_ID && idType != IdType.ASSIGN_UUID) {
            return;
        }
        MetaObject metaObject = SystemMetaObject.forObject(entity);
        String property = tableInfo.getKeyProperty();
        Object current = metaObject.getValue(property);
        if (current != null && (!(current instanceof String text) || !text.isBlank())) {
            return;
        }
        if (idType == IdType.ASSIGN_UUID) {
            if (tableInfo.getKeyType() != String.class) {
                throw new IllegalArgumentException("UUID主键必须使用String类型");
            }
            metaObject.setValue(property, IdWorker.get32UUID());
        } else {
            long id = IdWorker.getId(entity);
            if (tableInfo.getKeyType() == String.class) {
                metaObject.setValue(property, Long.toString(id));
            } else if (tableInfo.getKeyType() == Long.class || tableInfo.getKeyType() == long.class) {
                metaObject.setValue(property, id);
            } else {
                throw new IllegalArgumentException("雪花主键必须使用Long或String类型");
            }
        }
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
