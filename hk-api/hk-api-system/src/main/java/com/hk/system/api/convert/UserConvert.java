package com.hk.system.api.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.api.domain.User;
import com.hk.system.api.domain.dto.UserDTO;
import com.hk.system.api.domain.vo.UserVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface UserConvert extends BaseConvert<User, UserDTO, UserVO> {
}
