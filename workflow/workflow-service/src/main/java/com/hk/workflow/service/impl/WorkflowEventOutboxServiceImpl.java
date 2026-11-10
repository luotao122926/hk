package com.hk.workflow.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.trace.TraceContext;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.workflow.config.WorkflowOutboxProperties;
import com.hk.workflow.constant.WorkflowPersistenceConstants;
import com.hk.workflow.convert.WorkflowEventOutboxConvert;
import com.hk.workflow.core.enums.WorkflowAction;
import com.hk.workflow.core.enums.WorkflowCallbackResultType;
import com.hk.workflow.core.enums.WorkflowEventType;
import com.hk.workflow.core.event.WorkflowEvent;
import com.hk.workflow.core.model.WorkflowCallbackResult;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.WorkflowEventOutbox;
import com.hk.workflow.domain.dto.WorkflowEventOutboxDTO;
import com.hk.workflow.domain.enums.WorkflowOutboxStatus;
import com.hk.workflow.domain.port.WorkflowCallbackInvoker;
import com.hk.workflow.domain.vo.WorkflowEventOutboxVO;
import com.hk.workflow.mapper.WorkflowEventOutboxMapper;
import com.hk.workflow.service.IWorkflowEventOutboxService;
import com.hk.workflow.service.IWorkflowApplicationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 工作流事件发件箱业务实现，统一负责事件创建、查询、持久化、回调投递和人工重投。
 *
 * @author hk
 * @date 2026-10-13 15:18:19
 */
