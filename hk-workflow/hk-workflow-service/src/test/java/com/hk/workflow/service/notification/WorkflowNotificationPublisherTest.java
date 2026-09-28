package com.hk.workflow.service.notification;

import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.message.core.gateway.MessagePublisher;
import com.hk.common.message.core.model.MessageCommand;
import com.hk.system.api.RemoteMessageService;
import com.hk.system.api.RemoteUserService;
import com.hk.system.api.domain.dto.SystemNoticePublishDTO;
import com.hk.system.api.domain.vo.WorkflowOrganizationUserVO;
import com.hk.workflow.domain.notification.WorkflowNotificationMessage;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 工作流通知公共消息发布测试。
 *
 * @author hk
 * @date 2026-09-23 15:01:52
 */
class WorkflowNotificationPublisherTest {

    /**
     * 验证通知由调用线程立即发布且不创建额外事务。
     */
    @Test
    void shouldPublishImmediatelyWithoutAdditionalTransaction() {
        MessagePublisher messagePublisher = mock(MessagePublisher.class);
        RemoteMessageService messageService = mock(RemoteMessageService.class);
        RemoteUserService remoteUserService = mock(RemoteUserService.class);
        when(messageService.publish(any())).thenReturn(AjaxResult.ok(true));
        WorkflowNotificationPublisher publisher = new WorkflowNotificationPublisher(
                messagePublisher, messageService, remoteUserService);
        WorkflowNotificationMessage message = message();

        publisher.publish(message);

        ArgumentCaptor<SystemNoticePublishDTO> requestCaptor = ArgumentCaptor.forClass(SystemNoticePublishDTO.class);
        verify(messageService).publish(requestCaptor.capture());
        SystemNoticePublishDTO request = requestCaptor.getValue();
        assertEquals("WORKFLOW", request.sourceType());
        assertEquals("20:CC:CC:process:node", request.sourceId());
        assertEquals(List.of("100"), request.receiverIds());
        assertEquals("/hk/workflow/applications/20", request.targetUrl());
        verify(messagePublisher, never()).publish(any());
        verify(remoteUserService, never()).resolveWorkflowOrganization(any(), any());
    }

    /**
     * 验证消息模块异常不会向流程调用方传播。
     */
    @Test
    void shouldIgnoreMessagePublishingFailure() {
        MessagePublisher messagePublisher = mock(MessagePublisher.class);
        RemoteMessageService messageService = mock(RemoteMessageService.class);
        RemoteUserService remoteUserService = mock(RemoteUserService.class);
        when(messageService.publish(any())).thenReturn(AjaxResult.ok(true));
        when(remoteUserService.resolveWorkflowOrganization(any(), any())).thenReturn(AjaxResult.ok(List.of(user())));
        doThrow(new IllegalStateException("message unavailable"))
                .when(messagePublisher).publish(any(MessageCommand.class));
        WorkflowNotificationPublisher publisher = new WorkflowNotificationPublisher(
                messagePublisher, messageService, remoteUserService);

        assertDoesNotThrow(() -> publisher.publish(message(Set.of("MAIL"))));

        ArgumentCaptor<MessageCommand> commandCaptor = ArgumentCaptor.forClass(MessageCommand.class);
        verify(messagePublisher).publish(commandCaptor.capture());
        assertEquals(List.of("workflow@example.com"), commandCaptor.getValue().getReceivers());
        verify(messageService).publish(any(SystemNoticePublishDTO.class));
    }

    /**
     * 验证系统通知失败时仍继续发布站外通知。
     */
    @Test
    void shouldPublishExternalMessageWhenSystemNoticeFails() {
        MessagePublisher messagePublisher = mock(MessagePublisher.class);
        RemoteMessageService messageService = mock(RemoteMessageService.class);
        RemoteUserService remoteUserService = mock(RemoteUserService.class);
        doThrow(new IllegalStateException("system unavailable"))
                .when(messageService).publish(any(SystemNoticePublishDTO.class));
        when(remoteUserService.resolveWorkflowOrganization(any(), any())).thenReturn(AjaxResult.ok(List.of(user())));
        WorkflowNotificationPublisher publisher = new WorkflowNotificationPublisher(
                messagePublisher, messageService, remoteUserService);

        assertDoesNotThrow(() -> publisher.publish(message(Set.of("IN_APP", "SMS"))));

        verify(messageService).publish(any(SystemNoticePublishDTO.class));
        ArgumentCaptor<MessageCommand> commandCaptor = ArgumentCaptor.forClass(MessageCommand.class);
        verify(messagePublisher).publish(commandCaptor.capture());
        assertEquals(List.of("13800000000"), commandCaptor.getValue().getReceivers());
    }

    /**
     * 创建供测试使用的工作流通知。
     *
     * @return 工作流通知
     */
    private WorkflowNotificationMessage message() {
        return message(Set.of());
    }

    /**
     * 创建指定通道的工作流通知。
     *
     * @param channels 通知通道
     * @return 工作流通知
     */
    private WorkflowNotificationMessage message(Set<String> channels) {
        return new WorkflowNotificationMessage(
                20L, "CC:process:node", "CC", List.of("100"),
                "流程抄送", "请查看", channels);
    }

    /**
     * 创建带站外联系方式的组织目录用户。
     *
     * @return 组织目录用户
     */
    private WorkflowOrganizationUserVO user() {
        WorkflowOrganizationUserVO user = new WorkflowOrganizationUserVO();
        user.setUserId("100");
        user.setEmail("workflow@example.com");
        user.setPhoneNumber("13800000000");
        return user;
    }
}
