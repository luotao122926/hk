package com.hk.common.core.mybatis.mapper;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.hk.common.core.context.SecurityContextHolder;
import com.hk.common.core.web.domain.BaseEntity;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

/**
 * 公共批量入口审计字段填充与分片测试。
 *
 * @author hk
 * @date 2026-10-28 14:45:00
 */
class BatchMapperAuditTest {

    /**
     * 验证不同名称的雪花主键在执行SQL前生成，且不覆盖已有主键。
     */
    @Test
    void fillsAssignedIdsBeforeInsertAndKeepsExistingIds() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), "batch-id"),
                AssignedEntity.class);
        AssignedMapper mapper = mock(AssignedMapper.class, CALLS_REAL_METHODS);
        AssignedEntity first = new AssignedEntity();
        AssignedEntity second = new AssignedEntity();
        second.setRecordId(42L);
        doAnswer(invocation -> {
            assertNotNull(first.getRecordId());
            assertTrue(first.getRecordId() > 0);
            assertEquals(42L, second.getRecordId());
            return 2;
        }).when(mapper).executeBatchInsert(anyList());
        assertEquals(2, mapper.batchInsert(List.of(first, second)));
        Long generated = first.getRecordId();
        doReturn(1).when(mapper).executeBatchUpdate(anyList());
        mapper.batchUpdate(List.of(first));
        assertEquals(generated, first.getRecordId());
    }

    /**
     * 清理当前测试的操作人上下文。
     */
    @AfterEach
    void clearContext() {
        SecurityContextHolder.remove();
    }

    /**
     * 默认500条分片的每个实体在XML方法执行前完成新增字段填充。
     */
    @Test
    void fillsEveryInsertBeforeExecutingEachBatch() {
        AuditMapper mapper = mock(AuditMapper.class, CALLS_REAL_METHODS);
        SecurityContextHolder.setUserName("creator");
        List<BaseEntity> rows = new ArrayList<>();
        for (int i = 0; i < 501; i++) {
            rows.add(new BaseEntity());
        }
        rows.get(0).setCreateBy("importer");
        doAnswer(invocation -> {
            List<?> batch = invocation.getArgument(0);
            for (Object value : batch) {
                BaseEntity entity = (BaseEntity) value;
                assertNotNull(entity.getCreateBy());
                assertNotNull(entity.getCreateTime());
                assertEquals("creator", entity.getUpdateBy());
                assertNotNull(entity.getUpdateTime());
            }
            return batch.size();
        }).when(mapper).executeBatchInsert(anyList());
        assertEquals(501, mapper.batchInsert(rows));
        assertEquals("importer", rows.get(0).getCreateBy());
        verify(mapper, times(2)).executeBatchInsert(anyList());
    }

    /**
     * 修改覆盖已有更新字段，保留创建字段，无登录上下文使用系统操作人。
     */
    @Test
    void overwritesUpdateFieldsAndPreservesCreation() {
        AuditMapper mapper = mock(AuditMapper.class, CALLS_REAL_METHODS);
        BaseEntity entity = new BaseEntity();
        Date created = new Date(1000);
        entity.setCreateBy("creator");
        entity.setCreateTime(created);
        entity.setUpdateBy("old-user");
        entity.setUpdateTime(new Date(0));
        doAnswer(invocation -> {
            assertEquals("system", entity.getUpdateBy());
            assertTrue(entity.getUpdateTime().getTime() > 0);
            assertEquals("creator", entity.getCreateBy());
            assertEquals(created, entity.getCreateTime());
            return 1;
        }).when(mapper).executeBatchUpdate(anyList());
        assertEquals(1, mapper.batchUpdate(List.of(entity), 1));
        verify(mapper).executeBatchUpdate(anyList());
        assertThrows(IllegalArgumentException.class, () -> mapper.batchUpdate(List.of(entity), 0));
    }

    /**
     * 雪花主键实体的测试映射接口。
     *
     * @author hk
     * @date 2026-10-28 14:50:00
     */
    private interface AssignedMapper extends BatchMapper<AssignedEntity> {
    }

    /**
     * 公共审计实体测试映射接口。
     *
     * @author hk
     * @date 2026-10-28 14:45:00
     */
    private interface AuditMapper extends BatchMapper<BaseEntity> {
    }

    /**
     * 使用雪花主键的测试实体。
     *
     * @author hk
     * @date 2026-10-28 14:50:00
     */
    private static class AssignedEntity extends BaseEntity {

        /**
         * 测试记录主键。
         */
        @TableId(type = IdType.ASSIGN_ID)
        private Long recordId;

        /**
         * 获取记录主键。
         *
         * @return 记录主键
         */
        public Long getRecordId() {
            return recordId;
        }

        /**
         * 设置记录主键。
         *
         * @param recordId 记录主键
         */
        public void setRecordId(Long recordId) {
            this.recordId = recordId;
        }
    }
}
