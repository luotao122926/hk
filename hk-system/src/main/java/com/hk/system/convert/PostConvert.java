package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.Post;
import com.hk.system.domain.dto.PostDTO;
import com.hk.system.domain.vo.PostVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface PostConvert extends BaseConvert<Post, PostDTO, PostVO> {
}