@Service
public class WorkflowEventOutboxServiceImpl extends BaseServiceImpl<WorkflowEventOutboxMapper, WorkflowEventOutbox, WorkflowEventOutboxVO>
        implements IWorkflowEventOutboxService {

    /**
     * 日志记录器。
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(WorkflowEventOutboxServiceImpl.class);
    private final WorkflowEventOutboxConvert outboxConvert;
    private final WorkflowCallbackInvoker callbackInvoker;
    private final WorkflowOutboxProperties properties;
    private final IWorkflowApplicationService applicationService;

    /**
     * 创建工作流事件发件箱业务服务。
     *
     * @param outboxConvert   发件箱模型转换器
     * @param callbackInvoker 业务回调调用端口
     * @param properties      发件箱投递配置
     * @param applicationService 工作流申请服务
     */
    public WorkflowEventOutboxServiceImpl(WorkflowEventOutboxConvert outboxConvert,
                                          WorkflowCallbackInvoker callbackInvoker,
                                          WorkflowOutboxProperties properties,
                                          IWorkflowApplicationService applicationService) {
        this.outboxConvert = outboxConvert;
        this.callbackInvoker = callbackInvoker;
        this.properties = properties;
        this.applicationService = applicationService;
    }

    /**
     * 在流程结束事务内保存回调事件，事务提交后直接调用本类投递方法。
     *
     * @param application 申请根记录
     * @param eventType   事件类型
     * @param taskId      任务标识，可为空
     * @param operatorId  操作人标识
     * @param action      审批动作，可为空
     * @param payload     事件扩展载荷
     * @throws ServiceException 事件不是流程结束类型时抛出
     */
    @Override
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
        long sequence = WorkflowPersistenceConstants.COMPLETION_EVENT_SEQUENCE;
        String eventId = UUID.randomUUID().toString();
        WorkflowEvent event = new WorkflowEvent(
                eventId, eventType, WorkflowPersistenceConstants.EVENT_PROTOCOL_VERSION, Instant.now(), sequence,
                String.valueOf(application.getId()),
                application.getBusinessType(), application.getBusinessId(), application.getProcessInstanceId(),
                taskId, operatorId, action, application.getTraceId(),
                payload == null ? Map.of() : Map.copyOf(payload));
        WorkflowEventOutbox outbox = new WorkflowEventOutbox();
        outbox.setId(IdWorker.getId());
        outbox.setApplicationId(application.getId());
        outbox.setEventId(eventId);
        outbox.setEventType(eventType.name());
        outbox.setSeq(sequence);
        outbox.setEventVersion(WorkflowPersistenceConstants.EVENT_PROTOCOL_VERSION);
        outbox.setTargetService(application.getExtensionService());
        outbox.setPayloadJson(JSON.toJSONString(event));
        outbox.setStatus(WorkflowOutboxStatus.PENDING.name());
        outbox.setRetryCount(0);
        outbox.setCreateTime(new Date());
        saveEvent(outbox);
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            dispatch(outbox);
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            /**
             * 在申请事务成功提交后投递，防止回滚申请提前触发业务回调。
             */
            @Override
            public void afterCommit() {
                dispatch(outbox);
            }
        });
    }

    /**
     * 投递流程结束回调，直接调用本类方法更新抢占及完成状态。
     *
     * @param record 待投递事件
     */
    @Override
    public void dispatch(WorkflowEventOutbox record) {
        if (record == null) {
            return;
        }
        String status = record.getStatus();
        boolean dispatchable = WorkflowOutboxStatus.PENDING.name().equals(status)
                || properties.isEnabledRetry()
                && (WorkflowOutboxStatus.PROCESSING.name().equals(status)
                || WorkflowOutboxStatus.RETRY.name().equals(status)
                || WorkflowOutboxStatus.DEAD.name().equals(status));
        if (!dispatchable) {
            return;
        }
        try {
            if (!claimForDispatch(record)) {
                return;
            }
            WorkflowEvent event = JSON.parseObject(record.getPayloadJson(), WorkflowEvent.class);
            WorkflowApplication application = applicationService.getById(record.getApplicationId());
            String traceId = application == null ? null : application.getTraceId();
            try (TraceContext.Scope ignored = TraceContext.open(TraceContext.resolve(traceId))) {
                WorkflowCallbackResult result = callbackInvoker.handleCallback(record.getTargetService(), event);
                if (result != null && result.type() == WorkflowCallbackResultType.SUCCESS) {
                    markCompleted(record);
                } else {
                    boolean retryable = result == null
                            || result.type() == WorkflowCallbackResultType.RETRYABLE_FAILURE;
                    fail(record, result == null ? "业务回调未返回结果" : result.message(), retryable);
                }
            }
        } catch (RuntimeException exception) {
            try {
                fail(record, exception.getMessage(), true);
            } catch (RuntimeException persistenceException) {
                LOGGER.error("工作流结束回调失败状态记录异常，eventId={}", record.getEventId(), persistenceException);
            }
        }
    }

    /**
     * 校验事件状态和重试配置后，直接调用本类投递方法进行人工重投。
     *
     * @param id 发件箱记录标识
     * @throws ServiceException 事件不存在、已完成或重试功能未启用时抛出
     */
    @Override
    public void retry(Long id) {
        WorkflowEventOutbox outbox = getById(id);
        if (outbox == null) {
            throw new ServiceException("工作流事件不存在");
        }
        if (!List.of(WorkflowOutboxStatus.PENDING.name(), WorkflowOutboxStatus.PROCESSING.name(),
                WorkflowOutboxStatus.RETRY.name(), WorkflowOutboxStatus.DEAD.name()).contains(outbox.getStatus())) {
            throw new ServiceException("只有尚未完成的工作流回调可以人工重投");
        }
        if (!properties.isEnabledRetry()) {
            throw new ServiceException("工作流回调重试功能未启用");
        }
        dispatch(outbox);
    }

    /**
     * 记录回调失败并计算下一次重试状态。
     *
     * @param record    回调事件
     * @param error     失败原因
     * @param retryable 是否允许重试
     */
    private void fail(WorkflowEventOutbox record, String error, boolean retryable) {
        int retryCount = record.getRetryCount() == null ? 1 : record.getRetryCount() + 1;
        boolean dead = !properties.isEnabledRetry() || !retryable || retryCount >= properties.getMaxRetries();
        markFailed(record, retryCount, dead ? WorkflowOutboxStatus.DEAD : WorkflowOutboxStatus.RETRY,
                error == null || error.length() <= WorkflowPersistenceConstants.MAX_OUTBOX_ERROR_LENGTH ? error : error.substring(0, WorkflowPersistenceConstants.MAX_OUTBOX_ERROR_LENGTH));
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
     * @param event      工作流事件
     * @param retryCount 当前重试次数
     * @param status     失败后的状态
     * @param lastError  失败原因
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
