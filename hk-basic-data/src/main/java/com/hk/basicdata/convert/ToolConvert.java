package com.hk.basicdata.convert;

import com.hk.basicdata.domain.Tool;
import com.hk.basicdata.domain.dto.ToolDTO;
import com.hk.basicdata.domain.vo.ToolVO;
import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 工具信息模型转换器。
 *
 * @author hk
 * @date 2026-08-19 11:40:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface ToolConvert extends BaseConvert<Tool, ToolDTO, ToolVO> {
}
