package com.hk.system.notice.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.system.notice.domain.Notice;
import com.hk.system.notice.domain.dto.NoticeDTO;
import com.hk.system.notice.domain.vo.NoticeVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface NoticeConvert extends BaseConvert<Notice, NoticeDTO, NoticeVO> {
}
