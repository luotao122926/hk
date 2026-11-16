package com.hk.system.organization.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.system.organization.domain.Post;
import com.hk.system.organization.domain.dto.PostDTO;
import com.hk.system.organization.domain.vo.PostVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface PostConvert extends BaseConvert<Post, PostDTO, PostVO> {
}
