package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysUserRole;
import com.hk.system.domain.dto.SysUserRoleDTO;
import com.hk.system.domain.vo.SysUserRoleVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface SysUserRoleConvert extends BaseConvert<SysUserRole, SysUserRoleDTO, SysUserRoleVO> {
}
