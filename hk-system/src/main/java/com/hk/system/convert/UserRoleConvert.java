package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.UserRole;
import com.hk.system.domain.dto.UserRoleDTO;
import com.hk.system.domain.vo.UserRoleVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface UserRoleConvert extends BaseConvert<UserRole, UserRoleDTO, UserRoleVO> {
}
