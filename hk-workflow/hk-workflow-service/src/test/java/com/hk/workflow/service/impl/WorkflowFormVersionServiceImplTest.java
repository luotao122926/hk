package com.hk.workflow.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.convert.WorkflowFormVersionConvert;
import com.hk.workflow.domain.WorkflowBusinessDefinition;
import com.hk.workflow.domain.WorkflowFormVersion;
import com.hk.workflow.domain.dto.WorkflowFormPublishDTO;
import com.hk.workflow.domain.form.WorkflowFormSchemaValidator;
import com.hk.workflow.domain.vo.WorkflowFormVersionVO;
import com.hk.workflow.mapper.WorkflowFormVersionMapper;
import com.hk.workflow.service.IWorkflowBusinessDefinitionService;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 表单独立发布状态与乐观锁约束测试。
 *
 * @author hk
 * @date 2026-10-08 14:20:00
 */
class WorkflowFormVersionServiceImplTest {

    private WorkflowFormVersionMapper mapper;
    private WorkflowFormSchemaValidator validator;
    private WorkflowFormVersionServiceImpl service;

    /**
     * 初始化查询条件需要的实体元数据。
     */
    @BeforeAll
    static void initializeMetadata() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "form-publish-test");
        TableInfoHelper.initTableInfo(assistant, WorkflowBusinessDefinition.class);
        TableInfoHelper.initTableInfo(assistant, WorkflowFormVersion.class);
    }

    /**
     * 创建隔离数据库的表单发布上下文。
     */
    @BeforeEach
    void setUp() {
        mapper = mock(WorkflowFormVersionMapper.class);
        validator = mock(WorkflowFormSchemaValidator.class);
        IWorkflowBusinessDefinitionService definitions = mock(IWorkflowBusinessDefinitionService.class);
        WorkflowBusinessDefinition definition = new WorkflowBusinessDefinition();
        definition.setId(21L);
        when(definitions.getOne(any())).thenReturn(definition);
        WorkflowFormVersionConvert convert = mock(WorkflowFormVersionConvert.class);
        when(convert.toVo(any(WorkflowFormVersion.class))).thenAnswer(invocation -> {
            WorkflowFormVersion entity = invocation.getArgument(0);
            WorkflowFormVersionVO vo = new WorkflowFormVersionVO();
            vo.setVersionStatus(entity.getVersionStatus());
            return vo;
        });
        service = new WorkflowFormVersionServiceImpl(definitions, validator, convert);
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
    }

    /**
     * 验证发布会冻结表单并记录发布时间。
     */
    @Test
    void shouldPublishDraftIndependently() {
        WorkflowFormVersion draft = draft();
        when(mapper.selectOne(any(), anyBoolean())).thenReturn(draft);
        when(mapper.updateById(any(WorkflowFormVersion.class))).thenReturn(1);

        assertEquals("PUBLISHED", service.publishDraft(request()).getVersionStatus());
        assertNotNull(draft.getPublishedAt());
        verify(validator).validateSchema(draft.getFormSchemaJson());
        verify(mapper).updateById(draft);
    }

    /**
     * 验证用户加载的版本过期时不会写入数据库。
     */
    @Test
    void shouldRejectStaleVersion() {
        WorkflowFormVersion draft = draft();
        draft.setVersion(4);
        when(mapper.selectOne(any(), anyBoolean())).thenReturn(draft);

        ServiceException failure = assertThrows(ServiceException.class, () -> service.publishDraft(request()));
        assertEquals("表单草稿版本已变化，请刷新后重试", failure.getMessage());
        verify(mapper, never()).updateById(any(WorkflowFormVersion.class));
    }

    /**
     * 验证已发布的版本不能重复发布或原地修改。
     */
    @Test
    void shouldRejectPublishedVersion() {
        WorkflowFormVersion draft = draft();
        draft.setVersionStatus("PUBLISHED");
        when(mapper.selectOne(any(), anyBoolean())).thenReturn(draft);

        assertThrows(ServiceException.class, () -> service.publishDraft(request()));
        verify(mapper, never()).updateById(any(WorkflowFormVersion.class));
    }

    /**
     * 验证检查后发生的并发更新也会阻止发布。
     */
    @Test
    void shouldRejectConcurrentUpdate() {
        when(mapper.selectOne(any(), anyBoolean())).thenReturn(draft());
        when(mapper.updateById(any(WorkflowFormVersion.class))).thenReturn(0);
        assertThrows(ServiceException.class, () -> service.publishDraft(request()));
    }

    /**
     * 验证流程设计专用查询在数据库条件中限制为已发布表单版本。
     */
    @Test
    void shouldQueryOnlyPublishedVersionsForProcessDesign() {
        WorkflowFormVersion published = draft();
        published.setVersionStatus("PUBLISHED");
        when(mapper.selectList(any())).thenReturn(List.of(published));

        List<WorkflowFormVersionVO> result = service.selectPublishedVersionListByDefinitionCode("LEAVE");

        assertEquals(1, result.size());
        assertEquals("PUBLISHED", result.get(0).getVersionStatus());
        ArgumentCaptor<LambdaQueryWrapper<WorkflowFormVersion>> query = ArgumentCaptor.forClass(LambdaQueryWrapper.class);
        verify(mapper).selectList(query.capture());
        assertTrue(query.getValue().getSqlSegment().contains("version_status"));
        assertTrue(query.getValue().getParamNameValuePairs().containsValue("PUBLISHED"));
    }

    /**
     * 创建可发布草稿。
     *
     * @return 表单草稿
     */
    private static WorkflowFormVersion draft() {
        WorkflowFormVersion draft = new WorkflowFormVersion();
        draft.setId(101L);
        draft.setDefinitionId(21L);
        draft.setVersionNo(2);
        draft.setVersion(3);
        draft.setVersionStatus("DRAFT");
        draft.setFormSchemaJson("{\"fields\":[]}");
        return draft;
    }

    /**
     * 创建基于稳定编码和版本号的发布请求。
     *
     * @return 表单发布请求
     */
    private static WorkflowFormPublishDTO request() {
        WorkflowFormPublishDTO request = new WorkflowFormPublishDTO();
        request.setDefinitionCode("LEAVE");
        request.setVersionNo(2);
        request.setVersion(3);
        return request;
    }
}
