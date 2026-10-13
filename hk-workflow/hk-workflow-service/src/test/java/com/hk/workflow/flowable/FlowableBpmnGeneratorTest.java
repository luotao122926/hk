package com.hk.workflow.flowable;

import org.flowable.bpmn.converter.BpmnXMLConverter;
import org.flowable.bpmn.model.BpmnModel;
import org.flowable.bpmn.model.MultiInstanceLoopCharacteristics;
import org.flowable.bpmn.model.UserTask;
import org.flowable.bpmn.model.InclusiveGateway;
import org.flowable.bpmn.model.ExclusiveGateway;
import org.flowable.bpmn.model.SequenceFlow;
import org.flowable.common.engine.impl.util.io.StringStreamSource;
import org.flowable.validation.ProcessValidatorFactory;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 服务端 BPMN 生成器测试。
 *
 * @author hk
 * @date 2026-10-13 14:16:09
 */
class FlowableBpmnGeneratorTest {

    /**
     * 验证画布的分支、透明条件卡片与汇合结构通过引擎部署前校验。
     */
    @Test
    void shouldCompileCanvasSplitAndJoinForBothGatewayTypes() {
        String model = """
                {"nodes":[{"nodeId":"start","nodeType":"START"},
                {"nodeId":"split","nodeType":"CONDITION","gatewayRole":"SPLIT"},
                {"nodeId":"route1","nodeType":"CONDITION","gatewayRole":"ROUTE"},
                {"nodeId":"route2","nodeType":"CONDITION","gatewayRole":"ROUTE"},
                {"nodeId":"join","nodeType":"CONDITION","gatewayRole":"JOIN"},
                {"nodeId":"end","nodeType":"END"}],"edges":[
                {"source":"start","target":"split"},
                {"id":"branch1","source":"split","target":"route1","condition":{"field":"amount","operator":"GT","value":100}},
                {"source":"split","target":"route2","defaultFlow":true},
                {"source":"route1","target":"join"},{"source":"route2","target":"join"},
                {"source":"join","target":"end"}]}
                """;
        for (String type : new String[]{"CONDITION", "PARALLEL"}) {
            String source = model.replace("CONDITION", type);
            if ("PARALLEL".equals(type)) {
                source = source.replace(",\"defaultFlow\":true", "");
            }
            String xml = new FlowableBpmnGenerator().generate("canvas_" + type.toLowerCase(), 1, source);
            BpmnModel parsed = new BpmnXMLConverter().convertToBpmnModel(new StringStreamSource(xml), false, false);
            assertTrue(new ProcessValidatorFactory().createDefaultProcessValidator().validate(parsed).isEmpty());
            assertNotNull(parsed.getMainProcess().getFlowElement("join"));
            assertNotNull(parsed.getMainProcess().getFlowElement("route1"));
        }
    }

    /**
     * 验证结构化分支生成固定解析器调用，条件并行采用匹配路径汇合的包容网关。
     */
    @Test
    void shouldCompileStructuredConditionsAndDefaultFlow() {
        String model = """
                {"nodes":[{"nodeId":"start","nodeType":"START"},
                {"nodeId":"choice","nodeType":"CONDITION"},{"nodeId":"parallel","nodeType":"PARALLEL"},
                {"nodeId":"end","nodeType":"END"}],
                "edges":[{"source":"start","target":"choice"},
                {"source":"choice","target":"parallel","condition":{"field":"amount","operator":"GT","value":100}},
                {"source":"choice","target":"end","defaultFlow":true},
                {"source":"parallel","target":"end","condition":{"field":"reason","operator":"CONTAINS","value":"采购"}}]}
                """;
        String xml = new FlowableBpmnGenerator().generate("conditional", 1, model);
        BpmnModel parsed = new BpmnXMLConverter().convertToBpmnModel(new StringStreamSource(xml), false, false);
        ExclusiveGateway choice = (ExclusiveGateway) parsed.getMainProcess().getFlowElement("choice");
        assertNotNull(choice.getDefaultFlow());
        assertTrue(parsed.getMainProcess().getFlowElement("parallel") instanceof InclusiveGateway);
        SequenceFlow branch = (SequenceFlow) parsed.getMainProcess().getFlowElement("flow_1_choice_parallel");
        assertEquals("${workflowBranchConditionResolver.matches(execution, 'choice', 'parallel')}", branch.getConditionExpression());
        assertTrue(!branch.getConditionExpression().contains("amount"));
    }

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
        assertTrue(xml.contains("workflowAssigneeResolutionService"));
        assertFalse(xml.contains("workflowAssigneeExpressionResolver"));
        assertTrue(new String(xml.getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8).contains("joint_apply"));
        BpmnModel parsed = new BpmnXMLConverter()
                .convertToBpmnModel(new StringStreamSource(xml), false, false);
        UserTask task = (UserTask) parsed.getMainProcess().getFlowElement("joint");
        MultiInstanceLoopCharacteristics loop = task.getLoopCharacteristics();
        assertEquals("${workflowAssigneeResolutionService.resolve(execution.getVariable('applicationId'), 'joint')}",
                loop.getInputDataItem());
    }
}
