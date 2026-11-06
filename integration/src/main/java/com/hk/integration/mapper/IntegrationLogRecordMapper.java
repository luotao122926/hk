package com.hk.integration.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.integration.domain.IntegrationLogRecord;
import com.hk.integration.domain.dto.IntegrationLogRecordDTO;

import java.util.List;

/**
 * 第三方接口访问日志数据层。
 *
 * @author hk
 * @date 2026-08-04 09:41:34
 */
public interface IntegrationLogRecordMapper extends BatchMapper<IntegrationLogRecord> {

    /**
     * 根据查询条件查询第三方接口访问日志列表。
     *
     * @param query 查询条件
     * @return 第三方接口访问日志列表
     */
    List<IntegrationLogRecord> selectIntegrationLogRecordList(IntegrationLogRecordDTO query);
}
