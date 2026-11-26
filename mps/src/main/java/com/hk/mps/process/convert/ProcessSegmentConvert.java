package com.hk.mps.process.convert;

import com.hk.mps.process.domain.ProcessSegment;
import com.hk.mps.process.domain.dto.ProcessSegmentDTO;
import com.hk.mps.process.domain.vo.ProcessSegmentVO;
import com.hk.mps.process.domain.excel.ProcessSegmentExcel;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 工艺段请求、响应和导入导出模型转换。
 *
 * @author hk
 * @date 2026-11-25 17:18:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface ProcessSegmentConvert extends BaseConvert<ProcessSegment, ProcessSegmentDTO, ProcessSegmentVO> {

    /**
     * 将导入行转换为持久化实体。
     *
     * @param source 导入行
     * @return 工艺段实体
     */
    ProcessSegment fromExcel(ProcessSegmentExcel source);

    /**
     * 将持久化实体转换为导出行。
     *
     * @param source 工艺段实体
     * @return 导出行
     */
    ProcessSegmentExcel toExcel(ProcessSegment source);
}
