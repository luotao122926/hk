package com.hk.system.api.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.api.domain.Logininfor;
import com.hk.system.api.domain.dto.LogininforDTO;
import com.hk.system.api.domain.vo.LogininforVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface LogininforConvert extends BaseConvert<Logininfor, LogininforDTO, LogininforVO> {
}
