package com.hk.message.channel.thirdparty;

import com.hk.message.core.model.MessageEnvelope;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 企业微信自定义机器人消息客户端。
 *
 * @author hk
 * @date 2026-07-24 14:00:00
 */
@Component
@ConditionalOnClass(RestClient.class)
@ConditionalOnMissingBean(WechatWorkWebhookMessageClient.class)
@ConditionalOnProperty(
        prefix = "hk.message.third-party.wechat-work",
        name = "enabled",
        havingValue = "true"
)
public class WechatWorkWebhookMessageClient implements ThirdPartyMessageClient {
    /**
     * HTTP 客户端。
     */
    private final RestClient restClient;

    /**
     * 企业微信机器人配置。
     */
    private final ThirdPartyMessageProperties.WechatWork properties;

    /**
     * 创建企业微信机器人客户端。
     *
     * @param restClient HTTP 客户端
     * @param properties 企业微信配置
     */
    public WechatWorkWebhookMessageClient(
            ThirdPartyMessageProperties properties) {
        this.restClient = RestClient.create();
        this.properties = properties.getWechatWork();
    }

    /**
     * 获取企业微信发送类型。
     *
     * @return 企业微信发送类型
     */
    @Override
    public String getSendType() {
        return "wechatWork";
    }

    /**
     * 发送企业微信机器人消息。
     *
     * @param envelope 消息信封
     */
    @Override
    public void send(MessageEnvelope envelope) {
        String webhookUrl = selectWebhook(envelope.getTopic());
        if (webhookUrl == null || webhookUrl.isBlank()) {
            throw new ThirdPartyMessageException("未配置企业微信机器人 Webhook 地址");
        }
        Map<String, Object> text = new LinkedHashMap<>();
        text.put("content", buildText(envelope));
        if (envelope.getReceivers() != null && !envelope.getReceivers().isEmpty()) {
            text.put("mentioned_list", envelope.getReceivers());
        }
        Map<String, Object> body = Map.of("msgtype", "text", "text", text);
        try {
            Map<?, ?> response = restClient.post()
                    .uri(webhookUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(Map.class);
            validateResponse(response);
        } catch (ThirdPartyMessageException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw new ThirdPartyMessageException("企业微信消息发送失败", exception);
        }
    }

    /**
     * 检查企业微信返回结果。
     *
     * @param response 企业微信返回内容
     */
    private void validateResponse(Map<?, ?> response) {
        if (response == null) {
            throw new ThirdPartyMessageException("企业微信未返回发送结果");
        }
        Object errorCode = response.get("errcode");
        if (errorCode != null && !"0".equals(String.valueOf(errorCode))) {
            throw new ThirdPartyMessageException("企业微信消息发送失败，错误码：" + errorCode);
        }
    }

    /**
     * 拼装机器人文本内容。
     *
     * @param envelope 消息信封
     * @return 消息文本
     */
    private String buildText(MessageEnvelope envelope) {
        String content = envelope.getContent() == null ? "" : envelope.getContent();
        if (envelope.getTitle() == null || envelope.getTitle().isBlank()) {
            return content;
        }
        return envelope.getTitle() + "\n" + content;
    }

    /**
     * 按消息主题选择 Webhook 地址。
     *
     * @param topic 消息主题
     * @return Webhook 地址
     */
    private String selectWebhook(String topic) {
        if (topic != null && properties.getWebhookUrls().containsKey(topic)) {
            return properties.getWebhookUrls().get(topic);
        }
        return properties.getDefaultWebhookUrl();
    }
}
