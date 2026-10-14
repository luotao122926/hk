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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.inOrder;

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
    private WorkflowProcessVersionConvert convert;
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
        convert = mock(WorkflowProcessVersionConvert.class);
        service = new WorkflowProcessVersionServiceImpl(
                definitionService,
                processModelValidator,
                convert,
                engineAdapter,
                bpmnGenerator);
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
    }

    /**
     * 验证已发布流程的修改写入新草稿，历史模型和部署保持完整。
     */
    @Test
    void shouldSavePublishedChangesAsNewDraft() {
        WorkflowProcessVersionDTO dto = draftRequest();
        dto.setId(12L);
        WorkflowBusinessDefinition definition = new WorkflowBusinessDefinition();
        definition.setId(21L);
        WorkflowProcessVersion published = new WorkflowProcessVersion();
        published.setId(12L);
        published.setDefinitionId(21L);
        published.setVersionStatus(WorkflowVersionStatus.PUBLISHED.name());
        published.setVersion(0);
        published.setVersionNo(3);
        published.setModelJson("original-model");
        published.setProcessDefinitionId("original-deployment");
        when(definitionService.getById(21L)).thenReturn(definition);
        when(definitionService.selectByIdForUpdate(21L)).thenReturn(definition);
        when(mapper.selectOne(any(), anyBoolean())).thenReturn(published);
        when(mapper.selectOne(any())).thenReturn(published);
        WorkflowProcessVersion draft = new WorkflowProcessVersion();
        draft.setId(12L);
        draft.setModelJson(dto.getModelJson());
        when(convert.toEntity(dto)).thenReturn(draft);
        doAnswer(call -> {
            assertEquals(null, draft.getId());
            draft.setId(13L);
            return 1;
        }).when(mapper).insert(draft);

        service.saveDraft(dto);

        assertEquals(4, draft.getVersionNo());
        assertEquals(WorkflowVersionStatus.DRAFT.name(), draft.getVersionStatus());
        assertEquals(WorkflowVersionStatus.PUBLISHED.name(), published.getVersionStatus());
        assertEquals("original-model", published.getModelJson());
        assertEquals("original-deployment", published.getProcessDefinitionId());
        verify(mapper, never()).updateById(any(WorkflowProcessVersion.class));
        verify(convert).toVo(draft);
    }

    /**
     * 验证已替代流程不能被编辑覆盖。
     */
    @Test
    void shouldRejectEditingSupersededProcessVersion() {
        WorkflowProcessVersionDTO dto = draftRequest();
        dto.setId(201L);
        WorkflowBusinessDefinition definition = new WorkflowBusinessDefinition();
        definition.setId(21L);
        WorkflowProcessVersion process = new WorkflowProcessVersion();
        process.setId(201L);
        process.setDefinitionId(21L);
        process.setVersionStatus(WorkflowVersionStatus.SUPERSEDED.name());
        when(definitionService.getById(21L)).thenReturn(definition);
        when(definitionService.selectByIdForUpdate(21L)).thenReturn(definition);
        when(mapper.selectOne(any(), anyBoolean())).thenReturn(process);
        when(mapper.selectOne(any())).thenReturn(process);

        ServiceException exception = assertThrows(ServiceException.class, () -> service.saveDraft(dto));

        assertEquals("已替代流程版本不可修改，请打开当前发布版本", exception.getMessage());
        verify(mapper, never()).updateById(any(WorkflowProcessVersion.class));
    }

    /**
     * 验证过期画布不能生成新草稿，避免覆盖并发修改的结果。
     */
    @Test
    void shouldRejectStalePublishedChanges() {
        WorkflowProcessVersionDTO dto = draftRequest();
        dto.setId(201L);
        WorkflowBusinessDefinition definition = new WorkflowBusinessDefinition();
        definition.setId(21L);
        WorkflowProcessVersion process = new WorkflowProcessVersion();
        process.setId(201L);
        process.setDefinitionId(21L);
        process.setVersionStatus(WorkflowVersionStatus.PUBLISHED.name());
        process.setVersion(1);
        when(definitionService.getById(21L)).thenReturn(definition);
        when(definitionService.selectByIdForUpdate(21L)).thenReturn(definition);
        when(mapper.selectOne(any(), anyBoolean())).thenReturn(process);
        when(mapper.selectOne(any())).thenReturn(process);

        ServiceException exception = assertThrows(ServiceException.class, () -> service.saveDraft(dto));

        assertEquals("流程版本已变化，请刷新后重试", exception.getMessage());
        verify(convert, never()).toEntity(dto);
        verify(mapper, never()).insert(any(WorkflowProcessVersion.class));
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
        when(mapper.supersedePublishedVersions("LEAVE", 201L, WorkflowVersionStatus.SUPERSEDED.name()))
                .thenReturn(1);
        when(mapper.updateById(process)).thenReturn(1);

        service.publish(new WorkflowProcessPublishDTO(null, 1, "LEAVE", 4));

        assertEquals(WorkflowVersionStatus.PUBLISHED.name(), process.getVersionStatus());
        assertEquals("process-1", process.getProcessDefinitionId());
        verify(definitionService).selectByIdForUpdate(21L);
        verify(engineAdapter).deploy("LEAVE", 4, "<bpmn/>");
        verify(mapper).supersedePublishedVersions("LEAVE", 201L, WorkflowVersionStatus.SUPERSEDED.name());
        verify(mapper).updateById(process);
        var publishingOrder = inOrder(definitionService, engineAdapter, mapper);
        publishingOrder.verify(definitionService).selectByIdForUpdate(21L);
        publishingOrder.verify(engineAdapter).deploy("LEAVE", 4, "<bpmn/>");
        publishingOrder.verify(mapper).supersedePublishedVersions("LEAVE", 201L, WorkflowVersionStatus.SUPERSEDED.name());
        publishingOrder.verify(mapper).updateById(process);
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
