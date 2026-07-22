package com.hk.system.api.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.api.domain.SysDept;
import com.hk.system.api.domain.dto.SysDeptDTO;
import com.hk.system.api.domain.vo.SysDeptVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface SysDeptConvert extends BaseConvert<SysDept, SysDeptDTO, SysDeptVO> {
}
