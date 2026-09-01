package com.hk.message.core.persistence.config;

import com.hk.message.core.persistence.service.MessageConsumeServiceImpl;
import com.hk.message.core.persistence.service.MessageOutboxServiceImpl;
import com.hk.message.core.persistence.service.MessageTemplateServiceImpl;
import com.hk.message.core.persistence.mapper.MessageTemplateMapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Import;

/**
 * 消息持久化组件自动配置。
 *
 * @author hk
 * @date 2026-08-31 00:00:00
 */
@AutoConfiguration
@MapperScan(basePackageClasses = MessageTemplateMapper.class)
@Import({MessageOutboxServiceImpl.class, MessageConsumeServiceImpl.class, MessageTemplateServiceImpl.class})
public class MessagePersistenceAutoConfiguration {
}



