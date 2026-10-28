package com.hk.common.datasource.handler;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisParameterHandler;
import com.baomidou.mybatisplus.core.toolkit.GlobalConfigUtils;
import com.hk.common.core.web.domain.BaseEntity;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.hk.common.core.context.SecurityContextHolder;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.SystemMetaObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.io.StringReader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * MyBatis-Plus 审计字段自动填充处理器测试。
 *
 * @author hk
 * @date 2026-08-19 19:00:00
 */
class AuditMetaObjectHandlerTest {

    /**
     * 验证手写XML的实体集合参数在参数绑定阶段触发批量新增和修改审计填充。
     */
    @Test
    void shouldFillEntityListsForCustomXml() {
        MybatisConfiguration configuration = new MybatisConfiguration();
        GlobalConfigUtils.getGlobalConfig(configuration).setMetaObjectHandler(new AuditMetaObjectHandler());
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(configuration, "xml-audit"), XmlAuditEntity.class);
        String xml = """
                <?xml version="1.0" encoding="UTF-8"?>
                <!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN" "http://mybatis.org/dtd/mybatis-3-mapper.dtd">
                <mapper namespace="auditXml">
                    <insert id="batchInsert">
                        insert into audit_entity (create_by, create_time, update_by, update_time) values
                        <foreach collection="list" item="item" separator=",">
                            (#{item.createBy}, #{item.createTime}, #{item.updateBy}, #{item.updateTime})
                        </foreach>
                    </insert>
                    <update id="batchUpdate">
                        update audit_entity set update_by = case id
                        <foreach collection="list" item="item">
                            when #{item.id} then #{item.updateBy}
                        </foreach>
                        end, update_time = case id
                        <foreach collection="list" item="item">
                            when #{item.id} then #{item.updateTime}
                        </foreach>
                        end
                    </update>
                </mapper>
                """;
        new XMLMapperBuilder(new StringReader(xml), configuration, "audit.xml",
                configuration.getSqlFragments()).parse();
        XmlAuditEntity first = new XmlAuditEntity();
        XmlAuditEntity second = new XmlAuditEntity();
        Map<String, Object> parameters = Map.of("list", List.of(first, second));
        SecurityContextHolder.setUserName("creator");
        var insert = configuration.getMappedStatement("auditXml.batchInsert");
        new MybatisParameterHandler(insert, parameters, insert.getBoundSql(parameters));
        assertEquals("creator", first.getCreateBy());
        assertEquals("creator", second.getCreateBy());
        assertNotNull(first.getCreateTime());
        Date created = first.getCreateTime();
        first.setUpdateTime(new Date(0));
        second.setUpdateTime(new Date(0));
        SecurityContextHolder.setUserName("editor");
        var update = configuration.getMappedStatement("auditXml.batchUpdate");
        new MybatisParameterHandler(update, parameters, update.getBoundSql(parameters));
        assertEquals("editor", first.getUpdateBy());
        assertEquals("editor", second.getUpdateBy());
        assertTrue(first.getUpdateTime().getTime() > 0);
        assertTrue(second.getUpdateTime().getTime() > 0);
        assertEquals("creator", first.getCreateBy());
        assertEquals(created, first.getCreateTime());
    }

    /**
     * 继承公共审计字段的XML测试实体。
     *
     * @author hk
     * @date 2026-10-28 14:30:00
     */
    @TableName("audit_entity")
    private static class XmlAuditEntity extends BaseEntity {

        /**
         * 获取测试记录标识。
         *
         * @return 测试标识
         */
        public Long getId() {
            return 1L;
        }
    }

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
     * 验证已有更新人和更新时间会被本次操作覆盖。
     */
    @Test
    void shouldOverwriteExistingUpdateFields() {
        SecurityContextHolder.setUserName("current-user");
        AuditEntity entity = new AuditEntity();
        entity.setUpdateBy("admin");
        entity.setUpdateTime(new Date(0));
        MetaObject metaObject = SystemMetaObject.forObject(entity);

        new AuditMetaObjectHandler().updateFill(metaObject);

        assertEquals("current-user", entity.getUpdateBy());
        assertTrue(entity.getUpdateTime().getTime() > 0);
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
