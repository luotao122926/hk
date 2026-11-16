package com.hk.basicdata.calendar.convert;

import com.hk.basicdata.calendar.domain.ExceptionCalendar;
import com.hk.basicdata.calendar.domain.dto.ExceptionCalendarDTO;
import com.hk.basicdata.calendar.domain.excel.ExceptionCalendarExcel;
import com.hk.basicdata.calendar.domain.vo.ExceptionCalendarVO;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 异常日历模型转换器。
 *
 * @author hk
 * @date 2026-11-11 09:41:51
 */
@Mapper(config = BaseMapperStruct.class)
public interface ExceptionCalendarConvert extends BaseConvert<ExceptionCalendar, ExceptionCalendarDTO, ExceptionCalendarVO> {
    /**
     * 将导入行转换为持久化对象，对象关联在批次校验中解析。
     *
     * @param source 导入行
     * @return 持久化对象
     */
    ExceptionCalendar fromExcel(ExceptionCalendarExcel source);

    /**
     * 将持久化对象转换为导出行。
     *
     * @param source 持久化对象
     * @return 导出行
     */
    ExceptionCalendarExcel toExcel(ExceptionCalendar source);
}
