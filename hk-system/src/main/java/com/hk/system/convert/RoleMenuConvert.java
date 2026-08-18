package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.RoleMenu;
import com.hk.system.domain.dto.RoleMenuDTO;
import com.hk.system.domain.vo.RoleMenuVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface RoleMenuConvert extends BaseConvert<RoleMenu, RoleMenuDTO, RoleMenuVO> {
}
