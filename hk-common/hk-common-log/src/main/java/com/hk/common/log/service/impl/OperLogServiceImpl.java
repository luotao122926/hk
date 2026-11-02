package com.hk.common.log.service.impl;

import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.log.domain.OperLog;
import com.hk.common.log.domain.dto.OperLogDTO;
import com.hk.common.log.domain.vo.OperLogVO;
import com.hk.common.log.mapper.OperLogMapper;
import com.hk.common.log.service.IOperLogService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 操作日志业务服务实现。
 *
 * @author hk
 * @date 2026-09-02 00:00:00
 */
@Service
public class OperLogServiceImpl extends BaseServiceImpl<OperLogMapper, OperLog, OperLogVO> implements IOperLogService {

    @Resource
    private OperLogMapper operLogMapper;

    /**
     * 按条件查询操作日志。
     *
     * @param query 查询条件
     * @return 操作日志列表
     */
    @Override
    public List<OperLogVO> selectOperLogList(OperLogDTO query) {
        return queryWithDataPermission(OperLogMapper.class, "selectOperLogList",
                () -> operLogMapper.selectOperLogList(query));
    }

    /**
     * 清空操作日志。
     */
    @Override
    public void cleanOperLog() {
        operLogMapper.cleanOperLog();
    }
}
