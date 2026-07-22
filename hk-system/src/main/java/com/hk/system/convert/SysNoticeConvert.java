package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysNotice;
import com.hk.system.domain.dto.SysNoticeDTO;
import com.hk.system.domain.vo.SysNoticeVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface SysNoticeConvert extends BaseConvert<SysNotice, SysNoticeDTO, SysNoticeVO> {
}
