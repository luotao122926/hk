package com.hk.message.channel.thirdparty;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.HashMap;
import java.util.Map;

/**
 * 第三方消息通道配置。
 *
 * @author hk
 * @date 2026-07-24 14:00:00
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "hk.message.third-party")
public class ThirdPartyMessageProperties {
    /**
     * 飞书机器人配置。
     */
    private Feishu feishu = new Feishu();

    /**
     * 企业微信机器人配置。
     */
    private WechatWork wechatWork = new WechatWork();

    /**
     * 钉钉机器人配置。
     */
    private DingTalk dingTalk = new DingTalk();

    /**
     * RocketMQ 生产者配置。
     */
    private RocketMq rocketMq = new RocketMq();

    /**
     * 飞书机器人配置。
     *
     * @author hk
     * @date 2026-07-24 14:00:00
     */
    @Getter
    @Setter
    public static class Feishu {
        /**
         * 是否启用飞书通道。
         */
        private boolean enabled;

        /**
         * 默认机器人 Webhook 地址。
         */
        private String defaultWebhookUrl;

        /**
         * 默认机器人签名密钥。
         */
        private String defaultSecret;

        /**
         * 按消息主题配置的机器人 Webhook 地址。
         */
        private Map<String, String> webhookUrls = new HashMap<>();

        /**
         * 按消息主题配置的机器人签名密钥。
         */
        private Map<String, String> secrets = new HashMap<>();
    }

    /**
     * 企业微信机器人配置。
     *
     * @author hk
     * @date 2026-07-24 14:00:00
     */
    @Getter
    @Setter
    public static class WechatWork {
        /**
         * 是否启用企业微信通道。
         */
        private boolean enabled;

        /**
         * 默认机器人 Webhook 地址。
         */
        private String defaultWebhookUrl;

        /**
         * 按消息主题配置的机器人 Webhook 地址。
         */
        private Map<String, String> webhookUrls = new HashMap<>();
    }

    /**
     * 钉钉机器人配置。
     *
     * @author hk
     * @date 2026-07-24 14:00:00
     */
    @Getter
    @Setter
    public static class DingTalk {
        /**
         * 是否启用钉钉通道。
         */
        private boolean enabled;

        /**
         * 默认机器人 Webhook 地址。
         */
        private String defaultWebhookUrl;

        /**
         * 默认机器人签名密钥。
         */
        private String defaultSecret;

        /**
         * 按主题配置的 Webhook 地址。
         */
        private Map<String, String> webhookUrls = new HashMap<>();

        /**
         * 按主题配置的签名密钥。
         */
        private Map<String, String> secrets = new HashMap<>();
    }

    /**
     * RocketMQ 生产者配置。
     *
     * @author hk
     * @date 2026-07-24 14:00:00
     */
    @Getter
    @Setter
    public static class RocketMq {
        /**
         * 是否启用 RocketMQ 通道。
         */
        private boolean enabled;

        /**
         * NameServer 地址。
         */
        private String nameServer;

        /**
         * 生产者组名称。
         */
        private String producerGroup = "hk-message-producer";

        /**
         * 发送超时时间，单位为毫秒。
         */
        private long sendTimeoutMillis = 3000L;
    }
}
