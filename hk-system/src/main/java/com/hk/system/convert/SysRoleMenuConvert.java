package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysRoleMenu;
import com.hk.system.domain.dto.SysRoleMenuDTO;
import com.hk.system.domain.vo.SysRoleMenuVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface SysRoleMenuConvert extends BaseConvert<SysRoleMenu, SysRoleMenuDTO, SysRoleMenuVO> {
}
