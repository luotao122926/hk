package com.hk.workflow.service.notification;

import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.message.core.enums.MessageChannelType;
import com.hk.common.message.core.gateway.MessagePublisher;
import com.hk.common.message.core.model.MessageCommand;
import com.hk.common.message.core.model.MessageTarget;
import com.hk.system.api.RemoteMessageService;
import com.hk.system.api.RemoteUserService;
import com.hk.system.api.notice.domain.dto.SystemNoticePublishDTO;
import com.hk.system.api.organization.domain.dto.WorkflowOrganizationQuery;
import com.hk.system.api.organization.domain.vo.WorkflowOrganizationUserVO;
import com.hk.workflow.constant.WorkflowNotificationConstants;
import com.hk.workflow.domain.enums.WorkflowOrganizationQueryType;
import com.hk.workflow.domain.notification.WorkflowNotificationMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

/**
 * 工作流通知发布服务，立即尽力投递系统站内通知和站外消息，并隔离通知异常。
 *
 * @author hk
 * @date 2026-10-13 15:18:19
 */
@Service
public class WorkflowNotificationPublisher {

    private static final Logger LOGGER = LoggerFactory.getLogger(WorkflowNotificationPublisher.class);

    private final MessagePublisher messagePublisher;
    private final RemoteMessageService messageService;
    private final RemoteUserService remoteUserService;

    /**
     * 创建工作流通知发布服务。
     *
     * @param messagePublisher  公共消息发布器
     * @param messageService    系统消息内部远程服务
     * @param remoteUserService 系统用户内部远程服务
     */
    public WorkflowNotificationPublisher(MessagePublisher messagePublisher,
                                         RemoteMessageService messageService,
                                         RemoteUserService remoteUserService) {
        this.messagePublisher = messagePublisher;
        this.messageService = messageService;
        this.remoteUserService = remoteUserService;
    }

    /**
     * 立即尽力发送通知，并隔离通知出口的全部运行时异常。
     *
     * @param message 工作流通知消息
     */
    public void publish(WorkflowNotificationMessage message) {
        if (message == null || message.receiverIds().isEmpty()) {
            return;
        }
        try {
            SystemNoticePublishDTO request = new SystemNoticePublishDTO(
                    WorkflowNotificationConstants.SYSTEM_NOTICE_SOURCE_TYPE,
                    message.applicationId() + ":" + message.notificationType() + ":" + message.eventId(),
                    message.title(),
                    message.content(),
                    message.receiverIds(),
                    WorkflowNotificationConstants.DETAIL_URL_PREFIX + message.applicationId());
            try {
                AjaxResult<Boolean> response = messageService.publish(request);
                if (!AjaxResult.isSuccess(response) || !Boolean.TRUE.equals(response.getData())) {
                    throw new IllegalStateException(response == null ? "系统通知服务不可用" : response.getMsg());
                }
            } catch (RuntimeException exception) {
                logFailure(message, exception);
            }
            List<String> externalChannels = message.channels().stream()
                    .filter(channel -> !WorkflowNotificationConstants.IN_APP_CHANNEL.equalsIgnoreCase(channel))
                    .sorted().toList();
            if (externalChannels.isEmpty()) {
                return;
            }
            List<WorkflowOrganizationUserVO> users;
            try {
                WorkflowOrganizationQuery organizationQuery = new WorkflowOrganizationQuery(
                        WorkflowOrganizationQueryType.USERS.name(), message.receiverIds(), List.of(), List.of(), null, null, null, null);
                AjaxResult<List<WorkflowOrganizationUserVO>> response = remoteUserService.resolveWorkflowOrganization(
                        organizationQuery, SecurityConstants.INNER);
                if (!AjaxResult.isSuccess(response) || response.getData() == null) {
                    throw new IllegalStateException(response == null ? "系统组织目录不可用" : response.getMsg());
                }
                users = response.getData();
            } catch (RuntimeException exception) {
                logFailure(message, exception);
                return;
            }
            for (String channelCode : externalChannels) {
                try {
                    if (channelCode == null || channelCode.isBlank()) {
                        throw new IllegalArgumentException("工作流通知通道不能为空");
                    }
                    String[] parts = channelCode.trim().split(":", 2);
                    String channelName = parts[0].trim().toUpperCase(Locale.ROOT);
                    MessageChannelType channel = MessageChannelType.valueOf(channelName);
                    String sendType = parts.length == 2 && !parts[1].isBlank() ? parts[1].trim() : null;
                    MessageTarget target = new MessageTarget(channel, sendType, false);
                    List<String> receivers = users.stream()
                            .map(user -> switch (target.channel()) {
                                case MAIL -> {
                                    yield user.getEmail();
                                }
                                case SMS -> {
                                    yield user.getPhoneNumber();
                                }
                                default -> {
                                    yield user.getUserId();
                                }
                            })
                            .filter(value -> value != null && !value.isBlank())
                            .map(String::trim)
                            .distinct()
                            .toList();
                    if (receivers.isEmpty()) {
                        LOGGER.warn("工作流站外通知没有可用接收地址，applicationId={}，eventId={}，channel={}",
                                message.applicationId(), message.eventId(), target.channel());
                        continue;
                    }
                    messagePublisher.publish(MessageCommand.builder()
                            .messageId(message.eventId())
                            .businessType(WorkflowNotificationConstants.MESSAGE_BUSINESS_TYPE)
                            .topic(WorkflowNotificationConstants.TOPIC_PREFIX + message.notificationType().toLowerCase(Locale.ROOT))
                            .title(message.title())
                            .content(message.content())
                            .payload(message)
                            .receivers(receivers)
                            .targets(List.of(target))
                            .build());
                } catch (RuntimeException exception) {
                    logFailure(message, exception);
                }
            }
        } catch (RuntimeException exception) {
            logFailure(message, exception);
        }
    }

    /**
     * 记录通知失败摘要，不输出标题、正文或表单业务数据。
     *
     * @param message   工作流通知消息
     * @param exception 发送异常
     */
    private void logFailure(WorkflowNotificationMessage message, RuntimeException exception) {
        LOGGER.warn("工作流通知发送失败，applicationId={}，eventId={}",
                message.applicationId(), message.eventId(), exception);
    }
}
