package com.hk.workflow.service.impl;

import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.convert.WorkflowProcessVersionConvert;
import com.hk.workflow.domain.WorkflowBusinessDefinition;
import com.hk.workflow.domain.WorkflowFormVersion;
import com.hk.workflow.domain.WorkflowProcessVersion;
import com.hk.workflow.domain.dto.WorkflowProcessVersionDTO;
import com.hk.workflow.domain.enums.WorkflowVersionStatus;
import com.hk.workflow.domain.process.WorkflowProcessModelValidator;
import com.hk.workflow.mapper.WorkflowProcessVersionMapper;
import com.hk.workflow.service.IWorkflowBusinessDefinitionService;
import com.hk.workflow.service.IWorkflowFormVersionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
    private IWorkflowFormVersionService formVersionService;
    private WorkflowProcessVersionMapper mapper;
    private WorkflowProcessVersionServiceImpl service;

    /**
     * 创建流程版本服务测试上下文。
     */
    @BeforeEach
    void setUp() {
        definitionService = mock(IWorkflowBusinessDefinitionService.class);
        formVersionService = mock(IWorkflowFormVersionService.class);
        mapper = mock(WorkflowProcessVersionMapper.class);
        service = new WorkflowProcessVersionServiceImpl(
                definitionService,
                formVersionService,
                mock(WorkflowProcessModelValidator.class),
                mock(WorkflowProcessVersionConvert.class));
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
    }

    /**
     * 验证流程草稿不能绑定其他流程定义的表单版本。
     */
    @Test
    void shouldRejectFormVersionFromAnotherDefinition() {
        WorkflowProcessVersionDTO dto = draftRequest();
        WorkflowBusinessDefinition definition = new WorkflowBusinessDefinition();
        definition.setId(21L);
        WorkflowFormVersion formVersion = new WorkflowFormVersion();
        formVersion.setId(11L);
        formVersion.setDefinitionId(22L);
        when(definitionService.getById(21L)).thenReturn(definition);
        when(formVersionService.getById(11L)).thenReturn(formVersion);

        ServiceException exception = assertThrows(ServiceException.class, () -> service.saveDraft(dto));

        assertEquals("表单版本不存在或不属于当前流程定义", exception.getMessage());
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
        WorkflowFormVersion formVersion = new WorkflowFormVersion();
        formVersion.setId(11L);
        formVersion.setDefinitionId(21L);
        WorkflowProcessVersion published = new WorkflowProcessVersion();
        published.setId(12L);
        published.setDefinitionId(21L);
        published.setVersionStatus(WorkflowVersionStatus.PUBLISHED.name());
        when(definitionService.getById(21L)).thenReturn(definition);
        when(formVersionService.getById(11L)).thenReturn(formVersion);
        when(mapper.selectById(12L)).thenReturn(published);

        ServiceException exception = assertThrows(ServiceException.class, () -> service.saveDraft(dto));

        assertEquals("已发布流程版本不可修改", exception.getMessage());
    }

    /**
     * 创建流程草稿请求。
     *
     * @return 流程草稿请求
     */
    private static WorkflowProcessVersionDTO draftRequest() {
        WorkflowProcessVersionDTO dto = new WorkflowProcessVersionDTO();
        dto.setDefinitionId(21L);
        dto.setFormVersionId(11L);
        dto.setModelJson("{\"nodes\":[],\"edges\":[]}");
        dto.setVersion(0);
        return dto;
    }
}
