package com.hk.system.api.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.api.domain.SysDictData;
import com.hk.system.api.domain.dto.SysDictDataDTO;
import com.hk.system.api.domain.vo.SysDictDataVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface SysDictDataConvert extends BaseConvert<SysDictData, SysDictDataDTO, SysDictDataVO> {
}
