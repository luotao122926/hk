package com.hk.workflow.service.design;

import com.hk.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.workflow.domain.WorkflowBusinessDefinition;
import com.hk.workflow.domain.WorkflowFormVersion;
import com.hk.workflow.domain.WorkflowProcessVersion;
import com.hk.workflow.domain.dto.WorkflowProcessPublishDTO;
import com.hk.workflow.domain.enums.WorkflowVersionStatus;
import com.hk.workflow.domain.form.WorkflowFormSchemaValidator;
import com.hk.workflow.domain.port.WorkflowDefinitionPort;
import com.hk.workflow.domain.process.WorkflowProcessModelValidator;
import com.hk.workflow.flowable.FlowableBpmnGenerator;
import com.hk.workflow.service.IWorkflowBusinessDefinitionService;
import com.hk.workflow.service.IWorkflowFormVersionService;
import com.hk.workflow.service.IWorkflowProcessVersionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Objects;

/**
 * 流程版本发布服务。
 *
 * @author hk
 * @date 2026-10-08 11:01:10
 */
@Service
public class WorkflowProcessVersionPublishService {

    private final IWorkflowBusinessDefinitionService businessDefinitionService;
    private final IWorkflowFormVersionService formVersionService;
    private final IWorkflowProcessVersionService processVersionService;
    private final WorkflowFormSchemaValidator schemaValidator;
    private final WorkflowProcessModelValidator processModelValidator;
    private final WorkflowDefinitionPort definitionPort;
    private final FlowableBpmnGenerator bpmnGenerator;

    /**
     * 创建流程版本发布服务。
     *
     * @param businessDefinitionService 业务定义服务
     * @param formVersionService 表单版本持久化服务
     * @param processVersionService 流程版本持久化服务
     * @param schemaValidator 表单结构校验器
     * @param processModelValidator 流程设计模型校验器
     * @param definitionPort 流程定义部署端口
     * @param bpmnGenerator 服务端 BPMN 生成器
     */
    public WorkflowProcessVersionPublishService(
            IWorkflowBusinessDefinitionService businessDefinitionService,
            IWorkflowFormVersionService formVersionService,
            IWorkflowProcessVersionService processVersionService,
            WorkflowFormSchemaValidator schemaValidator,
            WorkflowProcessModelValidator processModelValidator,
            WorkflowDefinitionPort definitionPort,
            FlowableBpmnGenerator bpmnGenerator) {
        this.businessDefinitionService = businessDefinitionService;
        this.formVersionService = formVersionService;
        this.processVersionService = processVersionService;
        this.schemaValidator = schemaValidator;
        this.processModelValidator = processModelValidator;
        this.definitionPort = definitionPort;
        this.bpmnGenerator = bpmnGenerator;
    }

    /**
     * 原子发布流程版本及其冻结的表单版本。
     *
     * @param dto 流程版本发布请求
     */
    @Transactional(rollbackFor = Exception.class)
    public void publish(WorkflowProcessPublishDTO dto) {
        WorkflowProcessVersion process;
        if (dto.definitionCode() != null && !dto.definitionCode().isBlank() && dto.versionNo() != null) {
            WorkflowBusinessDefinition owner = businessDefinitionService.getOne(
                    new LambdaQueryWrapper<WorkflowBusinessDefinition>()
                            .eq(WorkflowBusinessDefinition::getDefinitionCode, dto.definitionCode()));
            process = owner == null ? null : processVersionService.getOne(
                    new LambdaQueryWrapper<WorkflowProcessVersion>()
                            .eq(WorkflowProcessVersion::getDefinitionId, owner.getId())
                            .eq(WorkflowProcessVersion::getVersionNo, dto.versionNo()));
        } else {
            process = dto.processVersionId() == null ? null : processVersionService.getById(dto.processVersionId());
        }
        if (process == null || !WorkflowVersionStatus.DRAFT.name().equals(process.getVersionStatus())) {
            throw new ServiceException("只能发布流程草稿版本");
        }
        WorkflowBusinessDefinition definition = businessDefinitionService.getById(process.getDefinitionId());
        WorkflowFormVersion form = formVersionService.getById(process.getFormVersionId());
        requireMatchingPackage(definition, form, process);
        if (!Objects.equals(dto.formVersion(), form.getVersion())
                || !Objects.equals(dto.processVersion(), process.getVersion())) {
            throw new ServiceException("流程或表单版本已变化，请刷新后重试");
        }
        schemaValidator.validateSchema(form.getFormSchemaJson());
        processModelValidator.validateForPublish(
                process.getModelJson(), form.getFormSchemaJson(), definition.getBusinessType());
        String bpmnXml = bpmnGenerator.generate(definition.getDefinitionCode(), process.getVersionNo(),
                process.getModelJson());
        process.setBpmnXml(bpmnXml);
        WorkflowDefinitionPort.WorkflowDeployment deployment = definitionPort.deploy(
                definition.getDefinitionCode(), process.getVersionNo(), bpmnXml);
        Date now = new Date();
        String operator = SecurityUtils.getUsername();
        if (WorkflowVersionStatus.DRAFT.name().equals(form.getVersionStatus())) {
            form.setVersionStatus(WorkflowVersionStatus.PUBLISHED.name());
            form.setPublishedBy(operator);
            form.setPublishedAt(now);
            formVersionService.publishVersion(form);
        }
        process.setVersionStatus(WorkflowVersionStatus.PUBLISHED.name());
        process.setDeploymentId(deployment.deploymentId());
        process.setProcessDefinitionId(deployment.processDefinitionId());
        process.setPublishedBy(operator);
        process.setPublishedAt(now);
        processVersionService.publishVersion(process);
    }

    /**
     * 校验流程版本、表单版本和流程定义的归属关系。
     *
     * @param definition 流程定义
     * @param form 表单版本
     * @param process 流程版本
     * @throws ServiceException 关联不存在、归属不一致或表单状态无效时抛出
     */
    private static void requireMatchingPackage(WorkflowBusinessDefinition definition, WorkflowFormVersion form,
                                               WorkflowProcessVersion process) {
        if (definition == null || form == null
                || !definition.getId().equals(process.getDefinitionId())
                || !definition.getId().equals(form.getDefinitionId())
                || !form.getId().equals(process.getFormVersionId())) {
            throw new ServiceException("流程版本绑定的定义或表单版本无效");
        }
        if (!WorkflowVersionStatus.DRAFT.name().equals(form.getVersionStatus())
                && !WorkflowVersionStatus.PUBLISHED.name().equals(form.getVersionStatus())) {
            throw new ServiceException("流程版本绑定的表单版本不可发布");
        }
    }
}
