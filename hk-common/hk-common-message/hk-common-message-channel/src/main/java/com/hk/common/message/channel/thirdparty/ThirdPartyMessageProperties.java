package com.hk.common.message.channel.thirdparty;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.HashMap;
import java.util.Map;

import static com.hk.common.message.channel.constant.MessageChannelConstants.THIRD_PARTY_PROPERTY_PREFIX;

/**
 * 第三方消息通道配置。
 *
 * @author hk
 * @date 2026-07-24 14:00:00
 */
@Setter
@Getter
@ConfigurationProperties(prefix = THIRD_PARTY_PROPERTY_PREFIX)
public class ThirdPartyMessageProperties {

    /**
     * 飞书配置。
     */
    private Feishu feishu = new Feishu();

    /**
     * 企业微信配置。
     */
    private WechatWork wechatWork = new WechatWork();

    /**
     * 钉钉配置。
     */
    private DingTalk dingTalk = new DingTalk();

    /**
     * 飞书配置。
     *
     * @author hk
     * @date 2026-07-24 14:00:00
     */
    @Setter
    @Getter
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
     * 企业微信配置。
     *
     * @author hk
     * @date 2026-07-24 14:00:00
     */
    @Setter
    @Getter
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
     * 钉钉配置。
     *
     * @author hk
     * @date 2026-07-24 14:00:00
     */
    @Setter
    @Getter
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
         * 按消息主题配置的 Webhook 地址。
         */
        private Map<String, String> webhookUrls = new HashMap<>();

        /**
         * 按消息主题配置的签名密钥。
         */
        private Map<String, String> secrets = new HashMap<>();

    }
}
