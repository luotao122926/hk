package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysColumn;
import com.hk.system.domain.dto.SysColumnDTO;
import com.hk.system.domain.vo.SysColumnVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface SysColumnConvert extends BaseConvert<SysColumn, SysColumnDTO, SysColumnVO> {
}
