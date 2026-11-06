package com.hk.common.message.channel.local;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import static com.hk.common.message.channel.constant.MessageChannelConstants.LOCAL_PROPERTY_PREFIX;

/**
 * 本地消息通道线程池配置。
 *
 * @author hk
 * @date 2026-07-29 13:40:00
 */
@Setter
@Getter
@ConfigurationProperties(prefix = LOCAL_PROPERTY_PREFIX)
public class LocalMessageProperties {

    /**
     * 本地消息消费核心线程数。
     */
    private int corePoolSize = 2;

    /**
     * 本地消息消费最大线程数。
     */
    private int maxPoolSize = 4;

    /**
     * 本地消息等待队列容量。
     */
    private int queueCapacity = 1000;

}
