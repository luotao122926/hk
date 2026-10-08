package com.hk.workflow.domain.process;

import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.core.enums.ApprovalRuleCode;
import com.hk.workflow.core.enums.WorkflowNodeType;
import com.hk.workflow.domain.assignee.ApprovalAssigneeRuleRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * 工作流设计模型发布门禁测试。
 *
 * @author hk
 * @date 2026-09-22 15:10:00
 */
class WorkflowProcessModelValidatorTest {

    /**
     * 验证画布创建的条件卡片与汇合节点可保存发布。
     */
    @Test
    void shouldAcceptSplitRoutesAndJoin() {
        String model = """
                {"nodes":[{"nodeId":"start","nodeType":"START"},
                {"nodeId":"split","nodeType":"CONDITION","gatewayRole":"SPLIT"},
                {"nodeId":"route1","nodeType":"CONDITION","gatewayRole":"ROUTE"},
                {"nodeId":"route2","nodeType":"CONDITION","gatewayRole":"ROUTE"},
                {"nodeId":"join","nodeType":"CONDITION","gatewayRole":"JOIN"},
                {"nodeId":"end","nodeType":"END"}],"edges":[
                {"source":"start","target":"split"},{"source":"split","target":"route1"},
                {"source":"split","target":"route2","defaultFlow":true},
                {"source":"route1","target":"join"},{"source":"route2","target":"join"},
                {"source":"join","target":"end"}]}
                """;
        assertDoesNotThrow(() -> validator.validate(model));
        assertThrows(ServiceException.class, () -> validator.validate(model.replace("\"gatewayRole\":\"JOIN\"", "\"gatewayRole\":\"ROUTE\"")));
        assertThrows(ServiceException.class, () -> validator.validate(model.replace("\"gatewayRole\":\"SPLIT\"", "\"gatewayRole\":\"JOIN\"")));
    }

    private ApprovalAssigneeRuleRegistry ruleRegistry;
    private WorkflowProcessModelValidator validator;

    /**
     * 创建隔离的规则注册中心替身。
     */
    @BeforeEach
    void setUp() {
        ruleRegistry = mock(ApprovalAssigneeRuleRegistry.class);
        validator = new WorkflowProcessModelValidator(ruleRegistry);
    }

    /**
     * 验证审批节点、抄送节点和完整连线可以通过校验。
     */
    @Test
    void shouldAcceptConnectedModelAndValidateCcRule() {
        String model = """
                {"businessType":"PURCHASE","nodes":[
                  {"nodeId":"start","nodeType":"START"},
                  {"nodeId":"approve","nodeType":"APPROVAL","assigneeRuleCode":"ROLE_USERS",
                   "assigneeRuleParams":{"roleIds":["2"]}},
                  {"nodeId":"cc","nodeType":"CC","assigneeRuleCode":"SPECIFIED_USERS",
                   "assigneeRuleParams":{"userIds":["1"]}},
                  {"nodeId":"end","nodeType":"END"}],
                 "edges":[{"source":"start","target":"approve"},{"source":"approve","target":"cc"},
                          {"source":"cc","target":"end"}]}
                """;

        assertDoesNotThrow(() -> validator.validate(model));
        verify(ruleRegistry).validate(eq(ApprovalRuleCode.SPECIFIED_USERS), eq(WorkflowNodeType.CC), anyMap());
    }

    /**
     * 验证孤立节点不能进入流程版本。
     */
    @Test
    void shouldRejectOrphanNode() {
        String model = """
                {"nodes":[
                  {"nodeId":"start","nodeType":"START"},
                  {"nodeId":"orphan","nodeType":"APPROVAL","assigneeRuleCode":"SPECIFIED_USERS",
                   "assigneeRuleParams":{"userIds":["1"]}},
                  {"nodeId":"end","nodeType":"END"}],
                 "edges":[{"source":"start","target":"end"}]}
                """;

        assertThrows(ServiceException.class, () -> validator.validate(model));
    }

