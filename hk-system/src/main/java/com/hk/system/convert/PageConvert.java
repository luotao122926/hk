package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.Page;
import com.hk.system.domain.dto.PageDTO;
import com.hk.system.domain.vo.PageVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface PageConvert extends BaseConvert<Page, PageDTO, PageVO> {
}
