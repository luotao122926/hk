package com.hk.workflow.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.domain.WorkflowProcessVersion;
import com.hk.workflow.domain.dto.WorkflowProcessVersionDTO;
import com.hk.workflow.domain.vo.WorkflowProcessVersionVO;

import java.util.List;

/**
 * 工作流流程版本服务。
 *
 * @author hk
 * @date 2026-09-28 12:08:12
 */
public interface IWorkflowProcessVersionService extends IService<WorkflowProcessVersion> {

    /**
     * 保存并校验流程版本草稿。
     *
     * @param dto 流程版本草稿请求
     * @return 保存后的流程版本
     */
    WorkflowProcessVersionVO saveDraft(WorkflowProcessVersionDTO dto);

    /**
     * 查询指定业务类型的流程版本列表。
     *
     * @param businessType 业务类型编码
     * @return 流程版本列表
     */
    List<WorkflowProcessVersionVO> selectVersionList(String businessType);

    /**
     * 查询流程版本详情。
     *
     * @param id 流程版本标识
     * @return 流程版本详情
     */
    WorkflowProcessVersionVO selectDetail(Long id);

    /**
     * 更新流程版本的发布信息。
     *
     * @param version 待发布流程版本
     * @throws ServiceException 乐观锁冲突时抛出
     */
    void publishVersion(WorkflowProcessVersion version);
}
