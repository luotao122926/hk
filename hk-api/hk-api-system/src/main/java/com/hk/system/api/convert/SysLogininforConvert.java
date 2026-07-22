package com.hk.system.api.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.api.domain.SysLogininfor;
import com.hk.system.api.domain.dto.SysLogininforDTO;
import com.hk.system.api.domain.vo.SysLogininforVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface SysLogininforConvert extends BaseConvert<SysLogininfor, SysLogininforDTO, SysLogininforVO> {
}
