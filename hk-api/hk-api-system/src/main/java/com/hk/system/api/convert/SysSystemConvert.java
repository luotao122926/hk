package com.hk.system.api.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.api.domain.SysSystem;
import com.hk.system.api.domain.dto.SysSystemDTO;
import com.hk.system.api.domain.vo.SysSystemVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface SysSystemConvert extends BaseConvert<SysSystem, SysSystemDTO, SysSystemVO> {
}
