package com.hk.workflow.flowable;

import org.flowable.engine.RepositoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.repository.Deployment;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.engine.runtime.ProcessInstanceBuilder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Flowable 定义与运行时薄适配器。
 *
 * @author hk
 * @date 2026-10-13 13:57:10
 */
@Component
public class FlowableEngineAdapter {

    private final RepositoryService repositoryService;
    private final RuntimeService runtimeService;

    /**
     * 创建 Flowable 引擎适配器。
     *
     * @param repositoryService 定义服务
     * @param runtimeService    运行时服务
     */
    public FlowableEngineAdapter(RepositoryService repositoryService, RuntimeService runtimeService) {
        this.repositoryService = repositoryService;
        this.runtimeService = runtimeService;
    }

    /**
     * 部署一个不可变 BPMN 版本。
     *
     * @param processCode 稳定流程编码
     * @param versionNo   业务版本号
     * @param bpmnXml     BPMN XML
     * @return 部署结果
     */
    public WorkflowDeployment deploy(String processCode, int versionNo, String bpmnXml) {
        String resourceName = processCode + "-v" + versionNo + ".bpmn20.xml";
        Deployment deployment = repositoryService.createDeployment()
                .name(processCode + " v" + versionNo)
                .key(processCode + ":" + versionNo)
                .addBytes(resourceName, bpmnXml.getBytes(StandardCharsets.UTF_8))
                .deploy();
        ProcessDefinition definition = repositoryService.createProcessDefinitionQuery()
                .deploymentId(deployment.getId()).singleResult();
        return new WorkflowDeployment(deployment.getId(), definition.getId());
    }

    /**
     * 使用申请标识作为 businessKey 启动实例。
     *
     * @param processDefinitionId 流程定义标识
     * @param applicationId       全局申请标识
     * @param title               申请标题
     * @param variables           最小流程变量
     * @return 流程实例标识
     */
    public String start(String processDefinitionId, String applicationId, String title,
                        Map<String, Object> variables) {
        ProcessInstanceBuilder builder = runtimeService.createProcessInstanceBuilder()
                .processDefinitionId(processDefinitionId)
                .businessKey(applicationId)
                .name(title);
        if (variables != null) {
            variables.forEach(builder::variable);
        }
        ProcessInstance instance = builder.start();
        return instance.getId();
    }

    /**
     * 流程定义部署结果。
     *
     * @param deploymentId        部署标识
     * @param processDefinitionId 流程定义标识
     * @author hk
     * @date 2026-10-13 13:57:10
     */
    public record WorkflowDeployment(String deploymentId, String processDefinitionId) {
    }

}
