package com.hk.common.message.core.persistence.service;

import com.hk.common.message.core.enums.MessageChannelType;
import com.hk.common.message.core.persistence.domain.MessageTemplate;

/**
 * 消息模板远程访问接口。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
public interface IMessageTemplateService {
    /**
     * 查询启用的消息模板。
     *
     * @param code    模板编码
     * @param channel 消息通道
     * @return 模板，不存在时返回空
     */
    MessageTemplate findEnabled(String code, MessageChannelType channel);
}


