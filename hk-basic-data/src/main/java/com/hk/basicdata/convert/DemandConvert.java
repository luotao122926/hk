package com.hk.basicdata.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.basicdata.domain.Demand;
import com.hk.basicdata.domain.dto.DemandDTO;
import com.hk.basicdata.domain.vo.DemandVO;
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
