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
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

import static com.hk.message.channel.constant.MessageChannelConstants.FEISHU_PROPERTY_PREFIX;
import static com.hk.message.channel.constant.MessageChannelConstants.FEISHU_SEND_TYPE;
import static com.hk.message.channel.constant.MessageChannelConstants.PROPERTY_ENABLED;
import static com.hk.message.channel.constant.MessageChannelConstants.PROPERTY_TRUE;

/**
 * 飞书自定义机器人消息客户端。
 *
 * @author hk
 * @date 2026-07-24 14:00:00
 */
@Component
@ConditionalOnClass(RestClient.class)
@ConditionalOnMissingBean(FeishuWebhookMessageClient.class)
@ConditionalOnProperty(
        prefix = FEISHU_PROPERTY_PREFIX,
        name = PROPERTY_ENABLED,
        havingValue = PROPERTY_TRUE
)
public class FeishuWebhookMessageClient implements ThirdPartyMessageClient {
    /**
     * HTTP 客户端。
     */
    private final RestClient restClient;

    /**
     * 飞书机器人配置。
     */
    private final ThirdPartyMessageProperties.Feishu properties;

    /**
     * 创建飞书机器人客户端。
     *
     * @param restClient HTTP 客户端
     * @param properties 飞书配置
     */
    public FeishuWebhookMessageClient(
            ThirdPartyMessageProperties properties) {
        this.restClient = RestClient.create();
        this.properties = properties.getFeishu();
    }

    /**
     * 获取飞书发送类型。
     *
     * @return 飞书发送类型
     */
    @Override
    public String getSendType() {
        return FEISHU_SEND_TYPE;
    }

    /**
     * 发送飞书机器人消息。
     *
     * @param envelope 消息信封
     */
    @Override
    public void send(MessageEnvelope envelope) {
        String webhookUrl = selectValue(
                properties.getWebhookUrls(),
                envelope.getTopic(),
                properties.getDefaultWebhookUrl()
        );
        if (webhookUrl == null || webhookUrl.isBlank()) {
            throw new ThirdPartyMessageException("未配置飞书机器人 Webhook 地址");
        }
        Map<String, Object> body = new LinkedHashMap<>();
        String secret = selectValue(
                properties.getSecrets(),
                envelope.getTopic(),
                properties.getDefaultSecret()
        );
        if (secret != null && !secret.isBlank()) {
            long timestamp = System.currentTimeMillis() / 1000;
            body.put("timestamp", String.valueOf(timestamp));
            body.put("sign", createSign(timestamp, secret));
        }
        body.put("msg_type", "text");
        body.put("content", Map.of("text", buildText(envelope)));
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
            throw new ThirdPartyMessageException("飞书消息发送失败", exception);
        }
    }

    /**
     * 生成飞书机器人签名。
     *
     * @param timestamp 秒级时间戳
     * @param secret 签名密钥
     * @return Base64 签名
     */
    private String createSign(long timestamp, String secret) {
        try {
            String stringToSign = timestamp + "\n" + secret;
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(stringToSign.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return Base64.getEncoder().encodeToString(mac.doFinal(new byte[0]));
        } catch (Exception exception) {
            throw new ThirdPartyMessageException("飞书机器人签名生成失败", exception);
        }
    }

    /**
     * 检查飞书返回结果。
     *
     * @param response 飞书返回内容
     */
    private void validateResponse(Map<?, ?> response) {
        if (response == null) {
            throw new ThirdPartyMessageException("飞书未返回发送结果");
        }
        Object code = response.containsKey("code") ? response.get("code") : response.get("StatusCode");
        if (code != null && !"0".equals(String.valueOf(code))) {
            throw new ThirdPartyMessageException("飞书消息发送失败，错误码：" + code);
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
