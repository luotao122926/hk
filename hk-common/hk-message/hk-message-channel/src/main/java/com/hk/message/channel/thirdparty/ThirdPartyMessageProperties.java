package com.hk.message.channel.thirdparty;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.HashMap;
import java.util.Map;

/**
 * 第三方消息通道配置。
 *
 * @author hk
 * @date 2026-07-24 14:00:00
 */
@ConfigurationProperties(prefix = "hk.message.third-party")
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
     * RocketMQ 配置。
     */
    private RocketMq rocketMq = new RocketMq();

    /**
     * 获取飞书配置。
     *
     * @return 飞书配置
     */
    public Feishu getFeishu() {
        return feishu;
    }

    /**
     * 设置飞书配置。
     *
     * @param feishu 飞书配置
     */
    public void setFeishu(Feishu feishu) {
        this.feishu = feishu;
    }

    /**
     * 获取企业微信配置。
     *
     * @return 企业微信配置
     */
    public WechatWork getWechatWork() {
        return wechatWork;
    }

    /**
     * 设置企业微信配置。
     *
     * @param wechatWork 企业微信配置
     */
    public void setWechatWork(WechatWork wechatWork) {
        this.wechatWork = wechatWork;
    }

    /**
     * 获取钉钉配置。
     *
     * @return 钉钉配置
     */
    public DingTalk getDingTalk() {
        return dingTalk;
    }

    /**
     * 设置钉钉配置。
     *
     * @param dingTalk 钉钉配置
     */
    public void setDingTalk(DingTalk dingTalk) {
        this.dingTalk = dingTalk;
    }

    /**
     * 获取 RocketMQ 配置。
     *
     * @return RocketMQ 配置
     */
    public RocketMq getRocketMq() {
        return rocketMq;
    }

    /**
     * 设置 RocketMQ 配置。
     *
     * @param rocketMq RocketMQ 配置
     */
    public void setRocketMq(RocketMq rocketMq) {
        this.rocketMq = rocketMq;
    }

    /**
     * 飞书配置。
     *
     * @author hk
     * @date 2026-07-24 14:00:00
     */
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

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getDefaultWebhookUrl() {
            return defaultWebhookUrl;
        }

        public void setDefaultWebhookUrl(String defaultWebhookUrl) {
            this.defaultWebhookUrl = defaultWebhookUrl;
        }

        public String getDefaultSecret() {
            return defaultSecret;
        }

        public void setDefaultSecret(String defaultSecret) {
            this.defaultSecret = defaultSecret;
        }

        public Map<String, String> getWebhookUrls() {
            return webhookUrls;
        }

        public void setWebhookUrls(Map<String, String> webhookUrls) {
            this.webhookUrls = webhookUrls;
        }

        public Map<String, String> getSecrets() {
            return secrets;
        }

        public void setSecrets(Map<String, String> secrets) {
            this.secrets = secrets;
        }
    }

    /**
     * 企业微信配置。
     *
     * @author hk
     * @date 2026-07-24 14:00:00
     */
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

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getDefaultWebhookUrl() {
            return defaultWebhookUrl;
        }

        public void setDefaultWebhookUrl(String defaultWebhookUrl) {
            this.defaultWebhookUrl = defaultWebhookUrl;
        }

        public Map<String, String> getWebhookUrls() {
            return webhookUrls;
        }

        public void setWebhookUrls(Map<String, String> webhookUrls) {
            this.webhookUrls = webhookUrls;
        }
    }

    /**
     * 钉钉配置。
     *
     * @author hk
     * @date 2026-07-24 14:00:00
     */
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

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getDefaultWebhookUrl() {
            return defaultWebhookUrl;
        }

        public void setDefaultWebhookUrl(String defaultWebhookUrl) {
            this.defaultWebhookUrl = defaultWebhookUrl;
        }

        public String getDefaultSecret() {
            return defaultSecret;
        }

        public void setDefaultSecret(String defaultSecret) {
            this.defaultSecret = defaultSecret;
        }

        public Map<String, String> getWebhookUrls() {
            return webhookUrls;
        }

        public void setWebhookUrls(Map<String, String> webhookUrls) {
            this.webhookUrls = webhookUrls;
        }

        public Map<String, String> getSecrets() {
            return secrets;
        }

        public void setSecrets(Map<String, String> secrets) {
            this.secrets = secrets;
        }
    }

    /**
     * RocketMQ 配置。
     *
     * @author hk
     * @date 2026-07-24 14:00:00
     */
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

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getNameServer() {
            return nameServer;
        }

        public void setNameServer(String nameServer) {
            this.nameServer = nameServer;
        }

        public String getProducerGroup() {
            return producerGroup;
        }

        public void setProducerGroup(String producerGroup) {
            this.producerGroup = producerGroup;
        }

        public long getSendTimeoutMillis() {
            return sendTimeoutMillis;
        }

        public void setSendTimeoutMillis(long sendTimeoutMillis) {
            this.sendTimeoutMillis = sendTimeoutMillis;
        }
    }
}
