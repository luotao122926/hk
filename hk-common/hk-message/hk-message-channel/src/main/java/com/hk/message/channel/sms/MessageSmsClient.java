package com.hk.message.channel.sms;

/**
 * 短信供应商客户端扩展接口。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
public interface MessageSmsClient {
    /**
     * 发送短信。
     *
     * @param receiver 手机号码
     * @param title 短信标题
     * @param content 短信内容
     */
    void send(String receiver, String title, String content);
}
