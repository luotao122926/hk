package com.hk.workflow.domain.process;

import com.alibaba.fastjson2.JSONObject;
import com.hk.common.core.exception.ServiceException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 分支条件类型校验与数值、文本、人员判断测试。
 *
 * @author hk
 * @date 2026-10-08 15:10:00
 */
class WorkflowBranchConditionSupportTest {

    /**
     * 创建结构化分支条件。
     *
     * @param field    字段编码
     * @param operator 比较方式
     * @param value    比较值
     * @return 条件对象
     */
    private static JSONObject condition(String field, String operator, Object value) {
        return JSONObject.of("field", field, "operator", operator, "value", value);
    }

    /**
     * 金额按数值而不是字符串顺序比较，且兼容不同小数精度。
     */
    @Test
    void shouldCompareAmountsNumerically() {
        Map<String, Object> data = Map.of("amount", new BigDecimal("100.00"));
        assertTrue(WorkflowBranchConditionSupport.matches(condition("amount", "GT", 20), data));
        assertTrue(WorkflowBranchConditionSupport.matches(condition("amount", "EQ", 100), data));
        assertFalse(WorkflowBranchConditionSupport.matches(condition("amount", "LT", 99), data));
    }

    /**
     * 文本支持相等、包含与不包含，空字段不匹配条件。
     */
    @Test
    void shouldMatchStringsAndMissingValues() {
        Map<String, Object> data = Map.of("reason", "采购办公用品");
        assertTrue(WorkflowBranchConditionSupport.matches(condition("reason", "CONTAINS", "办公"), data));
        assertTrue(WorkflowBranchConditionSupport.matches(condition("reason", "NOT_CONTAINS", "请假"), data));
        assertFalse(WorkflowBranchConditionSupport.matches(condition("reason", "EQ", "办公"), data));
        assertFalse(WorkflowBranchConditionSupport.matches(condition("missing", "NE", "value"), data));
    }

    /**
     * 人员成员按完整标识匹配，单人等于只允许集合中唯一成员。
     */
    @Test
    void shouldMatchExactPersonnelIds() {
        JSONObject field = JSONObject.of(
                "sourceType", "BUSINESS",
                "dataType", "STRING",
                "multiple", true,
                "conditionEnabled", true);
        assertTrue(WorkflowBranchConditionSupport.matches(condition("users", "CONTAINS", "2"), Map.of("users", List.of(1, 2)), field));
        assertFalse(WorkflowBranchConditionSupport.matches(condition("users", "CONTAINS", "2"), Map.of("users", "12"), field));
        assertFalse(WorkflowBranchConditionSupport.matches(condition("users", "EQ", "2"), Map.of("users", List.of("1", "2")), field));
        assertTrue(WorkflowBranchConditionSupport.matches(condition("users", "EQ", "2"), Map.of("users", List.of("2")), field));
    }

    /**
     * 发布时禁止不存在的字段和与字段类型不兼容的操作符。
     */
    @Test
    void shouldRejectInvalidFieldConditions() {
        JSONObject text = JSONObject.of("dataType", "STRING", "component", "input");
        JSONObject number = JSONObject.of("dataType", "NUMBER", "component", "currency");
        assertThrows(ServiceException.class, () -> WorkflowBranchConditionSupport.validateField(condition("amount", "CONTAINS", 1), number));
        assertThrows(ServiceException.class, () -> WorkflowBranchConditionSupport.validateField(condition("reason", "GT", "a"), text));
        assertThrows(ServiceException.class, () -> WorkflowBranchConditionSupport.validateField(condition("amount", "EQ", "100"), number));
        assertThrows(ServiceException.class, () -> WorkflowBranchConditionSupport.validateField(condition("missing", "EQ", 1), null));
    }

    /**
     * 条件为空时表示无条件分支，未知操作符与对象比较值拒绝执行。
     */
    @Test
    void shouldRejectExecutableOrComplexInput() {
        assertTrue(WorkflowBranchConditionSupport.matches(null, Map.of()));
        assertThrows(ServiceException.class, () -> WorkflowBranchConditionSupport.validate(condition("reason", "SCRIPT", "x")));
        assertThrows(ServiceException.class, () -> WorkflowBranchConditionSupport.validate(condition("reason", "EQ", Map.of("script", "x"))));
    }
}
