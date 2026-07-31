package com.hk.message.remote;

import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.gateway.MessageTemplateGateway;
import com.hk.message.core.model.MessageTemplate;
import com.hk.system.api.RemoteMessageService;
import com.hk.system.api.domain.vo.SysMessageTemplateVO;
import org.springframework.stereotype.Component;

/**
 * 通过系统服务查询消息模板。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
@Component
public class RemoteMessageTemplateGateway implements MessageTemplateGateway {
    /**
     * 消息远程服务。
     */
    private final RemoteMessageService remoteMessageService;

    /**
     * 创建远程模板网关。
     *
     * @param remoteMessageService 消息远程服务
     */
    public RemoteMessageTemplateGateway(RemoteMessageService remoteMessageService) {
        this.remoteMessageService = remoteMessageService;
    }

    /**
     * 查询启用模板。
     *
     * @param code 模板编码
     * @param channel 消息通道
     * @return 模板数据
     */
    @Override
    public MessageTemplate findEnabled(String code, MessageChannelType channel) {
        SysMessageTemplateVO dto = RemoteMessageResponseValidator.requireData(
                remoteMessageService.findTemplate(code, channel.name()), "查询消息模板");
        if (dto == null) {
            return null;
        }
        return MessageTemplate.builder()
                .code(dto.getTemplateCode())
                .channel(dto.getChannel())
                .title(dto.getTitle())
                .content(dto.getContent())
                .version(dto.getVersion())
                .build();
    }
}
