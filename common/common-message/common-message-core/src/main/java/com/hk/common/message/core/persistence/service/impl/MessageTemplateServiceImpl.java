package com.hk.common.message.core.persistence.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.message.core.enums.MessageChannelType;
import com.hk.common.message.core.persistence.service.IMessageTemplateService;
import com.hk.common.message.core.persistence.domain.MessageTemplate;
import com.hk.common.message.core.persistence.mapper.MessageTemplateMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import static com.hk.common.message.core.constant.MessageCoreConstants.ENABLED_STATUS;

/**
 * 本地消息模板网关，直接访问当前服务数据库。
 *
 * @author hk
 * @date 2026-08-31 00:00:00
 */
@Service
public class MessageTemplateServiceImpl extends BaseServiceImpl<MessageTemplateMapper, MessageTemplate, Void>
        implements IMessageTemplateService {

    @Resource
    private MessageTemplateMapper mapper;

    /**
     * {@inheritDoc}
     */
    @Override
    public MessageTemplate findEnabled(String code, MessageChannelType channel) {
        var row = mapper.selectList(new LambdaQueryWrapper<MessageTemplate>()
                .eq(MessageTemplate::getTemplateCode, code)
                .eq(MessageTemplate::getChannel, channel.name())
                .eq(MessageTemplate::getStatus, ENABLED_STATUS)
                .orderByDesc(MessageTemplate::getVersion)).stream().findFirst().orElse(null);
        return row;
    }
}
