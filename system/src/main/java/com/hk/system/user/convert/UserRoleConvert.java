package com.hk.system.user.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.system.user.domain.UserRole;
import com.hk.system.user.domain.dto.UserRoleDTO;
import com.hk.system.user.domain.vo.UserRoleVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface UserRoleConvert extends BaseConvert<UserRole, UserRoleDTO, UserRoleVO> {
}
