package com.hk.integration.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hk.integration.mapper.IntegrationLogRecordMapper;
import com.hk.integration.model.IntegrationLogRecord;
import com.hk.integration.service.IntegrationLogRecordService;

import java.time.LocalDateTime;

/**
 * 第三方接口访问日志服务实现。
 *
 * @author hk
 * @date 2026-08-04 09:41:34
 */
public class IntegrationLogRecordServiceImpl
        extends ServiceImpl<IntegrationLogRecordMapper, IntegrationLogRecord>
        implements IntegrationLogRecordService {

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
