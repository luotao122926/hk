package com.hk.message.core.gateway;

import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.model.MessageTemplate;

/**
 * 消息模板远程访问接口。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
public interface MessageTemplateGateway {
    /**
     * 查询启用的消息模板。
     *
     * @param code    模板编码
     * @param channel 消息通道
     * @return 模板，不存在时返回空
     */
    MessageTemplate findEnabled(String code, MessageChannelType channel);
}
