package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysBtn;
import com.hk.system.domain.dto.SysBtnDTO;
import com.hk.system.domain.vo.SysBtnVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface SysBtnConvert extends BaseConvert<SysBtn, SysBtnDTO, SysBtnVO> {
}
