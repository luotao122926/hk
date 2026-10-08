package com.hk.workflow.flowable;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.domain.process.WorkflowProcessModelSupport;
import org.flowable.bpmn.converter.BpmnXMLConverter;
import org.flowable.bpmn.model.BaseElement;
import org.flowable.bpmn.model.BpmnModel;
import org.flowable.bpmn.model.EndEvent;
import org.flowable.bpmn.model.ExclusiveGateway;
import org.flowable.bpmn.model.ExtensionElement;
import org.flowable.bpmn.model.FlowElement;
import org.flowable.bpmn.model.FlowableListener;
import org.flowable.bpmn.model.ImplementationType;
import org.flowable.bpmn.model.InclusiveGateway;
import org.flowable.bpmn.model.MultiInstanceLoopCharacteristics;
import org.flowable.bpmn.model.SequenceFlow;
import org.flowable.bpmn.model.ServiceTask;
import org.flowable.bpmn.model.StartEvent;
import org.flowable.bpmn.model.UserTask;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 将受控 HK 流程设计模型编译为 Flowable BPMN。
 *
 * @author hk
 * @date 2026-10-08 15:10:00
 */
@Component
public class FlowableBpmnGenerator {

    private static final String HK_NAMESPACE = "https://hk.com/schema/workflow";
    private static final String HK_PREFIX = "hk";

    /**
     * 生成可部署的 BPMN XML。
     *
     * @param processCode 稳定流程编码
     * @param versionNo   流程版本号
     * @param modelJson   受控流程设计模型
     * @return BPMN XML
     */
    public String generate(String processCode, int versionNo, String modelJson) {
        JSONObject model = WorkflowProcessModelSupport.parse(modelJson);
        BpmnModel bpmnModel = new BpmnModel();
        bpmnModel.addNamespace(HK_PREFIX, HK_NAMESPACE);
        org.flowable.bpmn.model.Process process = new org.flowable.bpmn.model.Process();
        process.setId(processCode);
        process.setName(processCode + " v" + versionNo);
        process.setExecutable(true);

        Map<String, FlowElement> elements = addNodes(process, model.getJSONArray("nodes"));
        addEdges(process, model.getJSONArray("edges"), elements);
        bpmnModel.addProcess(process);
        try {
            return new String(new BpmnXMLConverter().convertToXML(bpmnModel), StandardCharsets.UTF_8);
        } catch (RuntimeException exception) {
            throw new ServiceException("流程模型无法生成 BPMN XML: " + exception.getMessage());
        }
    }

    private static Map<String, FlowElement> addNodes(org.flowable.bpmn.model.Process process, JSONArray nodes) {
        Map<String, FlowElement> elements = new LinkedHashMap<>();
        for (int index = 0; index < nodes.size(); index++) {
            JSONObject node = nodes.getJSONObject(index);
            String nodeId = WorkflowProcessModelSupport.nodeId(node);
            FlowElement element = createElement(node);
            element.setId(nodeId);
            element.setName(WorkflowProcessModelSupport.label(node));
            addNodeExtensions(element, node);
            process.addFlowElement(element);
            elements.put(nodeId, element);
        }
        return elements;
    }

    /**
     * 创建流程节点，并行分支使用包容网关以汇合实际命中的所有路径。
     *
     * @param node 节点定义
     * @return 引擎节点
     */
    private static FlowElement createElement(JSONObject node) {
        String nodeType = WorkflowProcessModelSupport.nodeType(node);
        return switch (nodeType) {
            case "START" -> new StartEvent();
            case "END" -> new EndEvent();
            case "APPROVAL" -> createApprovalTask();
            case "COUNTERSIGN" -> createCountersignTask(node);
            case "CONDITION" -> new ExclusiveGateway();
            case "PARALLEL" -> new InclusiveGateway();
            case "CC" -> createCcTask();
            default -> throw new ServiceException("不支持的流程节点类型: " + nodeType);
        };
    }

    private static UserTask createApprovalTask() {
        UserTask task = new UserTask();
        FlowableListener listener = new FlowableListener();
        listener.setEvent("create");
        listener.setImplementationType(ImplementationType.IMPLEMENTATION_TYPE_DELEGATEEXPRESSION);
        listener.setImplementation("${workflowTaskAssignmentListener}");
        task.getTaskListeners().add(listener);
        return task;
    }

