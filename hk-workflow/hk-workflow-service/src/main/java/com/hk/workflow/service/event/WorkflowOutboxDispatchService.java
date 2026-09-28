package com.hk.workflow.service.event;

import com.alibaba.fastjson2.JSON;
import com.hk.workflow.core.enums.WorkflowCallbackResultType;
import com.hk.workflow.core.event.WorkflowEvent;
import com.hk.workflow.core.model.WorkflowCallbackResult;
import com.hk.workflow.domain.WorkflowEventOutbox;
import com.hk.workflow.domain.enums.WorkflowOutboxStatus;
import com.hk.workflow.domain.port.WorkflowCallbackInvoker;
import com.hk.workflow.config.WorkflowOutboxProperties;
import com.hk.workflow.service.IWorkflowEventOutboxService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * 工作流 Outbox 事务后投递服务。
 *
 * @author hk
 * @date 2026-09-28 12:08:12
 */
@Service
public class WorkflowOutboxDispatchService {

    /**
     * 日志记录器。
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(WorkflowOutboxDispatchService.class);

    private final WorkflowCallbackInvoker callbackInvoker;
    private final IWorkflowEventOutboxService persistenceService;
    private final WorkflowOutboxProperties properties;

    /**
     * 创建工作流 Outbox 投递服务。
     *
     * @param callbackInvoker    业务回调调用端口
     * @param persistenceService Outbox 持久化服务
     * @param properties         Outbox 配置
     */
    public WorkflowOutboxDispatchService(WorkflowCallbackInvoker callbackInvoker,
                                         IWorkflowEventOutboxService persistenceService,
                                         WorkflowOutboxProperties properties) {
        this.callbackInvoker = callbackInvoker;
        this.persistenceService = persistenceService;
        this.properties = properties;
    }

    /**
     * 投递一条流程终态回调事件。
     *
     * @param record 待投递事件
     */
    public void dispatch(WorkflowEventOutbox record) {
        if (record == null || !isDispatchable(record.getStatus())) {
            return;
        }
        try {
            if (!claim(record)) {
                return;
            }
            WorkflowEvent event = JSON.parseObject(record.getPayloadJson(), WorkflowEvent.class);
            WorkflowCallbackResult result = callbackInvoker.handleCallback(record.getTargetService(), event);
            if (result != null && result.type() == WorkflowCallbackResultType.SUCCESS) {
                persistenceService.markCompleted(record);
            } else {
                boolean retryable = result == null
                        || result.type() == WorkflowCallbackResultType.RETRYABLE_FAILURE;
                fail(record, result == null ? "业务回调未返回结果" : result.message(), retryable);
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
     * 原子抢占一条待投递、处理中断或待重试事件。
     *
     * @param record 待投递事件
     * @return 是否抢占成功
     */
    private boolean claim(WorkflowEventOutbox record) {
        return persistenceService.claimForDispatch(record);
    }

    /**
     * 判断事件是否允许首次投递或人工重试。
     *
     * @param status 当前状态
     * @return 是否允许投递
     */
    private boolean isDispatchable(String status) {
        if (WorkflowOutboxStatus.PENDING.name().equals(status)) {
            return true;
        }
        return properties.isEnabledRetry()
                && (WorkflowOutboxStatus.PROCESSING.name().equals(status)
                || WorkflowOutboxStatus.RETRY.name().equals(status)
                || WorkflowOutboxStatus.DEAD.name().equals(status));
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
        boolean dead = !properties.isEnabledRetry()
                || !retryable
                || retryCount >= properties.getMaxRetries();
        persistenceService.markFailed(record, retryCount,
                dead ? WorkflowOutboxStatus.DEAD : WorkflowOutboxStatus.RETRY, truncate(error));
    }

    /**
     * 将错误信息截断到数据库字段允许的最大长度。
     *
     * @param error 原始错误信息
     * @return 截断后的错误信息
     */
    private static String truncate(String error) {
        return error == null || error.length() <= 2000 ? error : error.substring(0, 2000);
    }
}
