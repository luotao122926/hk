package com.hk.message.channel.thirdparty;

import com.hk.message.core.model.MessageEnvelope;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.hk.message.channel.constant.MessageChannelConstants.DING_TALK_PROPERTY_PREFIX;
import static com.hk.message.channel.constant.MessageChannelConstants.DING_TALK_SEND_TYPE;
import static com.hk.message.channel.constant.MessageChannelConstants.PROPERTY_ENABLED;
import static com.hk.message.channel.constant.MessageChannelConstants.PROPERTY_TRUE;

/**
 * 钉钉自定义机器人消息客户端。
 *
 * @author hk
 * @date 2026-07-24 14:00:00
 */
@Component
@ConditionalOnClass(RestClient.class)
@ConditionalOnMissingBean(DingTalkWebhookMessageClient.class)
@ConditionalOnProperty(
        prefix = DING_TALK_PROPERTY_PREFIX,
        name = PROPERTY_ENABLED,
        havingValue = PROPERTY_TRUE
)
public class DingTalkWebhookMessageClient implements ThirdPartyMessageClient {
    /**
     * HTTP 客户端。
     */
    private final RestClient restClient;

    /**
     * 钉钉机器人配置。
     */
    private final ThirdPartyMessageProperties.DingTalk properties;

    /**
     * 创建钉钉机器人客户端。
     *
     * @param properties 钉钉配置
     */
    public DingTalkWebhookMessageClient(
            ThirdPartyMessageProperties properties) {
        this.restClient = RestClient.create();
        this.properties = properties.getDingTalk();
    }

    /**
     * 获取钉钉发送类型。
     *
     * @return 钉钉发送类型
     */
    @Override
    public String getSendType() {
        return DING_TALK_SEND_TYPE;
    }

    /**
     * 发送钉钉机器人消息。
     *
     * @param envelope 消息信封
     */
    @Override
    public void send(MessageEnvelope envelope) {
        String webhookUrl = selectValue(properties.getWebhookUrls(), envelope.getTopic(), properties.getDefaultWebhookUrl());
        String secret = selectValue(properties.getSecrets(), envelope.getTopic(), properties.getDefaultSecret());
        if (webhookUrl == null || webhookUrl.isBlank()) {
            throw new ThirdPartyMessageException("未配置钉钉机器人 Webhook 地址");
        }
        if (secret != null && !secret.isBlank()) {
            webhookUrl = signUrl(webhookUrl, secret);
        }
        String content = envelope.getContent() == null ? "" : envelope.getContent();
        Map<String, Object> text = new LinkedHashMap<>();
        text.put("content", envelope.getTitle() == null ? content : envelope.getTitle() + "\n" + content);
        Map<String, Object> at = new LinkedHashMap<>();
        List<String> receivers = envelope.getReceivers() == null ? List.of() : envelope.getReceivers();
        at.put("atMobiles", receivers);
        at.put("isAtAll", receivers.contains("@all"));
        Map<String, Object> body = Map.of("msgtype", "text", "text", text, "at", at);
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
            throw new ThirdPartyMessageException("钉钉消息发送失败", exception);
        }
    }

    /**
     * 生成钉钉机器人签名地址。
     *
     * @param webhookUrl Webhook 地址
     * @param secret 签名密钥
     * @return 带签名参数的地址
     */
    private String signUrl(String webhookUrl, String secret) {
        try {
            long timestamp = System.currentTimeMillis();
            String stringToSign = timestamp + "\n" + secret;
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            String sign = Base64.getEncoder().encodeToString(
                    mac.doFinal(stringToSign.getBytes(StandardCharsets.UTF_8))
            );
            String separator = webhookUrl.contains("?") ? "&" : "?";
            return webhookUrl + separator + "timestamp=" + timestamp
                    + "&sign=" + URLEncoder.encode(sign, StandardCharsets.UTF_8);
        } catch (Exception exception) {
            throw new ThirdPartyMessageException("钉钉机器人签名生成失败", exception);
        }
    }

    /**
     * 检查钉钉返回结果。
     *
     * @param response 钉钉返回内容
     */
    private void validateResponse(Map<?, ?> response) {
        if (response == null || !"0".equals(String.valueOf(response.get("errcode")))) {
            throw new ThirdPartyMessageException("钉钉消息发送失败，错误码："
                    + (response == null ? "空响应" : response.get("errcode")));
        }
    }

    /**
     * 按消息主题选择配置值。
     *
     * @param values 主题配置映射
     * @param topic 消息主题
     * @param defaultValue 默认值
     * @return 选中的配置值
     */
    private String selectValue(Map<String, String> values, String topic, String defaultValue) {
        if (topic != null && values.containsKey(topic)) {
            return values.get(topic);
        }
        return defaultValue;
    }
}
