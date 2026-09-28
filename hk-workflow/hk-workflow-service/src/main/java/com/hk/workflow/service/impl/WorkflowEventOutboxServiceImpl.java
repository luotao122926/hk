package com.hk.workflow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.hk.common.core.mybatis.service.BatchServiceImpl;
import com.hk.workflow.convert.WorkflowEventOutboxConvert;
import com.hk.workflow.domain.WorkflowEventOutbox;
import com.hk.workflow.domain.dto.WorkflowEventOutboxDTO;
import com.hk.workflow.domain.enums.WorkflowOutboxStatus;
import com.hk.workflow.domain.vo.WorkflowEventOutboxVO;
import com.hk.workflow.mapper.WorkflowEventOutboxMapper;
import com.hk.workflow.service.IWorkflowEventOutboxService;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 工作流事件发件箱持久化服务实现。
 *
 * @author hk
 * @date 2026-09-28 12:08:12
 */
@Service
public class WorkflowEventOutboxServiceImpl extends BatchServiceImpl<WorkflowEventOutboxMapper, WorkflowEventOutbox>
        implements IWorkflowEventOutboxService {

    private final WorkflowEventOutboxConvert outboxConvert;

    /**
     * 创建工作流事件发件箱持久化服务。
     *
     * @param outboxConvert 发件箱模型转换器
     */
    public WorkflowEventOutboxServiceImpl(WorkflowEventOutboxConvert outboxConvert) {
        this.outboxConvert = outboxConvert;
    }

    /**
     * 按条件查询工作流事件发件箱。
     *
     * @param query 查询条件
     * @return 发件箱响应列表
     */
    @Override
    public List<WorkflowEventOutboxVO> selectList(WorkflowEventOutboxDTO query) {
        LambdaQueryWrapper<WorkflowEventOutbox> wrapper = new LambdaQueryWrapper<WorkflowEventOutbox>()
                .eq(query.getId() != null, WorkflowEventOutbox::getId, query.getId())
                .eq(query.getEventId() != null && !query.getEventId().isBlank(),
                        WorkflowEventOutbox::getEventId, query.getEventId())
                .eq(query.getStatus() != null && !query.getStatus().isBlank(),
                        WorkflowEventOutbox::getStatus, query.getStatus())
                .eq(query.getApplicationId() != null,
                        WorkflowEventOutbox::getApplicationId, query.getApplicationId())
                .eq(query.getEventType() != null && !query.getEventType().isBlank(),
                        WorkflowEventOutbox::getEventType, query.getEventType())
                .eq(query.getTargetService() != null && !query.getTargetService().isBlank(),
                        WorkflowEventOutbox::getTargetService, query.getTargetService())
                .orderByDesc(WorkflowEventOutbox::getCreateTime);
        return outboxConvert.toVoList(list(wrapper));
    }

    /**
     * 保存待投递的工作流结束事件。
     *
     * @param event 工作流事件
     */
    @Override
    public void saveEvent(WorkflowEventOutbox event) {
        save(event);
    }

    /**
     * 原子抢占允许投递的工作流事件。
     *
     * @param event 工作流事件
     * @return 是否抢占成功
     */
    @Override
    public boolean claimForDispatch(WorkflowEventOutbox event) {
        boolean claimed = update(new LambdaUpdateWrapper<WorkflowEventOutbox>()
                .eq(WorkflowEventOutbox::getId, event.getId())
                .in(WorkflowEventOutbox::getStatus,
                        WorkflowOutboxStatus.PENDING.name(), WorkflowOutboxStatus.PROCESSING.name(),
                        WorkflowOutboxStatus.RETRY.name(), WorkflowOutboxStatus.DEAD.name())
                .set(WorkflowEventOutbox::getStatus, WorkflowOutboxStatus.PROCESSING.name())
                .set(WorkflowEventOutbox::getUpdateTime, new Date()));
        if (claimed) {
            event.setStatus(WorkflowOutboxStatus.PROCESSING.name());
        }
        return claimed;
    }

    /**
     * 标记工作流事件投递完成。
     *
     * @param event 工作流事件
     */
    @Override
    public void markCompleted(WorkflowEventOutbox event) {
        Date now = new Date();
        event.setStatus(WorkflowOutboxStatus.COMPLETED.name());
        event.setDeliveredAt(now);
        event.setUpdateTime(now);
        updateById(event);
    }

    /**
     * 记录工作流事件投递失败状态。
     *
     * @param event 工作流事件
     * @param retryCount 当前重试次数
     * @param status 失败后的状态
     * @param lastError 失败原因
     */
    @Override
    public void markFailed(WorkflowEventOutbox event, int retryCount,
                           WorkflowOutboxStatus status, String lastError) {
        event.setRetryCount(retryCount);
        event.setStatus(status.name());
        event.setLastError(lastError);
        event.setUpdateTime(new Date());
        updateById(event);
    }
}
