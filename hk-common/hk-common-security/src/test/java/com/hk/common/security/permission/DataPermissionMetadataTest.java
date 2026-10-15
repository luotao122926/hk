package com.hk.common.security.permission;

import com.hk.common.core.exception.ServiceException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 验证统一枚举后数据权限的历史编码与过滤值约束。
 *
 * @author hk
 * @date 2026-10-15 16:00:00
 */
class DataPermissionMetadataTest {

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
}
