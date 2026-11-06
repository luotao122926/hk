package com.hk.system.user.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.user.domain.UserRole;
import com.hk.system.user.domain.dto.UserRoleDTO;
import com.hk.system.user.domain.vo.UserRoleVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface UserRoleConvert extends BaseConvert<UserRole, UserRoleDTO, UserRoleVO> {
}
