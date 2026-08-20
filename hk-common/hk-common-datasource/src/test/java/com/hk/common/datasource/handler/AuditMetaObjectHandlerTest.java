package com.hk.common.datasource.handler;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.hk.common.core.context.SecurityContextHolder;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.SystemMetaObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * MyBatis-Plus 审计字段自动填充处理器测试。
 *
 * @author hk
 * @date 2026-08-19 19:00:00
 */
class AuditMetaObjectHandlerTest {

    /**
     * 初始化测试实体的 MyBatis-Plus 表元数据。
     */
    @BeforeAll
    static void initializeTableMetadata() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "audit-test");
        TableInfoHelper.initTableInfo(assistant, AuditEntity.class);
    }

    /**
     * 每个测试结束后清理安全上下文。
     */
    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.remove();
    }

    /**
     * 验证空白更新人会使用系统默认操作人填充。
     */
    @Test
    void shouldFillDefaultOperatorWhenUpdateByIsBlank() {
        AuditEntity entity = new AuditEntity();
        entity.setUpdateBy("");
        MetaObject metaObject = SystemMetaObject.forObject(entity);

        new AuditMetaObjectHandler().updateFill(metaObject);

        assertEquals("system", entity.getUpdateBy());
        assertNotNull(entity.getUpdateTime());
    }

    /**
     * 验证已有更新人不会被自动填充覆盖。
     */
    @Test
    void shouldKeepExistingUpdateBy() {
        AuditEntity entity = new AuditEntity();
        entity.setUpdateBy("admin");
        MetaObject metaObject = SystemMetaObject.forObject(entity);

        new AuditMetaObjectHandler().updateFill(metaObject);

        assertEquals("admin", entity.getUpdateBy());
        assertNotNull(entity.getUpdateTime());
    }

    /**
     * 审计字段测试对象。
     *
     * @author hk
     * @date 2026-08-19 19:00:00
     */
    @TableName("audit_entity")
    private static class AuditEntity {

        /**
         * 更新操作人。
         */
        private String updateBy;

        /**
         * 更新时间。
         */
        @TableField(fill = FieldFill.UPDATE)
        private Date updateTime;

        /**
         * 获取更新操作人。
         *
         * @return 更新操作人
         */
        public String getUpdateBy() {
            return updateBy;
        }

        /**
         * 设置更新操作人。
         *
         * @param updateBy 更新操作人
         */
        public void setUpdateBy(String updateBy) {
            this.updateBy = updateBy;
        }

        /**
         * 获取更新时间。
         *
         * @return 更新时间
         */
        public Date getUpdateTime() {
            return updateTime;
        }

        /**
         * 设置更新时间。
         *
         * @param updateTime 更新时间
         */
        public void setUpdateTime(Date updateTime) {
            this.updateTime = updateTime;
        }
    }
}
