package com.hk.basicdata.resource.convert;

import com.hk.basicdata.resource.domain.Tool;
import com.hk.basicdata.resource.domain.dto.ToolDTO;
import com.hk.basicdata.resource.domain.vo.ToolVO;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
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
