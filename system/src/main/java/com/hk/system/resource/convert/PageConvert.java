package com.hk.system.resource.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.system.resource.domain.Page;
import com.hk.system.resource.domain.dto.PageDTO;
import com.hk.system.resource.domain.vo.PageVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface PageConvert extends BaseConvert<Page, PageDTO, PageVO> {
}
