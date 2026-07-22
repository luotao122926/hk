package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysMenuPage;
import com.hk.system.domain.dto.SysMenuPageDTO;
import com.hk.system.domain.vo.SysMenuPageVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface SysMenuPageConvert extends BaseConvert<SysMenuPage, SysMenuPageDTO, SysMenuPageVO> {
}
