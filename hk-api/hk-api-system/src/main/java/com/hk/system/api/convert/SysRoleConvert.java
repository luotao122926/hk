package com.hk.system.api.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.api.domain.SysRole;
import com.hk.system.api.domain.dto.SysRoleDTO;
import com.hk.system.api.domain.vo.SysRoleVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface SysRoleConvert extends BaseConvert<SysRole, SysRoleDTO, SysRoleVO> {
}
