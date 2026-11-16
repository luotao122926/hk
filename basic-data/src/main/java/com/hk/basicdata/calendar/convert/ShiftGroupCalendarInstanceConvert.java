package com.hk.basicdata.calendar.convert;

import com.hk.basicdata.calendar.domain.ShiftGroupCalendarInstance;
import com.hk.basicdata.calendar.domain.dto.ShiftGroupCalendarInstanceDTO;
import com.hk.basicdata.calendar.domain.excel.ShiftGroupCalendarInstanceExcel;
import com.hk.basicdata.calendar.domain.vo.ShiftGroupCalendarInstanceVO;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 班组日历实例模型转换器。
 *
 * @author hk
 * @date 2026-11-11 09:41:51
 */
@Mapper(config = BaseMapperStruct.class)
public interface ShiftGroupCalendarInstanceConvert extends BaseConvert<ShiftGroupCalendarInstance, ShiftGroupCalendarInstanceDTO, ShiftGroupCalendarInstanceVO> {
    /**
     * 将导入行转换为持久化对象，规则关联在批次校验中解析。
     *
     * @param source 导入行
     * @return 持久化对象
     */
    ShiftGroupCalendarInstance fromExcel(ShiftGroupCalendarInstanceExcel source);

    /**
     * 将持久化对象转换为导出行。
     *
     * @param source 持久化对象
     * @return 导出行
     */
    ShiftGroupCalendarInstanceExcel toExcel(ShiftGroupCalendarInstance source);
}
