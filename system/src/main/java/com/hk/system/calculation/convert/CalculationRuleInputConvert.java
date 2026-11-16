package com.hk.system.calculation.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.system.calculation.domain.CalculationRuleInput;
import com.hk.system.calculation.domain.dto.CalculationRuleInputDTO;
import com.hk.system.calculation.domain.vo.CalculationRuleInputVO;
import org.mapstruct.Mapper;

/**
 * 计算规则输入参数模型转换器。
 *
 * @author hk
 * @date 2026-08-19 15:20:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface CalculationRuleInputConvert
        extends BaseConvert<CalculationRuleInput, CalculationRuleInputDTO, CalculationRuleInputVO> {
}
