package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.CalculationRuleInput;
import com.hk.system.domain.dto.CalculationRuleInputDTO;
import com.hk.system.domain.vo.CalculationRuleInputVO;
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
