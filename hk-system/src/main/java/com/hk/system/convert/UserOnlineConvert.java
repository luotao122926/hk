package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.UserOnline;
import com.hk.system.domain.dto.UserOnlineDTO;
import com.hk.system.domain.vo.UserOnlineVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface UserOnlineConvert extends BaseConvert<UserOnline, UserOnlineDTO, UserOnlineVO> {
}
