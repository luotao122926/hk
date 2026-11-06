package com.hk.workflow.config;

import com.hk.workflow.constant.WorkflowPersistenceConstants;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 工作流 Outbox 投递配置。
 *
 * @author hk
 * @date 2026-10-13 15:18:19
 */
@Component
@ConfigurationProperties(prefix = "hk.workflow.outbox")
@Getter
@Setter
public class WorkflowOutboxProperties {

    /**
     * 最大重试次数。
     */
    private int maxRetries = WorkflowPersistenceConstants.DEFAULT_MAX_RETRIES;

    /**
     * 是否启用 Outbox 重试功能。
     */
    private boolean enabledRetry = true;
}
