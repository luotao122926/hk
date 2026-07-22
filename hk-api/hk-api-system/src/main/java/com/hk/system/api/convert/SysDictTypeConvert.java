package com.hk.system.api.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.api.domain.SysDictType;
import com.hk.system.api.domain.dto.SysDictTypeDTO;
import com.hk.system.api.domain.vo.SysDictTypeVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface SysDictTypeConvert extends BaseConvert<SysDictType, SysDictTypeDTO, SysDictTypeVO> {
}
