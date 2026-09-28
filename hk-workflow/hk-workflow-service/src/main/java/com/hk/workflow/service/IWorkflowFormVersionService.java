package com.hk.workflow.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.domain.WorkflowFormVersion;
import com.hk.workflow.domain.dto.WorkflowFormVersionDTO;
import com.hk.workflow.domain.vo.WorkflowFormVersionVO;

import java.util.List;

/**
 * 工作流表单版本服务。
 *
 * @author hk
 * @date 2026-09-28 12:08:12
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
     * 查询指定业务类型的表单版本列表。
     *
     * @param businessType 业务类型编码
     * @return 表单版本列表
     */
    List<WorkflowFormVersionVO> selectVersionList(String businessType);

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
