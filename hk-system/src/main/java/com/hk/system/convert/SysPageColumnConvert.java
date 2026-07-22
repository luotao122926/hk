package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysPageColumn;
import com.hk.system.domain.dto.SysPageColumnDTO;
import com.hk.system.domain.vo.SysPageColumnVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface SysPageColumnConvert extends BaseConvert<SysPageColumn, SysPageColumnDTO, SysPageColumnVO> {
}
