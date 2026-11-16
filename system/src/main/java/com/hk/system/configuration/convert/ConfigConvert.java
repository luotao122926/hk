package com.hk.system.configuration.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.system.configuration.domain.Config;
import com.hk.system.configuration.domain.dto.ConfigDTO;
import com.hk.system.configuration.domain.vo.ConfigVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface ConfigConvert extends BaseConvert<Config, ConfigDTO, ConfigVO> {
}
