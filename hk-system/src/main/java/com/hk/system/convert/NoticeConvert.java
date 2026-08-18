package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.Notice;
import com.hk.system.domain.dto.NoticeDTO;
import com.hk.system.domain.vo.NoticeVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface NoticeConvert extends BaseConvert<Notice, NoticeDTO, NoticeVO> {
}
