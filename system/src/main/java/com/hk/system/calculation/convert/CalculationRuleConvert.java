package com.hk.system.calculation.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.system.calculation.domain.CalculationRule;
import com.hk.system.calculation.domain.dto.CalculationRuleDTO;
import com.hk.system.calculation.domain.vo.CalculationRuleVO;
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
