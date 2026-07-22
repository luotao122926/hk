package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysPage;
import com.hk.system.domain.dto.SysPageDTO;
import com.hk.system.domain.vo.SysPageVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface SysPageConvert extends BaseConvert<SysPage, SysPageDTO, SysPageVO> {
}
