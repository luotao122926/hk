package com.hk.system.api.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.api.domain.Role;
import com.hk.system.api.domain.dto.RoleDTO;
import com.hk.system.api.domain.vo.RoleVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface RoleConvert extends BaseConvert<Role, RoleDTO, RoleVO> {
}
