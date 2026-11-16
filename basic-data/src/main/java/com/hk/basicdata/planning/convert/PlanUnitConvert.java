package com.hk.basicdata.planning.convert;

import com.hk.basicdata.planning.domain.PlanUnit;
import com.hk.basicdata.planning.domain.dto.PlanUnitDTO;
import com.hk.basicdata.planning.domain.vo.PlanUnitVO;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 计划单元对象转换器。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface PlanUnitConvert extends BaseConvert<PlanUnit, PlanUnitDTO, PlanUnitVO> {
}

