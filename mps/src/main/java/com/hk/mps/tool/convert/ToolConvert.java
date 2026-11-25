package com.hk.mps.tool.convert;

import com.hk.mps.tool.domain.Tool;
import com.hk.mps.tool.domain.dto.ToolDTO;
import com.hk.mps.tool.domain.vo.ToolVO;
import com.hk.mps.tool.domain.excel.ToolExcel;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 模具工装请求、响应和导入导出模型转换。
 *
 * @author hk
 * @date 2026-11-24 16:00:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface ToolConvert extends BaseConvert<Tool, ToolDTO, ToolVO> {

    /**
     * 将导入行转换为持久化实体。
     *
     * @param source 导入行
     * @return 模具工装实体
     */
    Tool fromExcel(ToolExcel source);

    /**
     * 将持久化实体转换为导出行。
     *
     * @param source 模具工装实体
     * @return 导出行
     */
    ToolExcel toExcel(Tool source);
}
