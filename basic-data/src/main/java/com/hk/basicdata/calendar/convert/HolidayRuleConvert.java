package com.hk.basicdata.calendar.convert;

import com.hk.basicdata.calendar.domain.HolidayRule;
import com.hk.basicdata.calendar.domain.dto.HolidayRuleDTO;
import com.hk.basicdata.calendar.domain.excel.HolidayRuleExcel;
import com.hk.basicdata.calendar.domain.vo.HolidayRuleVO;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 假日规则模型转换器。
 *
 * @author hk
 * @date 2026-11-11 15:27:37
 */
@Mapper(config = BaseMapperStruct.class)
public interface HolidayRuleConvert extends BaseConvert<HolidayRule, HolidayRuleDTO, HolidayRuleVO> {

    /**
     * 将导入行转换为持久化对象，对象关联在批次校验中解析。
     *
     * @param source 导入行
     * @return 持久化对象
     */
    HolidayRule fromExcel(HolidayRuleExcel source);

    /**
     * 将持久化对象转换为导出行。
     *
     * @param source 持久化对象
     * @return 导出行
     */
    HolidayRuleExcel toExcel(HolidayRule source);
}
