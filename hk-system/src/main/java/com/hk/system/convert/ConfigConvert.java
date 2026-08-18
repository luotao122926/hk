package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.Config;
import com.hk.system.domain.dto.ConfigDTO;
import com.hk.system.domain.vo.ConfigVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface ConfigConvert extends BaseConvert<Config, ConfigDTO, ConfigVO> {
}
