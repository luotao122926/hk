package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysConfig;
import com.hk.system.domain.dto.SysConfigDTO;
import com.hk.system.domain.vo.SysConfigVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface SysConfigConvert extends BaseConvert<SysConfig, SysConfigDTO, SysConfigVO> {
}
