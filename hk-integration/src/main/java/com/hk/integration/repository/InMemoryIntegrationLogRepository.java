package com.hk.integration.repository;

import com.hk.integration.model.IntegrationLogRecord;
import com.hk.integration.spi.IntegrationLogRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 内存第三方接口日志仓储。
 *
 * @author hk
 * @date 2026-07-27 00:00:00
 */
public class InMemoryIntegrationLogRepository implements IntegrationLogRepository {
    /**
     * 日志记录列表。
     */
    private final List<IntegrationLogRecord> records = Collections.synchronizedList(new ArrayList<>());

    @Override
    public void save(IntegrationLogRecord record) {
        records.add(record);
    }

    /**
     * 查询内存日志记录。
     *
     * @return 日志记录列表
     */
    public List<IntegrationLogRecord> findAll() {
        return List.copyOf(records);
    }
}
