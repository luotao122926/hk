package com.hk.system.api.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.api.domain.System;
import com.hk.system.api.domain.dto.SystemDTO;
import com.hk.system.api.domain.vo.SystemVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface SystemConvert extends BaseConvert<System, SystemDTO, SystemVO> {
}
