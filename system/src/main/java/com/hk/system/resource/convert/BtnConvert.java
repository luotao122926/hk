package com.hk.system.resource.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.system.resource.domain.Btn;
import com.hk.system.resource.domain.dto.BtnDTO;
import com.hk.system.resource.domain.vo.BtnVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface BtnConvert extends BaseConvert<Btn, BtnDTO, BtnVO> {
}
