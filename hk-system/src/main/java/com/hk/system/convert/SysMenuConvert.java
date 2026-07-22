package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysMenu;
import com.hk.system.domain.dto.SysMenuDTO;
import com.hk.system.domain.vo.SysMenuVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface SysMenuConvert extends BaseConvert<SysMenu, SysMenuDTO, SysMenuVO> {
}
