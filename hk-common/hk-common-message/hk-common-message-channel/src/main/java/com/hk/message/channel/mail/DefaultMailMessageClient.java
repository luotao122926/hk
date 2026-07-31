package com.hk.message.channel.mail;

import com.hk.message.core.model.MessageEnvelope;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/**
 * 基于 Spring Mail 的默认邮件发送客户端。
 *
 * @author hk
 * @date 2026-07-24 20:30:00
 */
@Component
@ConditionalOnBean(JavaMailSender.class)
@ConditionalOnMissingBean(DefaultMailMessageClient.class)
public class DefaultMailMessageClient implements MailMessageClient {
    /**
     * 邮件发送器。
     */
    private final JavaMailSender mailSender;

    /**
     * 创建默认邮件发送客户端。
     *
     * @param mailSender 邮件发送器
     */
    public DefaultMailMessageClient(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * 发送邮件消息。
     *
     * @param envelope 消息信封
     */
    @Override
    public void send(MessageEnvelope envelope) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(envelope.getReceivers().toArray(String[]::new));
        message.setSubject(envelope.getTitle());
        message.setText(envelope.getContent());
        mailSender.send(message);
    }
}
