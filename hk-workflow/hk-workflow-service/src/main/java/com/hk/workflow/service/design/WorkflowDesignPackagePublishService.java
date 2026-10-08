package com.hk.workflow.service.design;

import com.hk.common.core.exception.ServiceException;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.workflow.domain.WorkflowFormVersion;
import com.hk.workflow.domain.WorkflowProcessVersion;
import com.hk.workflow.domain.enums.WorkflowVersionStatus;
import com.hk.workflow.domain.vo.WorkflowBusinessDefinitionVO;
import com.hk.workflow.domain.form.WorkflowFormSchemaValidator;
import com.hk.workflow.domain.port.WorkflowDefinitionPort;
import com.hk.workflow.domain.process.WorkflowProcessModelValidator;
import com.hk.workflow.domain.dto.DesignPackagePublishDTO;
import com.hk.workflow.service.IWorkflowBusinessDefinitionService;
import com.hk.workflow.service.IWorkflowFormVersionService;
import com.hk.workflow.service.IWorkflowProcessVersionService;
import com.hk.workflow.flowable.FlowableBpmnGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Locale;
import java.util.Objects;

/**
 * 表单与流程版本联合发布服务。
 *
 * @author hk
 * @date 2026-09-28 12:08:12
 */
@Service
public class WorkflowDesignPackagePublishService {

    private final IWorkflowBusinessDefinitionService businessDefinitionService;
    private final IWorkflowFormVersionService formVersionService;
    private final IWorkflowProcessVersionService processVersionService;
    private final WorkflowFormSchemaValidator schemaValidator;
    private final WorkflowProcessModelValidator processModelValidator;
    private final WorkflowDefinitionPort definitionPort;
    private final FlowableBpmnGenerator bpmnGenerator;

    /**
     * 创建联合发布服务。
     *
     * @param businessDefinitionService 业务定义服务
     * @param formVersionService 表单版本持久化服务
     * @param processVersionService 流程版本持久化服务
     * @param schemaValidator 表单结构校验器
     * @param processModelValidator 流程设计模型校验器
     * @param definitionPort 流程定义部署端口
     * @param bpmnGenerator  服务端 BPMN 生成器
     */
    public WorkflowDesignPackagePublishService(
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
     * 原子发布成对表单和流程版本并切换当前指针。
     *
     * @param dto 联合发布请求
     */
    @Transactional(rollbackFor = Exception.class)
    public void publish(DesignPackagePublishDTO dto) {
        String businessType = dto.businessType().trim().toUpperCase(Locale.ROOT);
        WorkflowBusinessDefinitionVO binding = businessDefinitionService.selectByBusinessType(businessType);
        if (binding == null || !dto.businessVersion().equals(binding.getVersion())) {
            throw new ServiceException("业务类型版本已变化，请刷新后重试");
        }
        WorkflowFormVersion form = formVersionService.getById(dto.formVersionId());
        WorkflowProcessVersion process = processVersionService.getById(dto.processVersionId());
        requireMatchingDraft(businessType, form, process);
        if (!Objects.equals(dto.formVersion(), form.getVersion())
                || !Objects.equals(dto.processVersion(), process.getVersion())
                || !Objects.equals(dto.currentFormVersionId(), binding.getCurrentFormVersionId())
                || !Objects.equals(dto.currentProcessVersionId(), binding.getCurrentProcessVersionId())) {
            throw new ServiceException("设计包版本或当前发布指针已变化，请刷新后重试");
        }
        schemaValidator.validateSchema(form.getFormSchemaJson());
        processModelValidator.validateForPublish(process.getModelJson(), form.getFormSchemaJson(), businessType);
        String bpmnXml = bpmnGenerator.generate(binding.getProcessCode(), process.getVersionNo(),
                process.getModelJson());
        process.setBpmnXml(bpmnXml);
        WorkflowDefinitionPort.WorkflowDeployment deployment = definitionPort.deploy(
                binding.getProcessCode(), process.getVersionNo(), bpmnXml);
        Date now = new Date();
        String operator = SecurityUtils.getUsername();
        form.setVersionStatus(WorkflowVersionStatus.PUBLISHED.name());
        form.setPublishedBy(operator);
        form.setPublishedAt(now);
        process.setVersionStatus(WorkflowVersionStatus.PUBLISHED.name());
        process.setDeploymentId(deployment.deploymentId());
        process.setProcessDefinitionId(deployment.processDefinitionId());
        process.setPublishedBy(operator);
        process.setPublishedAt(now);
        formVersionService.publishVersion(form);
        processVersionService.publishVersion(process);
        businessDefinitionService.updateCurrentVersions(
                binding.getId(), form.getId(), process.getId(), dto.businessVersion());
    }

    private static void requireMatchingDraft(String businessType, WorkflowFormVersion form,
                                             WorkflowProcessVersion process) {
        if (form == null || process == null || !businessType.equals(form.getBusinessType())
                || !businessType.equals(process.getBusinessType())) {
            throw new ServiceException("表单和流程版本必须属于同一业务类型");
        }
        if (!WorkflowVersionStatus.DRAFT.name().equals(form.getVersionStatus())
                || !WorkflowVersionStatus.DRAFT.name().equals(process.getVersionStatus())) {
            throw new ServiceException("只能发布草稿版本");
        }
    }
}
