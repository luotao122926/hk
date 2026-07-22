package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysPageBtn;
import com.hk.system.domain.dto.SysPageBtnDTO;
import com.hk.system.domain.vo.SysPageBtnVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface SysPageBtnConvert extends BaseConvert<SysPageBtn, SysPageBtnDTO, SysPageBtnVO> {
}
