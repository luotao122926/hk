package com.hk.basicdata.convert;

import com.hk.basicdata.domain.PlanParameter;
import com.hk.basicdata.domain.dto.PlanParameterDTO;
import com.hk.basicdata.domain.vo.PlanParameterVO;
import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 计划参数对象转换器。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface PlanParameterConvert extends BaseConvert<PlanParameter, PlanParameterDTO, PlanParameterVO> {
}

