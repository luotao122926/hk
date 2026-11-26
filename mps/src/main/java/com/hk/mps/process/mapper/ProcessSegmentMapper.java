package com.hk.mps.process.mapper;

import com.hk.mps.process.domain.ProcessSegment;
import com.hk.mps.process.domain.dto.ProcessSegmentDTO;
import com.hk.mps.process.domain.vo.ProcessSegmentVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import java.util.List;

/**
 * 工艺段主数据访问接口。
 *
 * @author hk
 * @date 2026-11-25 17:18:00
 */
public interface ProcessSegmentMapper extends BatchMapper<ProcessSegment> {

    /**
     * 按条件查询工艺段。
     *
     * @param query 查询条件
     * @return 工艺段响应列表
     */
    List<ProcessSegmentVO> selectProcessSegmentList(ProcessSegmentDTO query);

    /**
     * 按工艺段编码精确查找工艺段。
     *
     * @param processSegmentCode 工艺段编码
     * @return 匹配工艺段，不存在时为空
     */
    ProcessSegmentVO selectByProcessSegmentCode(String processSegmentCode);
}
