package com.hk.workflow.service.design;

import com.hk.workflow.domain.WorkflowBusinessDefinition;
import com.hk.workflow.domain.WorkflowFormVersion;
import com.hk.workflow.domain.WorkflowProcessVersion;
import com.hk.workflow.domain.dto.WorkflowProcessPublishDTO;
import com.hk.workflow.domain.form.WorkflowFormSchemaValidator;
import com.hk.workflow.domain.port.WorkflowDefinitionPort;
import com.hk.workflow.domain.process.WorkflowProcessModelValidator;
import com.hk.workflow.flowable.FlowableBpmnGenerator;
import com.hk.workflow.service.IWorkflowBusinessDefinitionService;
import com.hk.workflow.service.IWorkflowFormVersionService;
import com.hk.workflow.service.IWorkflowProcessVersionService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 流程发布与表单独立发布兼容性测试。
 *
 * @author hk
 * @date 2026-10-08 14:20:00
 */
class WorkflowProcessVersionPublishServiceTest {

    /**
     * 验证按稳定编码发布流程时复用已发布表单，不再次修改表单。
     */
    @Test
    void shouldReuseIndependentlyPublishedForm() {
        IWorkflowBusinessDefinitionService definitions = mock(IWorkflowBusinessDefinitionService.class);
        IWorkflowFormVersionService forms = mock(IWorkflowFormVersionService.class);
        IWorkflowProcessVersionService processes = mock(IWorkflowProcessVersionService.class);
        WorkflowDefinitionPort deployment = mock(WorkflowDefinitionPort.class);
        FlowableBpmnGenerator generator = mock(FlowableBpmnGenerator.class);
        WorkflowBusinessDefinition definition = new WorkflowBusinessDefinition();
        definition.setId(21L);
        definition.setDefinitionCode("LEAVE");
        definition.setBusinessType("LEAVE");
        WorkflowFormVersion form = new WorkflowFormVersion();
        form.setId(101L);
        form.setDefinitionId(21L);
        form.setVersionStatus("PUBLISHED");
        form.setVersion(3);
        form.setFormSchemaJson("{}");
        WorkflowProcessVersion process = new WorkflowProcessVersion();
        process.setId(201L);
        process.setDefinitionId(21L);
        process.setFormVersionId(101L);
        process.setVersionNo(4);
        process.setVersionStatus("DRAFT");
        process.setVersion(1);
        process.setModelJson("{}");
        when(definitions.getOne(any())).thenReturn(definition);
        when(definitions.getById(21L)).thenReturn(definition);
        when(forms.getById(101L)).thenReturn(form);
        when(processes.getOne(any())).thenReturn(process);
        when(generator.generate("LEAVE", 4, "{}")).thenReturn("<bpmn/>");
        when(deployment.deploy("LEAVE", 4, "<bpmn/>"))
                .thenReturn(new WorkflowDefinitionPort.WorkflowDeployment("deployment-1", "process-1"));
        WorkflowProcessVersionPublishService service = new WorkflowProcessVersionPublishService(
                definitions, forms, processes, mock(WorkflowFormSchemaValidator.class),
                mock(WorkflowProcessModelValidator.class), deployment, generator);

        service.publish(new WorkflowProcessPublishDTO(null, 1, 3, "LEAVE", 4));

        assertEquals("PUBLISHED", process.getVersionStatus());
        assertEquals("process-1", process.getProcessDefinitionId());
        verify(processes).publishVersion(process);
        verify(forms, never()).publishVersion(any());
    }
}
