package com.hk.basicdata.planning.convert;

import com.hk.basicdata.planning.domain.PlanLocation;
import com.hk.basicdata.planning.domain.dto.PlanLocationDTO;
import com.hk.basicdata.planning.domain.vo.PlanLocationVO;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 计划地点模型转换器。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface PlanLocationConvert extends BaseConvert<PlanLocation, PlanLocationDTO, PlanLocationVO> {
}

