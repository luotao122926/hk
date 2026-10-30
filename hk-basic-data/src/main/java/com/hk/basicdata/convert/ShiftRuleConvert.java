package com.hk.basicdata.convert;

import com.hk.basicdata.domain.ShiftRule;
import com.hk.basicdata.domain.dto.ShiftRuleDTO;
import com.hk.basicdata.domain.vo.ShiftRuleVO;
import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 班次规则模型转换器。
 *
 * @author hk
 * @date 2026-10-30 15:00:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface ShiftRuleConvert extends BaseConvert<ShiftRule, ShiftRuleDTO, ShiftRuleVO> {
}
