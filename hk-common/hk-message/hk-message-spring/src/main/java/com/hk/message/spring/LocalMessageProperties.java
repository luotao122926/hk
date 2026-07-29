package com.hk.message.spring;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 本地消息通道线程池配置。
 *
 * @author hk
 * @date 2026-07-28 16:59:10
 */
@ConfigurationProperties(prefix = "hk.message.local")
public class LocalMessageProperties {
    /**
     * 本地消息消费核心线程数。
     */
    private int corePoolSize = 2;

    /**
     * 本地消息消费最大线程数。
     */
    private int maxPoolSize = 4;

    /**
     * 本地消息等待队列容量。
     */
    private int queueCapacity = 1000;

    /**
     * 获取本地消息消费核心线程数。
     *
     * @return 核心线程数
     */
    public int getCorePoolSize() {
        return corePoolSize;
    }

    /**
     * 设置本地消息消费核心线程数。
     *
     * @param corePoolSize 核心线程数
     */
    public void setCorePoolSize(int corePoolSize) {
        this.corePoolSize = corePoolSize;
    }

    /**
     * 获取本地消息消费最大线程数。
     *
     * @return 最大线程数
     */
    public int getMaxPoolSize() {
        return maxPoolSize;
    }

    /**
     * 设置本地消息消费最大线程数。
     *
     * @param maxPoolSize 最大线程数
     */
    public void setMaxPoolSize(int maxPoolSize) {
        this.maxPoolSize = maxPoolSize;
    }

    /**
     * 获取本地消息等待队列容量。
     *
     * @return 等待队列容量
     */
    public int getQueueCapacity() {
        return queueCapacity;
    }

    /**
     * 设置本地消息等待队列容量。
     *
     * @param queueCapacity 等待队列容量
     */
    public void setQueueCapacity(int queueCapacity) {
        this.queueCapacity = queueCapacity;
    }
}
