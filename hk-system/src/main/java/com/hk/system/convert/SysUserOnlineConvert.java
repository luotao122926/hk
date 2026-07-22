package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysUserOnline;
import com.hk.system.domain.dto.SysUserOnlineDTO;
import com.hk.system.domain.vo.SysUserOnlineVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface SysUserOnlineConvert extends BaseConvert<SysUserOnline, SysUserOnlineDTO, SysUserOnlineVO> {
}