    /**
     * 验证流程版本发布拒绝不存在的表单字段引用。
     */
    @Test
    void shouldRejectUnknownFormFieldReference() {
        String model = """
                {"businessType":"PURCHASE","nodes":[
                  {"nodeId":"start","nodeType":"START","formFieldBindings":["missing"]},
                  {"nodeId":"end","nodeType":"END"}],
                 "edges":[{"source":"start","target":"end"}]}
                """;
        String schema = """
                {"fields":[{"key":"amount","label":"金额","dataType":"NUMBER","component":"number"}]}
                """;

        assertThrows(ServiceException.class,
                () -> validator.validateForPublish(model, schema, "PURCHASE"));
    }

    /**
     * 验证发起人选人规则必须提供非空且唯一的选择键。
     */
    @Test
    void shouldRejectBlankStarterSelectionKey() {
        String model = """
                {"nodes":[
                  {"nodeId":"start","nodeType":"START"},
                  {"nodeId":"approve","nodeType":"APPROVAL","assigneeRuleCode":"STARTER_SELECTED",
                   "assigneeRuleParams":{"selectionKey":"","minCount":1,"maxCount":1}},
                  {"nodeId":"end","nodeType":"END"}],
                 "edges":[{"source":"start","target":"approve"},{"source":"approve","target":"end"}]}
                """;

        assertThrows(ServiceException.class, () -> validator.validate(model));
    }

    /**
     * 验证客户端不能绕过受控模型直接提交表达式。
     */
    @Test
    void shouldRejectRawConditionExpression() {
        String model = """
                {"nodes":[{"nodeId":"start","nodeType":"START"},{"nodeId":"end","nodeType":"END"}],
                 "edges":[{"source":"start","target":"end","conditionExpression":"${true}"}]}
                """;

        assertThrows(ServiceException.class, () -> validator.validate(model));
    }

    /**
     * 验证节点字段权限必须使用受控值域。
     */
    @Test
    void shouldRejectUnknownFieldPermission() {
        String model = """
                {"nodes":[
                  {"nodeId":"start","nodeType":"START"},
                  {"nodeId":"approve","nodeType":"APPROVAL","assigneeRuleCode":"SPECIFIED_USERS",
                   "assigneeRuleParams":{"userIds":["1"]},"fieldPermissions":{"amount":"EXECUTE"}},
                  {"nodeId":"end","nodeType":"END"}],
                 "edges":[{"source":"start","target":"approve"},{"source":"approve","target":"end"}]}
                """;

        assertThrows(ServiceException.class, () -> validator.validate(model));
    }

    /**
     * 验证旧版草稿的审批校验字段不影响模型读取。
     */
    @Test
    void shouldAcceptLegacyBusinessValidationField() {
        String model = """
                {"nodes":[
                  {"nodeId":"start","nodeType":"START"},
                  {"nodeId":"approve","nodeType":"APPROVAL","assigneeRuleCode":"SPECIFIED_USERS",
                   "assigneeRuleParams":{"userIds":["1"]},"businessApprovalValidation":true},
                  {"nodeId":"end","nodeType":"END"}],
                 "edges":[{"source":"start","target":"approve"},{"source":"approve","target":"end"}]}
                """;

        assertDoesNotThrow(() -> validator.validate(model));
    }

    /**
     * 验证旧版模型即使在非审批节点包含废弃字段也不影响发布。
     */
    @Test
    void shouldIgnoreLegacyBusinessValidationOnNonApprovalNode() {
        String model = """
                {"nodes":[
                  {"nodeId":"start","nodeType":"START","businessApprovalValidation":true},
                  {"nodeId":"end","nodeType":"END"}],
                 "edges":[{"source":"start","target":"end"}]}
                """;

        assertDoesNotThrow(() -> validator.validate(model));
    }
}
