package com.hk.workflow.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.core.enums.WorkflowAction;
import com.hk.workflow.core.enums.WorkflowEventType;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.WorkflowEventOutbox;
import com.hk.workflow.domain.dto.WorkflowEventOutboxDTO;
import com.hk.workflow.domain.enums.WorkflowOutboxStatus;
import com.hk.workflow.domain.vo.WorkflowEventOutboxVO;

import java.util.List;
import java.util.Map;

/**
 * 工作流事件发件箱业务服务。
 *
 * @author hk
 * @date 2026-10-13 14:43:28
 */
public interface IWorkflowEventOutboxService extends IService<WorkflowEventOutbox> {

    /**
     * 在流程结束事务内保存回调事件，事务提交后触发投递。
     *
     * @param application 申请根记录
     * @param eventType   事件类型
     * @param taskId      任务标识，可为空
     * @param operatorId  操作人标识
     * @param action      审批动作，可为空
     * @param payload     事件扩展载荷
     * @throws ServiceException 事件不是流程结束类型时抛出
     */
    void enqueueCompletion(WorkflowApplication application, WorkflowEventType eventType,
                           String taskId, String operatorId, WorkflowAction action,
                           Map<String, Object> payload);

    /**
     * 投递尚未完成的流程结束回调，并记录完成或失败状态。
     *
     * @param record 待投递事件
     */
    void dispatch(WorkflowEventOutbox record);

    /**
     * 校验事件状态和重试配置后，人工重新投递尚未完成的事件。
     *
     * @param id 发件箱记录标识
     * @throws ServiceException 事件不存在、已完成或重试功能未启用时抛出
     */
    void retry(Long id);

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
     * @param event      工作流事件
     * @param retryCount 当前重试次数
     * @param status     失败后的状态
     * @param lastError  失败原因
     */
    void markFailed(WorkflowEventOutbox event, int retryCount,
                    WorkflowOutboxStatus status, String lastError);
}
