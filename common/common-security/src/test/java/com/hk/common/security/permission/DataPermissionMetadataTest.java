package com.hk.common.security.permission;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.web.domain.BaseEntity;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 验证统一枚举后数据权限的历史编码与过滤值约束。
 *
 * @author hk
 * @date 2026-10-15 16:00:00
 */
class DataPermissionMetadataTest {

    /**
     * 注册同名表的两种实体，用于验证会话与实体字段缓存隔离。
     */
    @BeforeAll
    static void registerCacheEntities() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "cache-test");
        TableInfoHelper.initTableInfo(assistant, FirstRow.class);
        TableInfoHelper.initTableInfo(assistant, SecondRow.class);
    }

    /**
     * 相同物理表名在不同会话使用各自注册的实体，重复查找仍保持正确归属。
     */
    @Test
    void isolatesTableAndFieldCachesByConfigurationAndEntity() {
        Configuration first = new Configuration();
        Configuration second = new Configuration();
        first.addMapper(FirstMapper.class);
        second.addMapper(SecondMapper.class);
        TableInfo firstTable = DataPermissionMetadata.forTable(first, "permission_cache_test");
        TableInfo secondTable = DataPermissionMetadata.forTable(second, "permission_cache_test");
        assertEquals(FirstRow.class, firstTable.getEntityType());
        assertEquals(SecondRow.class, secondTable.getEntityType());
        assertSame(firstTable, DataPermissionMetadata.forTable(first, "PERMISSION_CACHE_TEST"));
        assertSame(secondTable, DataPermissionMetadata.forTable(second, "permission_cache_test"));
        Map<String, String> fields = DataPermissionMetadata.fields(firstTable);
        assertSame(fields, DataPermissionMetadata.fields(firstTable));
        assertEquals("first_code", fields.get("firstCode"));
        assertFalse(fields.containsKey("secondCode"));
        assertEquals("second_code", DataPermissionMetadata.fields(secondTable).get("secondCode"));
        assertThrows(UnsupportedOperationException.class, () -> fields.put("secondCode", "first_code"));
    }

    /**
     * 同会话存在多个同名实体时不能猜测归属，失败也不能污染其他会话缓存。
     */
    @Test
    void rejectsAmbiguousTablesWithoutCachingFailures() {
        Configuration ambiguous = new Configuration();
        ambiguous.addMapper(FirstMapper.class);
        ambiguous.addMapper(SecondMapper.class);
        assertThrows(ServiceException.class, () -> DataPermissionMetadata.forTable(ambiguous, "permission_cache_test"));
        Configuration resolved = new Configuration();
        assertThrows(ServiceException.class, () -> DataPermissionMetadata.forTable(resolved, "permission_cache_test"));
        resolved.addMapper(FirstMapper.class);
        assertEquals(FirstRow.class, DataPermissionMetadata.forTable(resolved, "permission_cache_test").getEntityType());
        assertNull(DataPermissionMetadata.forTable(resolved, "permission_missing_table"));
    }

    /**
     * 验证接口及缓存仍可使用原始编码，并按字段类型生成绑定值。
     */
    @Test
    void shouldKeepWireCodesAndTypedBindingsCompatible() {
        assertDoesNotThrow(() -> DataPermissionMetadata.validateValues("NUMBER", "BETWEEN", "FIXED", List.of("1", "2")));
        assertEquals(new BigDecimal("1.5"), DataPermissionMetadata.typedValue("NUMBER", "1.5"));
        assertEquals(LocalDate.of(2026, 10, 15), DataPermissionMetadata.typedValue("DATE", "2026-10-15"));
        assertEquals(LocalDateTime.of(2026, 10, 15, 12, 30),
                DataPermissionMetadata.typedValue("DATETIME", "2026-10-15 12:30:00"));
        assertEquals(Boolean.TRUE, DataPermissionMetadata.typedValue("BOOLEAN", "true"));
        assertEquals("1", DataPermissionMetadata.typedValue("BOOLEAN", "1"));
    }

    /**
     * 验证动态用户与部门来源仅允许用于标识字段等值条件。
     */
    @Test
    void shouldRestrictContextValueSources() {
        assertDoesNotThrow(() -> DataPermissionMetadata.validateValues("NUMBER", "EQ", "CURRENT_USER", List.of()));
        assertDoesNotThrow(() -> DataPermissionMetadata.validateValues("API", "IN", "CURRENT_DEPT", List.of()));
        assertThrows(ServiceException.class,
                () -> DataPermissionMetadata.validateValues("STRING", "EQ", "CURRENT_USER", List.of()));
        assertThrows(ServiceException.class,
                () -> DataPermissionMetadata.validateValues("NUMBER", "GT", "CURRENT_DEPT", List.of()));
    }

    /**
     * 验证未知编码、空来源以及反向区间不能绕过权限校验。
     */
    @Test
    void shouldRejectInvalidMetadata() {
        assertThrows(ServiceException.class,
                () -> DataPermissionMetadata.validateValues("UNKNOWN", "EQ", "FIXED", List.of("1")));
        assertThrows(ServiceException.class,
                () -> DataPermissionMetadata.validateValues("NUMBER", "EQ", "UNKNOWN", List.of("1")));
        assertThrows(ServiceException.class,
                () -> DataPermissionMetadata.validateValues("NUMBER", "EQ", null, List.of("1")));
        assertThrows(ServiceException.class,
                () -> DataPermissionMetadata.validateValues("NUMBER", "BETWEEN", "FIXED", List.of("2", "1")));
    }

    /**
     * 第一种会话的表字段定义。
     *
     * @author hk
     * @date 2026-11-04 17:25:00
     */
    @TableName("permission_cache_test")
    static class FirstRow extends BaseEntity {

        /**
         * 第一种业务编码。
         */
        private String firstCode;
    }

    /**
     * 第二种会话的同名表字段定义。
     *
     * @author hk
     * @date 2026-11-04 17:25:00
     */
    @TableName("permission_cache_test")
    static class SecondRow extends BaseEntity {

        /**
         * 第二种业务编码。
         */
        private String secondCode;
    }

    /**
     * 第一种实体的会话映射。
     *
     * @author hk
     * @date 2026-11-04 17:25:00
     */
    interface FirstMapper extends BaseMapper<FirstRow> {
    }

    /**
     * 第二种实体的会话映射。
     *
     * @author hk
     * @date 2026-11-04 17:25:00
     */
    interface SecondMapper extends BaseMapper<SecondRow> {
    }
}
