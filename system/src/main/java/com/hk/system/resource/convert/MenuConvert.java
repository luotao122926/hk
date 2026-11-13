package com.hk.system.resource.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.system.resource.domain.Menu;
import com.hk.system.resource.domain.dto.MenuDTO;
import com.hk.system.resource.domain.vo.MenuVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface MenuConvert extends BaseConvert<Menu, MenuDTO, MenuVO> {
}
