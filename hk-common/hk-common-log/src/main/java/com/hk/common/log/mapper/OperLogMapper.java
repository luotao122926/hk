package com.hk.common.log.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.common.log.domain.OperLog;
import com.hk.common.log.domain.dto.OperLogDTO;
import com.hk.common.log.domain.vo.OperLogVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 操作日志数据访问接口。
 *
 * @author hk
 * @date 2026-08-31 11:30:00
 */
@Mapper
public interface OperLogMapper extends BatchMapper<OperLog> {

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
