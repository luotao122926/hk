package com.hk.common.message.channel.mail;

import com.hk.common.message.core.model.MessageEnvelope;
import org.springframework.beans.factory.ObjectProvider;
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
public class DefaultMailMessageClient implements MailMessageClient {
    /**
     * 邮件发送器提供器。
     */
    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    /**
     * 创建默认邮件发送客户端。
     *
     * @param mailSenderProvider 邮件发送器提供器
     */
    public DefaultMailMessageClient(ObjectProvider<JavaMailSender> mailSenderProvider) {
        this.mailSenderProvider = mailSenderProvider;
    }

    /**
     * 发送邮件消息。
     *
     * @param envelope 消息信封
     */
    @Override
    public void send(MessageEnvelope envelope) {
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null) {
            throw new IllegalStateException("未配置邮件发送器，无法发送邮件消息");
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(envelope.getReceivers().toArray(String[]::new));
        message.setSubject(envelope.getTitle());
        message.setText(envelope.getContent());
        mailSender.send(message);
    }
}
