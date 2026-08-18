package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.NoticeRead;
import com.hk.system.domain.dto.NoticeReadDTO;
import com.hk.system.domain.vo.NoticeReadVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface NoticeReadConvert extends BaseConvert<NoticeRead, NoticeReadDTO, NoticeReadVO> {
}
