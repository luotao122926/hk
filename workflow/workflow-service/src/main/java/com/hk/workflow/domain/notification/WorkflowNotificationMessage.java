package com.hk.workflow.domain.notification;

import java.util.List;
import java.util.Set;

/**
 * 工作流通知消息，由公共消息模块完成实际通道投递。
 *
 * @param applicationId    申请标识
 * @param eventId          通知事件标识
 * @param notificationType 通知类型
 * @param receiverIds      接收人标识
 * @param title            通知标题
 * @param content          通知内容
 * @param channels         站外通知通道编码，站内通知固定写入系统通知
 * @author hk
 * @date 2026-09-23 12:16:54
 */
public record WorkflowNotificationMessage(Long applicationId, String eventId, String notificationType,
                                          List<String> receiverIds, String title, String content,
                                          Set<String> channels) {

    /**
     * 发布消息中的接收人和通道集合。
     */
    public WorkflowNotificationMessage {
        receiverIds = receiverIds == null ? List.of() : List.copyOf(receiverIds);
        channels = channels == null ? Set.of() : Set.copyOf(channels);
    }
}
