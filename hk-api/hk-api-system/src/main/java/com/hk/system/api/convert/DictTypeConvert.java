package com.hk.system.api.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.api.domain.DictType;
import com.hk.system.api.domain.dto.DictTypeDTO;
import com.hk.system.api.domain.vo.DictTypeVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface DictTypeConvert extends BaseConvert<DictType, DictTypeDTO, DictTypeVO> {
}
