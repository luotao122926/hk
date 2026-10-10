package com.hk.workflow.service.event;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.core.enums.WorkflowAction;
import com.hk.workflow.core.enums.WorkflowEventType;
import com.hk.workflow.core.event.WorkflowEvent;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.WorkflowEventOutbox;
import com.hk.workflow.domain.enums.WorkflowOutboxStatus;
import com.hk.workflow.service.IWorkflowEventOutboxService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Instant;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

/**
 * 工作流结束回调记录服务。
 *
 * @author hk
 * @date 2026-09-28 12:08:12
 */
@Service
public class WorkflowEventOutboxService {

    private final IWorkflowEventOutboxService outboxService;
    private final WorkflowOutboxDispatchService dispatchService;

    /**
     * 创建工作流事件发件箱服务。
     *
     * @param outboxService   发件箱持久化服务
     * @param dispatchService 回调投递服务
     */
    public WorkflowEventOutboxService(IWorkflowEventOutboxService outboxService,
                                      WorkflowOutboxDispatchService dispatchService) {
        this.outboxService = outboxService;
        this.dispatchService = dispatchService;
    }

    /**
     * 在流程结束事务内追加并触发一条回调事件。
     *
     * @param application 申请根记录
     * @param eventType   事件类型
     * @param taskId      任务标识，可为空
     * @param operatorId  操作人标识
     * @param action      审批动作，可为空
     * @param payload     事件扩展载荷
     */
    public void enqueueCompletion(WorkflowApplication application, WorkflowEventType eventType,
                                  String taskId, String operatorId, WorkflowAction action,
                                  Map<String, Object> payload) {
        if (eventType != WorkflowEventType.PROCESS_APPROVED
                && eventType != WorkflowEventType.PROCESS_REJECTED) {
            throw new ServiceException("只允许创建流程结束回调事件");
        }
        if (application == null || application.getExtensionService() == null
                || application.getExtensionService().isBlank()) {
            return;
        }
        long sequence = 1L;
        String eventId = UUID.randomUUID().toString();
        WorkflowEvent event = new WorkflowEvent(
                eventId, eventType, 1, Instant.now(), sequence,
                String.valueOf(application.getId()), String.valueOf(application.getRootApplicationId()),
                application.getBusinessType(), application.getBusinessId(),
                String.valueOf(application.getFormVersionId()), application.getProcessInstanceId(),
                taskId, operatorId, action, payload == null ? Map.of() : Map.copyOf(payload));

        WorkflowEventOutbox outbox = new WorkflowEventOutbox();
        outbox.setId(IdWorker.getId());
        outbox.setApplicationId(application.getId());
        outbox.setEventId(eventId);
        outbox.setEventType(eventType.name());
        outbox.setSeq(sequence);
        outbox.setEventVersion(1);
        outbox.setTargetService(application.getExtensionService());
        outbox.setPayloadJson(JSON.toJSONString(event));
        outbox.setStatus(WorkflowOutboxStatus.PENDING.name());
        outbox.setRetryCount(0);
        outbox.setCreateTime(new Date());
        outboxService.saveEvent(outbox);
        Runnable dispatch = () -> dispatchService.dispatch(outbox);
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            dispatch.run();
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                dispatch.run();
            }
        });
    }

}
