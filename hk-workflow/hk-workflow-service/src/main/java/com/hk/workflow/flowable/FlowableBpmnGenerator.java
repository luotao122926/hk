package com.hk.workflow.flowable;

import com.hk.workflow.constant.WorkflowModelConstants;
import com.hk.workflow.constant.WorkflowRuntimeConstants;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.domain.process.WorkflowProcessModelSupport;
import com.hk.workflow.core.enums.WorkflowNodeType;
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
import org.flowable.task.service.delegate.TaskListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 将受控 HK 流程设计模型编译为 Flowable BPMN。
 *
 * @author hk
 * @date 2026-10-13 15:18:19
 */
@Component
public class FlowableBpmnGenerator {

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
        bpmnModel.addNamespace(WorkflowRuntimeConstants.HK_PREFIX, WorkflowRuntimeConstants.HK_NAMESPACE);
        org.flowable.bpmn.model.Process process = new org.flowable.bpmn.model.Process();
        process.setId(processCode);
        process.setName(processCode + " v" + versionNo);
        process.setExecutable(true);

        Map<String, FlowElement> elements = addNodes(process, model.getJSONArray(WorkflowModelConstants.NODES));
        addEdges(process, model.getJSONArray(WorkflowModelConstants.EDGES), elements);
        bpmnModel.addProcess(process);
        try {
            return new String(new BpmnXMLConverter().convertToXML(bpmnModel), StandardCharsets.UTF_8);
        } catch (RuntimeException exception) {
            throw new ServiceException("流程模型无法生成 BPMN XML: " + exception.getMessage());
        }
    }

    /**
     * 将画布节点加入引擎模型并建立编码索引。
     *
     * @param process 引擎流程
     * @param nodes 画布节点
     * @return 节点编码对应的引擎元素
     */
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
        assert nodeType != null;
        WorkflowNodeType type;
        try {
            type = WorkflowNodeType.valueOf(nodeType);
        } catch (IllegalArgumentException exception) {
            throw new ServiceException("不支持的流程节点类型: " + nodeType);
        }
        return switch (type) {
            case START -> new StartEvent();
            case END -> new EndEvent();
            case APPROVAL -> createApprovalTask();
            case COUNTERSIGN -> createCountersignTask(node);
            case CONDITION -> new ExclusiveGateway();
            case PARALLEL -> new InclusiveGateway();
            case CC -> createCcTask();
            default -> {
                throw new ServiceException("不支持的流程节点类型: " + nodeType);
            }
        };
    }

    /**
     * 创建带审批人分配监听器的用户任务。
     *
     * @return 引擎用户任务
     */
    private static UserTask createApprovalTask() {
        UserTask task = new UserTask();
        FlowableListener listener = new FlowableListener();
        listener.setEvent(TaskListener.EVENTNAME_CREATE);
        listener.setImplementationType(ImplementationType.IMPLEMENTATION_TYPE_DELEGATEEXPRESSION);
        listener.setImplementation("${" + WorkflowRuntimeConstants.ASSIGNMENT_LISTENER_BEAN + "}");
        task.getTaskListeners().add(listener);
        return task;
    }

    /**
     * 创建会签任务，直接调用审批人解析服务生成多实例集合。
     *
     * @param node 会签节点配置
     * @return 多实例用户任务
     */
    private static UserTask createCountersignTask(JSONObject node) {
        UserTask task = new UserTask();
        task.setAssignee("${" + WorkflowRuntimeConstants.ASSIGNEE + "}");
        MultiInstanceLoopCharacteristics loop = new MultiInstanceLoopCharacteristics();
        String nodeId = WorkflowProcessModelSupport.nodeId(node);
        loop.setInputDataItem("${" + WorkflowRuntimeConstants.ASSIGNEE_RESOLVER_BEAN
                + ".resolve(execution.getVariable('" + WorkflowRuntimeConstants.APPLICATION_ID + "'), '"
                + nodeId + "')}");
        loop.setElementVariable(WorkflowRuntimeConstants.ASSIGNEE);
        loop.setSequential(WorkflowModelConstants.MULTI_INSTANCE_SEQUENTIAL.equalsIgnoreCase(node.getString(WorkflowModelConstants.MULTI_INSTANCE_MODE)));
        if (WorkflowModelConstants.APPROVAL_ANY.equalsIgnoreCase(node.getString(WorkflowModelConstants.APPROVAL_MODE))) {
            loop.setCompletionCondition(WorkflowRuntimeConstants.ANY_APPROVAL_COMPLETION_CONDITION);
        }
        task.setLoopCharacteristics(loop);
        return task;
    }

    /**
     * 创建由抄送委托处理的服务任务。
     *
     * @return 引擎服务任务
     */
    private static ServiceTask createCcTask() {
        ServiceTask task = new ServiceTask();
        task.setImplementationType(ImplementationType.IMPLEMENTATION_TYPE_DELEGATEEXPRESSION);
        task.setImplementation("${" + WorkflowRuntimeConstants.CC_DELEGATE_BEAN + "}");
        return task;
    }

    /**
     * 将受控连线编译为引擎顺序流，条件值留在发布模型中进行计算。
     *
     * @param process 流程模型
     * @param edges 连线集合
     * @param elements 节点映射
     */
    private static void addEdges(org.flowable.bpmn.model.Process process, JSONArray edges,
                                 Map<String, FlowElement> elements) {
        for (int index = 0; index < edges.size(); index++) {
            JSONObject edge = edges.getJSONObject(index);
            String source = edge.getString(WorkflowModelConstants.SOURCE);
            String target = edge.getString(WorkflowModelConstants.TARGET);
            if (!elements.containsKey(source) || !elements.containsKey(target)) {
                throw new ServiceException("流程连线引用了不存在的节点");
            }
            SequenceFlow sequenceFlow = new SequenceFlow();
            sequenceFlow.setId(edge.getString(WorkflowModelConstants.ID) == null ? WorkflowRuntimeConstants.SEQUENCE_FLOW_ID_PREFIX + index + "_" + source + "_" + target
                    : edge.getString(WorkflowModelConstants.ID));
            sequenceFlow.setSourceRef(source);
            sequenceFlow.setTargetRef(target);
            if (edge.getJSONObject(WorkflowModelConstants.CONDITION) != null) {
                if (!source.matches(WorkflowModelConstants.NODE_CODE_PATTERN) || !target.matches(WorkflowModelConstants.NODE_CODE_PATTERN)) {
                    throw new ServiceException("分支节点编码非法");
                }
                sequenceFlow.setConditionExpression("${" + WorkflowRuntimeConstants.CONDITION_RESOLVER_BEAN
                        + ".matches(execution, '" + source + "', '" + target + "')}");
            }
            if (Boolean.TRUE.equals(edge.getBoolean(WorkflowModelConstants.DEFAULT_FLOW)) && elements.get(source) instanceof ExclusiveGateway gateway) {
                gateway.setDefaultFlow(sequenceFlow.getId());
            }
            String conditionExpression = edge.getString(WorkflowModelConstants.CONDITION_EXPRESSION);
            if (conditionExpression != null && !conditionExpression.isBlank()) {
                sequenceFlow.setConditionExpression(conditionExpression.trim());
            }
            process.addFlowElement(sequenceFlow);
        }
    }

    /**
     * 将受控节点策略写入 BPMN 扩展。
     *
     * @param element 引擎元素
     * @param node 画布节点
     */
    private static void addNodeExtensions(BaseElement element, JSONObject node) {
        addExtension(element, WorkflowModelConstants.NODE_TYPE, WorkflowProcessModelSupport.nodeType(node));
        addExtension(element, WorkflowModelConstants.ASSIGNEE_RULE_CODE, node.getString(WorkflowModelConstants.ASSIGNEE_RULE_CODE));
        JSONObject parameters = WorkflowProcessModelSupport.ruleParams(node);
        addExtension(element, WorkflowModelConstants.ASSIGNEE_RULE_PARAMS, parameters == null ? null : parameters.toJSONString());
        addExtension(element, WorkflowModelConstants.FIELD_PERMISSIONS, jsonText(node, WorkflowModelConstants.FIELD_PERMISSIONS));
        addExtension(element, WorkflowModelConstants.ALLOWED_ACTIONS, jsonText(node, WorkflowModelConstants.ALLOWED_ACTIONS));
        addExtension(element, WorkflowModelConstants.NOTIFICATION_POLICY, jsonText(node, WorkflowModelConstants.NOTIFICATION_POLICY));
    }

    /**
     * 读取并序列化指定节点策略字段。
     *
     * @param node 画布节点
     * @param key 策略字段键
     * @return 序列化策略，无值时为空
     */
    private static String jsonText(JSONObject node, String key) {
        Object value = node.get(key);
        return value == null ? null : JSONObject.toJSONString(value);
    }

    /**
     * 向引擎元素写入非空扩展配置。
     *
     * @param element 引擎元素
     * @param name 扩展名称
     * @param value 扩展值
     */
    private static void addExtension(BaseElement element, String name, String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        ExtensionElement extension = new ExtensionElement();
        extension.setName(name);
        extension.setNamespace(WorkflowRuntimeConstants.HK_NAMESPACE);
        extension.setNamespacePrefix(WorkflowRuntimeConstants.HK_PREFIX);
        extension.setElementText(value);
        element.addExtensionElement(extension);
    }
}
