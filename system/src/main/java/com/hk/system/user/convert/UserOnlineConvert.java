package com.hk.system.user.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.system.user.domain.UserOnline;
import com.hk.system.user.domain.dto.UserOnlineDTO;
import com.hk.system.user.domain.vo.UserOnlineVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface UserOnlineConvert extends BaseConvert<UserOnline, UserOnlineDTO, UserOnlineVO> {
}
