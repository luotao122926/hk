package com.hk.system.api.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.api.domain.DictData;
import com.hk.system.api.domain.dto.DictDataDTO;
import com.hk.system.api.domain.vo.DictDataVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface DictDataConvert extends BaseConvert<DictData, DictDataDTO, DictDataVO> {
}
