package com.hk.workflow.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 工作流 Outbox 投递配置。
 *
 * @author hk
 * @date 2026-09-24 14:30:00
 */
@Component
@ConfigurationProperties(prefix = "hk.workflow.outbox")
@Getter
@Setter
public class WorkflowOutboxProperties {

    /**
     * 最大重试次数。
     */
    private int maxRetries = 8;

    /**
     * 是否启用 Outbox 重试功能。
     */
    private boolean enabledRetry = true;
}
