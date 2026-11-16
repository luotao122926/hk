package com.hk.system.user.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.system.user.domain.UserPost;
import com.hk.system.user.domain.dto.UserPostDTO;
import com.hk.system.user.domain.vo.UserPostVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface UserPostConvert extends BaseConvert<UserPost, UserPostDTO, UserPostVO> {
}
