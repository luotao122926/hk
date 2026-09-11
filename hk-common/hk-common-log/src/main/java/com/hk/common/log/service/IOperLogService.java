package com.hk.common.log.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.common.log.domain.OperLog;
import com.hk.common.log.domain.dto.OperLogDTO;
import com.hk.common.log.domain.vo.OperLogVO;

import java.util.List;

/**
 * 操作日志业务服务。
 *
 * @author hk
 * @date 2026-09-02 00:00:00
 */
public interface IOperLogService extends IService<OperLog> {

    /**
     * 按条件查询操作日志。
     *
     * @param query 查询条件
     * @return 操作日志列表
     */
    List<OperLogVO> selectOperLogList(OperLogDTO query);

    /**
     * 清空操作日志。
     */
    void cleanOperLog();
}
