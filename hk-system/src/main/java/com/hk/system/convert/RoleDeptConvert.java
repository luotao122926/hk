package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.RoleDept;
import com.hk.system.domain.dto.RoleDeptDTO;
import com.hk.system.domain.vo.RoleDeptVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface RoleDeptConvert extends BaseConvert<RoleDept, RoleDeptDTO, RoleDeptVO> {
}
