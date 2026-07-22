package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysRoleDept;
import com.hk.system.domain.dto.SysRoleDeptDTO;
import com.hk.system.domain.vo.SysRoleDeptVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface SysRoleDeptConvert extends BaseConvert<SysRoleDept, SysRoleDeptDTO, SysRoleDeptVO> {
}
