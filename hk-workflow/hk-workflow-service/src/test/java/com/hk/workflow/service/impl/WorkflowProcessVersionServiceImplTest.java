package com.hk.workflow.service.impl;

import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.convert.WorkflowProcessVersionConvert;
import com.hk.workflow.domain.WorkflowBusinessDefinition;
import com.hk.workflow.domain.WorkflowProcessVersion;
import com.hk.workflow.domain.dto.WorkflowProcessPublishDTO;
import com.hk.workflow.domain.dto.WorkflowProcessVersionDTO;
import com.hk.workflow.domain.enums.WorkflowVersionStatus;
import com.hk.workflow.domain.process.WorkflowProcessModelValidator;
import com.hk.workflow.flowable.FlowableBpmnGenerator;
import com.hk.workflow.flowable.FlowableEngineAdapter;
import com.hk.workflow.flowable.FlowableEngineAdapter.WorkflowDeployment;
import com.hk.workflow.mapper.WorkflowProcessVersionMapper;
import com.hk.workflow.service.IWorkflowBusinessDefinitionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 工作流流程版本服务测试。
 *
 * @author hk
 * @date 2026-10-08 11:01:10
 */
class WorkflowProcessVersionServiceImplTest {

    private IWorkflowBusinessDefinitionService definitionService;
    private WorkflowProcessVersionMapper mapper;
    private WorkflowProcessModelValidator processModelValidator;
    private FlowableEngineAdapter engineAdapter;
    private FlowableBpmnGenerator bpmnGenerator;
    private WorkflowProcessVersionServiceImpl service;

    /**
     * 创建流程版本服务测试上下文。
     */
    @BeforeEach
    void setUp() {
        definitionService = mock(IWorkflowBusinessDefinitionService.class);
        mapper = mock(WorkflowProcessVersionMapper.class);
        processModelValidator = mock(WorkflowProcessModelValidator.class);
        engineAdapter = mock(FlowableEngineAdapter.class);
        bpmnGenerator = mock(FlowableBpmnGenerator.class);
        service = new WorkflowProcessVersionServiceImpl(
                definitionService,
                processModelValidator,
                mock(WorkflowProcessVersionConvert.class),
                engineAdapter,
                bpmnGenerator);
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
    }

    /**
     * 验证已发布流程版本不能通过草稿接口继续编辑。
     */
    @Test
    void shouldRejectEditingPublishedProcessVersion() {
        WorkflowProcessVersionDTO dto = draftRequest();
        dto.setId(12L);
        WorkflowBusinessDefinition definition = new WorkflowBusinessDefinition();
        definition.setId(21L);
        WorkflowProcessVersion published = new WorkflowProcessVersion();
        published.setId(12L);
        published.setDefinitionId(21L);
        published.setVersionStatus(WorkflowVersionStatus.PUBLISHED.name());
        when(definitionService.getById(21L)).thenReturn(definition);
        when(mapper.selectById(12L)).thenReturn(published);

        ServiceException exception = assertThrows(ServiceException.class, () -> service.saveDraft(dto));

        assertEquals("已发布流程版本不可修改", exception.getMessage());
    }

    /**
     * 验证发布新版本时先替代旧发布版本，再保存当前版本发布状态。
     */
    @Test
    void shouldSupersedePreviousPublishedVersionWhenPublishing() {
        WorkflowProcessVersion process = new WorkflowProcessVersion();
        process.setId(201L);
        process.setDefinitionId(21L);
        process.setVersionStatus(WorkflowVersionStatus.PUBLISHED.name());
        when(mapper.supersedePublishedVersions(21L, 201L, WorkflowVersionStatus.SUPERSEDED.name()))
                .thenReturn(1);
        when(mapper.updateById(process)).thenReturn(1);

        service.publishVersion(process);

        verify(mapper).supersedePublishedVersions(21L, 201L, WorkflowVersionStatus.SUPERSEDED.name());
        verify(mapper).updateById(process);
    }

    /**
     * 验证版本服务可以完成流程模型校验、BPMN 部署和版本发布。
     */
    @Test
    void shouldPublishProcessDraft() {
        WorkflowBusinessDefinition definition = new WorkflowBusinessDefinition();
        definition.setId(21L);
        definition.setDefinitionCode("LEAVE");
        definition.setBusinessType("LEAVE");
        WorkflowProcessVersion process = new WorkflowProcessVersion();
        process.setId(201L);
        process.setDefinitionId(21L);
        process.setVersionNo(4);
        process.setVersionStatus(WorkflowVersionStatus.DRAFT.name());
        process.setVersion(1);
        process.setModelJson("{}");
        when(definitionService.getOne(any())).thenReturn(definition);
        when(definitionService.selectByIdForUpdate(21L)).thenReturn(definition);
        when(mapper.selectOne(any())).thenReturn(process);
        when(mapper.selectOne(any(), anyBoolean())).thenReturn(process);
        when(mapper.selectById(201L)).thenReturn(process);
        when(bpmnGenerator.generate("LEAVE", 4, "{}")).thenReturn("<bpmn/>");
        when(engineAdapter.deploy("LEAVE", 4, "<bpmn/>"))
                .thenReturn(new WorkflowDeployment("deployment-1", "process-1"));
        when(mapper.supersedePublishedVersions(21L, 201L, WorkflowVersionStatus.SUPERSEDED.name()))
                .thenReturn(1);
        when(mapper.updateById(process)).thenReturn(1);

        service.publish(new WorkflowProcessPublishDTO(null, 1, "LEAVE", 4));

        assertEquals(WorkflowVersionStatus.PUBLISHED.name(), process.getVersionStatus());
        assertEquals("process-1", process.getProcessDefinitionId());
        verify(definitionService).selectByIdForUpdate(21L);
        verify(engineAdapter).deploy("LEAVE", 4, "<bpmn/>");
        verify(mapper).supersedePublishedVersions(21L, 201L, WorkflowVersionStatus.SUPERSEDED.name());
    }

    /**
     * 创建流程草稿请求。
     *
     * @return 流程草稿请求
     */
    private static WorkflowProcessVersionDTO draftRequest() {
        WorkflowProcessVersionDTO dto = new WorkflowProcessVersionDTO();
        dto.setDefinitionId(21L);
        dto.setModelJson("{\"nodes\":[],\"edges\":[]}");
        dto.setVersion(0);
        return dto;
    }
}
