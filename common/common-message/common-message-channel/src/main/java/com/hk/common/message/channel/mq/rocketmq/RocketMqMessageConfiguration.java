package com.hk.common.message.channel.mq.rocketmq;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * RocketMQ 消息配置注册。
 *
 * @author hk
 * @date 2026-09-02 15:00:00
 */
@Configuration
@EnableConfigurationProperties(RocketMqMessageProperties.class)
public class RocketMqMessageConfiguration {
}
