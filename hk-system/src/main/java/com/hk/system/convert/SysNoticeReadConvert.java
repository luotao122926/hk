package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysNoticeRead;
import com.hk.system.domain.dto.SysNoticeReadDTO;
import com.hk.system.domain.vo.SysNoticeReadVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface SysNoticeReadConvert extends BaseConvert<SysNoticeRead, SysNoticeReadDTO, SysNoticeReadVO> {
}
