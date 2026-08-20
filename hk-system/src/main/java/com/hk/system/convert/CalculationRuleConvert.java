package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.CalculationRule;
import com.hk.system.domain.dto.CalculationRuleDTO;
import com.hk.system.domain.vo.CalculationRuleVO;
import org.mapstruct.Mapper;

/**
 * 计算规则模型转换器。
 *
 * @author hk
 * @date 2026-08-19 14:00:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface CalculationRuleConvert extends BaseConvert<CalculationRule, CalculationRuleDTO, CalculationRuleVO> {
}
