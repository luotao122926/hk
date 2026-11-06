package com.hk.system.resource.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.resource.domain.MenuPage;
import com.hk.system.resource.domain.dto.MenuPageDTO;
import com.hk.system.resource.domain.vo.MenuPageVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface MenuPageConvert extends BaseConvert<MenuPage, MenuPageDTO, MenuPageVO> {
}
