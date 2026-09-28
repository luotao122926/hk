package com.hk.workflow.service.notification;

import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.message.core.enums.MessageChannelType;
import com.hk.common.message.core.gateway.MessagePublisher;
import com.hk.common.message.core.model.MessageCommand;
import com.hk.common.message.core.model.MessageTarget;
import com.hk.system.api.RemoteMessageService;
import com.hk.system.api.RemoteUserService;
import com.hk.system.api.domain.dto.SystemNoticePublishDTO;
import com.hk.system.api.domain.dto.WorkflowOrganizationQuery;
import com.hk.system.api.domain.vo.WorkflowOrganizationUserVO;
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
 * @date 2026-09-23 15:01:52
 */
@Service
public class WorkflowNotificationPublisher {

    /**
     * 工作流通知消息业务类型。
     */
    public static final String MESSAGE_BUSINESS_TYPE = "WORKFLOW_NOTIFICATION";

    /**
     * 流程配置中的系统站内通知通道。
     */
    public static final String IN_APP_CHANNEL = "IN_APP";

    /**
     * 系统通知来源类型。
     */
    private static final String SYSTEM_NOTICE_SOURCE_TYPE = "WORKFLOW";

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
            publishSystemAndExternalMessage(message);
        } catch (RuntimeException exception) {
            logFailure(message, exception);
        }
    }

    /**
     * 分别发布系统站内通知和站外消息，任一出口失败都不影响另一个出口。
     *
     * @param message 工作流通知消息
     */
    private void publishSystemAndExternalMessage(WorkflowNotificationMessage message) {
        publishSystemNotice(message);
        List<String> externalChannels = message.channels().stream()
                .filter(channel -> !IN_APP_CHANNEL.equalsIgnoreCase(channel))
                .sorted()
                .toList();
        if (externalChannels.isEmpty()) {
            return;
        }
        publishExternalMessages(message, externalChannels);
    }

    /**
     * 解析接收人的站外联系方式，并按物理通道分别交给公共消息模块。
     *
     * @param message          工作流通知消息
     * @param externalChannels 站外消息通道编码
     */
    private void publishExternalMessages(WorkflowNotificationMessage message, List<String> externalChannels) {
        List<WorkflowOrganizationUserVO> users;
        try {
            users = resolveRecipientProfiles(message.receiverIds());
        } catch (RuntimeException exception) {
            logFailure(message, exception);
            return;
        }
        for (String channelCode : externalChannels) {
            try {
                MessageTarget target = toTarget(channelCode);
                List<String> receivers = resolveExternalReceivers(target.channel(), users);
                if (receivers.isEmpty()) {
                    LOGGER.warn("工作流站外通知没有可用接收地址，applicationId={}，eventId={}，channel={}",
                            message.applicationId(), message.eventId(), target.channel());
                    continue;
                }
                messagePublisher.publish(toCommand(message, target, receivers));
            } catch (RuntimeException exception) {
                logFailure(message, exception);
            }
        }
    }

    /**
     * 通过系统服务幂等写入站内通知，失败时仅记录技术日志。
     *
     * @param message 工作流通知消息
     */
    private void publishSystemNotice(WorkflowNotificationMessage message) {
        SystemNoticePublishDTO request = new SystemNoticePublishDTO(
                SYSTEM_NOTICE_SOURCE_TYPE,
                systemNoticeSourceId(message),
                message.title(),
                message.content(),
                message.receiverIds(),
                "/hk/workflow/applications/" + message.applicationId());
        try {
            AjaxResult<Boolean> response = messageService.publish(request);
            if (!AjaxResult.isSuccess(response) || !Boolean.TRUE.equals(response.getData())) {
                throw new IllegalStateException(response == null ? "系统通知服务不可用" : response.getMsg());
            }
        } catch (RuntimeException exception) {
            logFailure(message, exception);
        }
    }

    /**
     * 将工作流通知转换为公共消息发送命令。
     *
     * @param message 工作流通知消息
     * @param target           站外消息物理通道
     * @param receivers        当前物理通道接收地址
     * @return 公共消息发送命令
     */
    private MessageCommand toCommand(WorkflowNotificationMessage message, MessageTarget target,
                                     List<String> receivers) {
        return MessageCommand.builder()
                .messageId(message.eventId())
                .businessType(MESSAGE_BUSINESS_TYPE)
                .topic("workflow.notification." + message.notificationType().toLowerCase(Locale.ROOT))
                .title(message.title())
                .content(message.content())
                .payload(message)
                .receivers(receivers)
                .targets(List.of(target))
                .build();
    }

    /**
     * 从系统组织目录读取有效接收人的站外联系方式。
     *
     * @param receiverIds 接收用户标识
     * @return 有效用户及其联系方式
     */
    private List<WorkflowOrganizationUserVO> resolveRecipientProfiles(List<String> receiverIds) {
        WorkflowOrganizationQuery request = new WorkflowOrganizationQuery(
                "USERS", receiverIds, List.of(), List.of(), null, null, null, null);
        AjaxResult<List<WorkflowOrganizationUserVO>> response = remoteUserService.resolveWorkflowOrganization(
                request, SecurityConstants.INNER);
        if (!AjaxResult.isSuccess(response) || response.getData() == null) {
            throw new IllegalStateException(response == null ? "系统组织目录不可用" : response.getMsg());
        }
        return response.getData();
    }

    /**
     * 按站外消息通道提取实际接收地址。
     *
     * @param channel 消息通道
     * @param users   有效用户及其联系方式
     * @return 去重后的实际接收地址
     */
    private List<String> resolveExternalReceivers(MessageChannelType channel,
                                                  List<WorkflowOrganizationUserVO> users) {
        return users.stream()
                .map(user -> switch (channel) {
                    case MAIL -> user.getEmail();
                    case SMS -> user.getPhoneNumber();
                    default -> user.getUserId();
                })
                .filter(value -> value != null && !value.isBlank())
                .map(String::trim)
                .distinct()
                .toList();
    }

    /**
     * 将流程配置中的通道编码转换为公共消息投递目标。
     *
     * @param channelCode 通道编码，可使用“通道:发送类型”格式
     * @return 公共消息投递目标
     */
    private MessageTarget toTarget(String channelCode) {
        if (channelCode == null || channelCode.isBlank()) {
            throw new IllegalArgumentException("工作流通知通道不能为空");
        }
        String[] parts = channelCode.trim().split(":", 2);
        String channelName = parts[0].trim().toUpperCase(Locale.ROOT);
        MessageChannelType channel = MessageChannelType.valueOf(channelName);
        String sendType = parts.length == 2 && !parts[1].isBlank() ? parts[1].trim() : null;
        return new MessageTarget(channel, sendType, false);
    }

    /**
     * 生成系统通知来源幂等标识。
     *
     * @param message 工作流通知消息
     * @return 系统通知来源幂等标识
     */
    private String systemNoticeSourceId(WorkflowNotificationMessage message) {
        return message.applicationId() + ":" + message.notificationType() + ":" + message.eventId();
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
