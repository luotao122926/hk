package com.hk.workflow.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.domain.WorkflowFormVersion;
import com.hk.workflow.domain.dto.WorkflowFormVersionDTO;
import com.hk.workflow.domain.dto.WorkflowFormPublishDTO;
import com.hk.workflow.domain.dto.WorkflowFormVersionQueryDTO;
import com.hk.workflow.domain.vo.WorkflowFormVersionVO;

import java.util.List;

/**
 * 工作流表单版本服务。
 *
 * @author hk
 * @date 2026-10-08 11:01:10
 */
public interface IWorkflowFormVersionService extends IService<WorkflowFormVersion> {

    /**
     * 保存并校验表单版本草稿。
     *
     * @param dto 表单版本草稿请求
     * @return 保存后的表单版本
     */
    WorkflowFormVersionVO saveDraft(WorkflowFormVersionDTO dto);

    /**
     * 校验并独立发布表单草稿，发布后不可原地修改。
     *
     * @param dto 表单发布请求
     * @return 已发布表单版本
     * @throws ServiceException 草稿不存在、结构无效或版本冲突时抛出
     */
    WorkflowFormVersionVO publishDraft(WorkflowFormPublishDTO dto);

    /**
     * 分页查询表单设计版本及其流程定义核心字段。
     *
     * @param query 表单版本查询条件
     * @return 表单版本列表
     */
    List<WorkflowFormVersionVO> selectList(WorkflowFormVersionQueryDTO query);

    /**
     * 查询指定流程定义的表单版本列表。
     *
     * @param definitionId 流程定义标识
     * @return 表单版本列表
     */
    List<WorkflowFormVersionVO> selectVersionList(Long definitionId);

    /**
     * 按流程定义稳定编码查询表单版本列表。
     *
     * @param definitionCode 流程定义稳定编码
     * @return 表单版本列表
     */
    List<WorkflowFormVersionVO> selectVersionListByDefinitionCode(String definitionCode);

    /**
     * 按流程定义稳定编码查询已发布的表单版本列表。
     *
     * @param definitionCode 流程定义稳定编码
     * @return 已发布表单版本列表
     */
    List<WorkflowFormVersionVO> selectPublishedVersionListByDefinitionCode(String definitionCode);

    /**
     * 查询表单版本详情。
     *
     * @param id 表单版本标识
     * @return 表单版本详情
     */
    WorkflowFormVersionVO selectDetail(Long id);

    /**
     * 更新表单版本的发布信息。
     *
     * @param version 待发布表单版本
     * @throws ServiceException 乐观锁冲突时抛出
     */
    void publishVersion(WorkflowFormVersion version);
}
