package com.hk.common.message.core.persistence.model;

/**
 * 消息发件箱查询条件。
 *
 * @author hk
 * @date 2026-09-02 00:00:00
 */
public class MessageOutboxQuery {

    /**
     * 消息标识。
     */
    private String messageId;

    /**
     * 业务类型。
     */
    private String businessType;

    /**
     * 消息主题。
     */
    private String topic;

    /**
     * 消息通道。
     */
    private String channel;

    /**
     * 发送状态。
     */
    private String status;

    /**
     * 获取消息标识。
     *
     * @return 消息标识
     */
    public String getMessageId() {
        return messageId;
    }

    /**
     * 设置消息标识。
     *
     * @param messageId 消息标识
     */
    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    /**
     * 获取业务类型。
     *
     * @return 业务类型
     */
    public String getBusinessType() {
        return businessType;
    }

    /**
     * 设置业务类型。
     *
     * @param businessType 业务类型
     */
    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    /**
     * 获取消息主题。
     *
     * @return 消息主题
     */
    public String getTopic() {
        return topic;
    }

    /**
     * 设置消息主题。
     *
     * @param topic 消息主题
     */
    public void setTopic(String topic) {
        this.topic = topic;
    }

    /**
     * 获取消息通道。
     *
     * @return 消息通道
     */
    public String getChannel() {
        return channel;
    }

    /**
     * 设置消息通道。
     *
     * @param channel 消息通道
     */
    public void setChannel(String channel) {
        this.channel = channel;
    }

    /**
     * 获取发送状态。
     *
     * @return 发送状态
     */
    public String getStatus() {
        return status;
    }

    /**
     * 设置发送状态。
     *
     * @param status 发送状态
     */
    public void setStatus(String status) {
        this.status = status;
    }
}
