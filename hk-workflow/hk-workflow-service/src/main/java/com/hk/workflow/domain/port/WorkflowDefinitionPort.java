package com.hk.workflow.domain.port;

/**
 * 工作流定义部署端口。
 *
 * @author hk
 */
public interface WorkflowDefinitionPort {

    /**
     * 部署 BPMN 流程定义。
     *
     * @param processCode 稳定流程编码
     * @param versionNo   业务版本号
     * @param bpmnXml     BPMN XML
     * @return 部署结果
     */
    WorkflowDeployment deploy(String processCode, int versionNo, String bpmnXml);

    /**
     * 流程定义部署结果。
     *
     * @param deploymentId       部署标识
     * @param processDefinitionId 流程定义标识
     * @author hk
     */
    record WorkflowDeployment(String deploymentId, String processDefinitionId) {
    }
}
