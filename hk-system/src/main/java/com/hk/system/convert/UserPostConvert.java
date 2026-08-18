package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.UserPost;
import com.hk.system.domain.dto.UserPostDTO;
import com.hk.system.domain.vo.UserPostVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface UserPostConvert extends BaseConvert<UserPost, UserPostDTO, UserPostVO> {
}
