package com.hk.workflow.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.workflow.domain.WorkflowEventOutbox;
import com.hk.workflow.domain.dto.WorkflowEventOutboxDTO;
import com.hk.workflow.domain.enums.WorkflowOutboxStatus;
import com.hk.workflow.domain.vo.WorkflowEventOutboxVO;

import java.util.List;

/**
 * 工作流事件发件箱持久化服务。
 *
 * @author hk
 * @date 2026-09-28 12:08:12
 */
public interface IWorkflowEventOutboxService extends IService<WorkflowEventOutbox> {

    /**
     * 按条件查询工作流事件发件箱。
     *
     * @param query 查询条件
     * @return 发件箱响应列表
     */
    List<WorkflowEventOutboxVO> selectList(WorkflowEventOutboxDTO query);

    /**
     * 保存待投递的工作流结束事件。
     *
     * @param event 工作流事件
     */
    void saveEvent(WorkflowEventOutbox event);

    /**
     * 原子抢占允许投递的工作流事件。
     *
     * @param event 工作流事件
     * @return 是否抢占成功
     */
    boolean claimForDispatch(WorkflowEventOutbox event);

    /**
     * 标记工作流事件投递完成。
     *
     * @param event 工作流事件
     */
    void markCompleted(WorkflowEventOutbox event);

    /**
     * 记录工作流事件投递失败状态。
     *
     * @param event 工作流事件
     * @param retryCount 当前重试次数
     * @param status 失败后的状态
     * @param lastError 失败原因
     */
    void markFailed(WorkflowEventOutbox event, int retryCount,
                    WorkflowOutboxStatus status, String lastError);
}
