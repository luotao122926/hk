package com.hk.basicdata.calendar.convert;

import com.hk.basicdata.calendar.domain.ShiftRule;
import com.hk.basicdata.calendar.domain.dto.ShiftRuleDTO;
import com.hk.basicdata.calendar.domain.vo.ShiftRuleVO;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 班次规则模型转换器。
 *
 * @author hk
 * @date 2026-11-11 10:11:36
 */
@Mapper(config = BaseMapperStruct.class)
public interface ShiftRuleConvert extends BaseConvert<ShiftRule, ShiftRuleDTO, ShiftRuleVO> {
}
