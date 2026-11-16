package com.hk.basicdata.planning.convert;

import com.hk.basicdata.planning.domain.PlanParameter;
import com.hk.basicdata.planning.domain.dto.PlanParameterDTO;
import com.hk.basicdata.planning.domain.vo.PlanParameterVO;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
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

