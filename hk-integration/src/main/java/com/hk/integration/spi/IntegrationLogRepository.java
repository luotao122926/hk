package com.hk.integration.spi;

import com.hk.integration.model.IntegrationLogRecord;

/**
 * 第三方接口日志仓储。
 *
 * @author hk
 * @date 2026-07-27 00:00:00
 */
public interface IntegrationLogRepository {
    /**
     * 保存第三方接口日志。
     *
     * @param record 第三方接口日志记录
     */
    void save(IntegrationLogRecord record);
}
