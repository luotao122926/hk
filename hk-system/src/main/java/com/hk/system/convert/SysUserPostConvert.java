package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysUserPost;
import com.hk.system.domain.dto.SysUserPostDTO;
import com.hk.system.domain.vo.SysUserPostVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface SysUserPostConvert extends BaseConvert<SysUserPost, SysUserPostDTO, SysUserPostVO> {
}
