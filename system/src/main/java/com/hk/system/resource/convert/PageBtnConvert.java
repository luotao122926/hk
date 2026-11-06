package com.hk.system.resource.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.resource.domain.PageBtn;
import com.hk.system.resource.domain.dto.PageBtnDTO;
import com.hk.system.resource.domain.vo.PageBtnVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface PageBtnConvert extends BaseConvert<PageBtn, PageBtnDTO, PageBtnVO> {
}
