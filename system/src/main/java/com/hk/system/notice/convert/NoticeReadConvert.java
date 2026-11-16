package com.hk.system.notice.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.system.notice.domain.NoticeRead;
import com.hk.system.notice.domain.dto.NoticeReadDTO;
import com.hk.system.notice.domain.vo.NoticeReadVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface NoticeReadConvert extends BaseConvert<NoticeRead, NoticeReadDTO, NoticeReadVO> {
}
