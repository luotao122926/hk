package com.hk.basicdata.calendar.convert;

import com.hk.basicdata.calendar.domain.ExceptionCalendar;
import com.hk.basicdata.calendar.domain.dto.ExceptionCalendarDTO;
import com.hk.basicdata.calendar.domain.vo.ExceptionCalendarVO;
import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 异常日历模型转换器。
 *
 * @author hk
 * @date 2026-10-30 15:00:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface ExceptionCalendarConvert extends BaseConvert<ExceptionCalendar, ExceptionCalendarDTO, ExceptionCalendarVO> {
}