    private static UserTask createCountersignTask(JSONObject node) {
        UserTask task = new UserTask();
        task.setAssignee("${workflowAssignee}");
        MultiInstanceLoopCharacteristics loop = new MultiInstanceLoopCharacteristics();
        String nodeId = WorkflowProcessModelSupport.nodeId(node);
        loop.setInputDataItem("${workflowAssigneeExpressionResolver.resolveUsers(execution, '" + nodeId + "')}");
        loop.setElementVariable("workflowAssignee");
        loop.setSequential("SEQUENTIAL".equalsIgnoreCase(node.getString("multiInstanceMode")));
        if ("ANY".equalsIgnoreCase(node.getString("approvalMode"))) {
            loop.setCompletionCondition("${nrOfCompletedInstances > 0}");
        }
        task.setLoopCharacteristics(loop);
        return task;
    }

    private static ServiceTask createCcTask() {
        ServiceTask task = new ServiceTask();
        task.setImplementationType(ImplementationType.IMPLEMENTATION_TYPE_DELEGATEEXPRESSION);
        task.setImplementation("${workflowCcTaskDelegate}");
        return task;
    }

    /**
     * 将受控连线编译为引擎顺序流，条件值留在冻结模型中进行计算。
     *
     * @param process 流程模型
     * @param edges 连线集合
     * @param elements 节点映射
     */
    private static void addEdges(org.flowable.bpmn.model.Process process, JSONArray edges,
                                 Map<String, FlowElement> elements) {
        for (int index = 0; index < edges.size(); index++) {
            JSONObject edge = edges.getJSONObject(index);
            String source = edge.getString("source");
            String target = edge.getString("target");
            if (!elements.containsKey(source) || !elements.containsKey(target)) {
                throw new ServiceException("流程连线引用了不存在的节点");
            }
            SequenceFlow sequenceFlow = new SequenceFlow();
            sequenceFlow.setId(edge.getString("id") == null ? "flow_" + index + "_" + source + "_" + target
                    : edge.getString("id"));
            sequenceFlow.setSourceRef(source);
            sequenceFlow.setTargetRef(target);
            if (edge.getJSONObject("condition") != null) {
                if (!source.matches("[A-Za-z][A-Za-z0-9_-]{0,127}") || !target.matches("[A-Za-z][A-Za-z0-9_-]{0,127}")) {
                    throw new ServiceException("分支节点编码非法");
                }
                sequenceFlow.setConditionExpression("${workflowBranchConditionResolver.matches(execution, '" + source + "', '" + target + "')}");
            }
            if (Boolean.TRUE.equals(edge.getBoolean("defaultFlow")) && elements.get(source) instanceof ExclusiveGateway gateway) {
                gateway.setDefaultFlow(sequenceFlow.getId());
            }
            String conditionExpression = edge.getString("conditionExpression");
            if (conditionExpression != null && !conditionExpression.isBlank()) {
                sequenceFlow.setConditionExpression(conditionExpression.trim());
            }
            process.addFlowElement(sequenceFlow);
        }
    }

    private static void addNodeExtensions(BaseElement element, JSONObject node) {
        addExtension(element, "nodeType", WorkflowProcessModelSupport.nodeType(node));
        addExtension(element, "assigneeRuleCode", node.getString("assigneeRuleCode"));
        JSONObject parameters = WorkflowProcessModelSupport.ruleParams(node);
        addExtension(element, "assigneeRuleParams", parameters == null ? null : parameters.toJSONString());
        addExtension(element, "fieldPermissions", jsonText(node, "fieldPermissions"));
        addExtension(element, "allowedActions", jsonText(node, "allowedActions"));
        addExtension(element, "notificationPolicy", jsonText(node, "notificationPolicy"));
    }

    private static String jsonText(JSONObject node, String key) {
        Object value = node.get(key);
        return value == null ? null : JSONObject.toJSONString(value);
    }

    private static void addExtension(BaseElement element, String name, String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        ExtensionElement extension = new ExtensionElement();
        extension.setName(name);
        extension.setNamespace(HK_NAMESPACE);
        extension.setNamespacePrefix(HK_PREFIX);
        extension.setElementText(value);
        element.addExtensionElement(extension);
    }
}
