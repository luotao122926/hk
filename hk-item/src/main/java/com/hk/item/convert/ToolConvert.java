package com.hk.item.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.item.domain.Tool;
import com.hk.item.domain.dto.ToolDTO;
import com.hk.item.domain.vo.ToolVO;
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
