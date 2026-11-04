package com.hk.basicdata.calendar.convert;

import com.hk.basicdata.calendar.domain.HolidayRule;
import com.hk.basicdata.calendar.domain.dto.HolidayRuleDTO;
import com.hk.basicdata.calendar.domain.vo.HolidayRuleVO;
import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 假日规则模型转换器。
 *
 * @author hk
 * @date 2026-10-30 15:00:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface HolidayRuleConvert extends BaseConvert<HolidayRule, HolidayRuleDTO, HolidayRuleVO> {
}
