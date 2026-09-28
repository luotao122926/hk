package com.hk.workflow.domain.form;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 工作流表单字段能力清单测试。
 *
 * @author hk
 * @date 2026-09-24 13:00:00
 */
class WorkflowFormMetadataTest {

    /**
     * 验证字段能力按稳定顺序返回且运行期不可修改。
     */
    @Test
    void shouldExposeStableImmutableFieldCapabilities() {
        Map<String, List<String>> capabilities = WorkflowFormMetadata.fieldCapabilities();

        assertEquals(List.of("API", "ARRAY", "BOOLEAN", "DATA_INTERVAL", "DATE",
                "DATETIME", "ENUM", "NUMBER", "STRING"), List.copyOf(capabilities.keySet()));
        assertEquals(List.of("currency", "number"), capabilities.get("NUMBER"));
        assertThrows(UnsupportedOperationException.class,
                () -> capabilities.put("UNKNOWN", List.of("input")));
        assertThrows(UnsupportedOperationException.class,
                () -> capabilities.get("STRING").add("unknown"));
    }
}
