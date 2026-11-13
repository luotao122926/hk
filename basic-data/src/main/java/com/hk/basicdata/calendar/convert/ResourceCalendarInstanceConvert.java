package com.hk.basicdata.calendar.convert;

import com.hk.basicdata.calendar.domain.ResourceCalendarInstance;
import com.hk.basicdata.calendar.domain.dto.ResourceCalendarInstanceDTO;
import com.hk.basicdata.calendar.domain.excel.ResourceCalendarInstanceExcel;
import com.hk.basicdata.calendar.domain.vo.ResourceCalendarInstanceVO;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 资源日历实例模型转换器。
 *
 * @author hk
 * @date 2026-11-11 09:41:51
 */
@Mapper(config = BaseMapperStruct.class)
public interface ResourceCalendarInstanceConvert extends BaseConvert<ResourceCalendarInstance, ResourceCalendarInstanceDTO, ResourceCalendarInstanceVO> {
    /**
     * 将导入行转换为持久化对象，对象关联在批次校验中解析。
     *
     * @param source 导入行
     * @return 持久化对象
     */
    ResourceCalendarInstance fromExcel(ResourceCalendarInstanceExcel source);

    /**
     * 将持久化对象转换为导出行。
     *
     * @param source 持久化对象
     * @return 导出行
     */
    ResourceCalendarInstanceExcel toExcel(ResourceCalendarInstance source);
}
