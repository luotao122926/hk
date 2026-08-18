package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.Btn;
import com.hk.system.domain.dto.BtnDTO;
import com.hk.system.domain.vo.BtnVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface BtnConvert extends BaseConvert<Btn, BtnDTO, BtnVO> {
}
