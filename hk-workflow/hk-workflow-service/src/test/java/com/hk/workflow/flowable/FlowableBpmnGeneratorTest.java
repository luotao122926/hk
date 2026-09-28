package com.hk.workflow.flowable;

import org.flowable.bpmn.converter.BpmnXMLConverter;
import org.flowable.bpmn.model.BpmnModel;
import org.flowable.bpmn.model.MultiInstanceLoopCharacteristics;
import org.flowable.bpmn.model.UserTask;
import org.flowable.common.engine.impl.util.io.StringStreamSource;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 服务端 BPMN 生成器测试。
 *
 * @author hk
 * @date 2026-09-21 18:30:00
 */
class FlowableBpmnGeneratorTest {

    /**
     * 验证受控流程模型可以生成带审批监听器的可解析 BPMN。
     */
    @Test
    void shouldGenerateParseableBpmnWithAssignmentListener() {
        String model = """
                {"nodes":[
                  {"nodeId":"start","nodeType":"START","label":"发起"},
                  {"nodeId":"approve","nodeType":"APPROVAL","label":"审批",
                   "assigneeRuleCode":"SPECIFIED_USERS","assigneeRuleParams":{"userIds":["1"]}},
                  {"nodeId":"end","nodeType":"END","label":"结束"}],
                 "edges":[{"source":"start","target":"approve"},{"source":"approve","target":"end"}]}
                """;
        String xml = new FlowableBpmnGenerator().generate("purchase_apply", 1, model);

        assertTrue(xml.contains("workflowTaskAssignmentListener"));
        BpmnModel parsed = new BpmnXMLConverter()
                .convertToBpmnModel(new StringStreamSource(xml), false, false);
        assertNotNull(parsed.getMainProcess());
        assertEquals("purchase_apply", parsed.getMainProcess().getId());
    }

    /**
     * 验证会签节点编译为多实例集合表达式。
     */
    @Test
    void shouldGenerateMultiInstanceCountersign() {
        String model = """
                {"nodes":[
                  {"nodeId":"start","nodeType":"START"},
                  {"nodeId":"joint","nodeType":"COUNTERSIGN","assigneeRuleCode":"ROLE_USERS",
                   "assigneeRuleParams":{"roleIds":["2"]},"approvalMode":"ALL"},
                  {"nodeId":"end","nodeType":"END"}],
                 "edges":[{"source":"start","target":"joint"},{"source":"joint","target":"end"}]}
                """;
        String xml = new FlowableBpmnGenerator().generate("joint_apply", 2, model);

        assertTrue(xml.contains("multiInstanceLoopCharacteristics"));
        assertTrue(xml.contains("workflowAssigneeExpressionResolver"));
        assertTrue(new String(xml.getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8).contains("joint_apply"));
        BpmnModel parsed = new BpmnXMLConverter()
                .convertToBpmnModel(new StringStreamSource(xml), false, false);
        UserTask task = (UserTask) parsed.getMainProcess().getFlowElement("joint");
        MultiInstanceLoopCharacteristics loop = task.getLoopCharacteristics();
        assertEquals("${workflowAssigneeExpressionResolver.resolveUsers(execution, 'joint')}",
                loop.getInputDataItem());
    }
}
