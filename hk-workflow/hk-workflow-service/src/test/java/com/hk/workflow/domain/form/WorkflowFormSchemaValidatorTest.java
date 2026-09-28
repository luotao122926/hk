package com.hk.workflow.domain.form;

import com.hk.workflow.config.WorkflowFormProperties;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.hk.common.core.common.factory.CommonEnumFactory;
import com.hk.common.core.enums.BaseCodeEnum;
import com.hk.common.core.exception.ServiceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 工作流表单 Schema 与提交数据校验测试。
 *
 * @author hk
 * @date 2026-09-21 20:30:00
 */
class WorkflowFormSchemaValidatorTest {

    private WorkflowFormSchemaValidator validator;

    /**
     * 创建包含固定枚举目录和 API 允许列表的校验器。
     */
    @BeforeEach
    void setUp() {
        CommonEnumFactory enumFactory = mock(CommonEnumFactory.class);
        when(enumFactory.getEnumTypes()).thenReturn(List.of("ApprovalLevel"));
        when(enumFactory.getByName("ApprovalLevel")).thenReturn(List.of(ApprovalLevel.NORMAL, ApprovalLevel.URGENT));
        WorkflowFormProperties properties = new WorkflowFormProperties();
        properties.setAllowedApiPaths(List.of("/system/dept/options"));
        validator = new WorkflowFormSchemaValidator(enumFactory, properties);
    }

    /**
     * 验证 Schema 会规范化字段元数据和 API 参数。
     */
    @Test
    void shouldNormalizeSchemaMetadata() {
        String schema = """
                {"fields":[
                  {"key":"reason","label":"原因","dataType":"string","component":"textarea",
                   "dataSource":"ignored"},
                  {"key":"deptId","label":"部门","dataType":"api","component":"department",
                   "dataSource":"/system/dept/options","dataSourceParams":[
                     {"name":"status","source":"fixed","value":"0"}]}
                ]}
                """;

        JSONObject normalized = JSON.parseObject(validator.normalizeSchema(schema));

        assertEquals("1.0", normalized.getString("schemaVersion"));
        assertEquals("STRING", normalized.getJSONArray("fields").getJSONObject(0).getString("dataType"));
        assertEquals(10, normalized.getJSONArray("fields").getJSONObject(0).getIntValue("orderNum"));
        assertEquals("FIXED", normalized.getJSONArray("fields").getJSONObject(1)
                .getJSONArray("dataSourceParams").getJSONObject(0).getString("source"));
    }

    /**
     * 验证字段类型、静态选项和受控必填规则会在提交时执行。
     */
    @Test
    void shouldValidateDataAndBuildDisplaySnapshot() {
        String schema = """
                {"fields":[
                  {"key":"amount","label":"金额","dataType":"NUMBER","component":"currency",
                   "required":true,"props":{"min":0,"scale":2}},
                  {"key":"level","label":"级别","dataType":"ENUM","component":"select",
                   "dataSource":"ApprovalLevel"},
                  {"key":"category","label":"类别","dataType":"ARRAY","component":"select",
                   "dataSource":"[{\\\"label\\\":\\\"办公\\\",\\\"value\\\":\\\"OFFICE\\\"}]"},
                  {"key":"reason","label":"原因","dataType":"STRING","component":"textarea"}
                ],"rules":[
                  {"code":"reasonWhenUrgent","type":"REQUIRED_WHEN","targetField":"reason",
                   "condition":{"field":"level","operator":"EQ","value":"URGENT"}}
                ]}
                """;

        Map<String, Object> display = validator.validateData(schema,
                Map.of("amount", 12800.50, "level", "NORMAL", "category", "OFFICE", "reason", ""));

        assertEquals("￥12,800.50", display.get("amount"));
        assertEquals("普通", display.get("level"));
        assertEquals("办公", display.get("category"));
        Map<String, Object> withoutOptional = validator.validateData(schema,
                Map.of("amount", 10, "level", "NORMAL", "category", "OFFICE"));
        assertFalse(withoutOptional.containsKey("reason"));
        assertThrows(ServiceException.class, () -> validator.validateData(schema,
                Map.of("amount", 10, "level", "URGENT", "category", "OFFICE", "reason", "")));
    }

    /**
     * 验证未授权 API 路径和保留分页参数不能进入表单版本。
     */
    @Test
    void shouldRejectUnsafeApiSource() {
        String unauthorized = """
                {"fields":[{"key":"supplier","label":"供应商","dataType":"API","component":"select",
                "dataSource":"/purchase/supplier/options"}]}
                """;
        String reservedParam = """
                {"fields":[{"key":"deptId","label":"部门","dataType":"API","component":"department",
                "dataSource":"/system/dept/options","dataSourceParams":[
                {"name":"pageSize","source":"FIXED","value":100}]}]}
                """;

        assertThrows(ServiceException.class, () -> validator.validateSchema(unauthorized));
        assertThrows(ServiceException.class, () -> validator.validateSchema(reservedParam));
    }

    /**
     * 测试使用的审批级别枚举。
     */
    private enum ApprovalLevel implements BaseCodeEnum {

        /**
         * 普通级别。
         */
        NORMAL("NORMAL", "普通"),

        /**
         * 紧急级别。
         */
        URGENT("URGENT", "紧急");

        /**
         * 枚举编码。
         */
        private final String code;

        /**
         * 枚举名称。
         */
        private final String value;

        /**
         * 创建审批级别。
         *
         * @param code  枚举编码
         * @param value 枚举名称
         */
        ApprovalLevel(String code, String value) {
            this.code = code;
            this.value = value;
        }

        /**
         * 获取枚举编码。
         *
         * @return 枚举编码
         */
        @Override
        public String getCode() {
            return code;
        }

        /**
         * 获取枚举名称。
         *
         * @return 枚举名称
         */
        @Override
        public String getValue() {
            return value;
        }

        /**
         * 获取枚举值类型。
         *
         * @return 字符串类型
         */
        @Override
        public String getValueType() {
            return "STRING";
        }
    }
}
