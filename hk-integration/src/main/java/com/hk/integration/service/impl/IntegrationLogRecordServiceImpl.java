package com.hk.integration.service.impl;


import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.integration.domain.IntegrationLogRecord;
import com.hk.integration.domain.dto.IntegrationLogRecordDTO;
import com.hk.integration.domain.vo.IntegrationLogRecordVO;
import com.hk.integration.mapper.IntegrationLogRecordMapper;
import com.hk.integration.service.IntegrationLogRecordService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 第三方接口访问日志服务实现。
 *
 * @author hk
 * @date 2026-08-04 09:41:34
 */
@Service
public class IntegrationLogRecordServiceImpl
        extends BaseServiceImpl<IntegrationLogRecordMapper, IntegrationLogRecord, IntegrationLogRecordVO>
        implements IntegrationLogRecordService {


    /**
     * 根据查询条件查询第三方接口访问日志列表。
     *
     * @param query 查询条件
     * @return 第三方接口访问日志列表
     */
    @Override
    public List<IntegrationLogRecord> selectIntegrationLogRecordList(IntegrationLogRecordDTO query) {
        return getBaseMapper().selectIntegrationLogRecordList(query);
    }

    /**
     * 保存第三方接口访问日志。
     *
     * @param record 第三方接口日志记录
     * @return 是否保存成功
     */
    @Override
    public boolean save(IntegrationLogRecord record) {
        if (record.getCreateTime() == null) {
            record.setCreateTime(LocalDateTime.now());
        }
        return super.save(record);
    }

}

