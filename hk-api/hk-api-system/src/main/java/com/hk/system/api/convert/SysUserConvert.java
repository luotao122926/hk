package com.hk.system.api.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.api.domain.SysUser;
import com.hk.system.api.domain.dto.SysUserDTO;
import com.hk.system.api.domain.vo.SysUserVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface SysUserConvert extends BaseConvert<SysUser, SysUserDTO, SysUserVO> {
}
