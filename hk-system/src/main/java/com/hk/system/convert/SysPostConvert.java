package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysPost;
import com.hk.system.domain.dto.SysPostDTO;
import com.hk.system.domain.vo.SysPostVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface SysPostConvert extends BaseConvert<SysPost, SysPostDTO, SysPostVO> {
}
