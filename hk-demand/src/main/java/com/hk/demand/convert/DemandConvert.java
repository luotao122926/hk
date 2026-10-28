package com.hk.demand.convert;

import com.hk.demand.domain.Demand;
import com.hk.demand.domain.dto.DemandDTO;
import com.hk.demand.domain.vo.DemandVO;
import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 其他需求模型转换器。
 *
 * @author hk
 * @date 2026-10-28 15:00:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface DemandConvert extends BaseConvert<Demand, DemandDTO, DemandVO> {
}
