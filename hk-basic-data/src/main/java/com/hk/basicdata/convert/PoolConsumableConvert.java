package com.hk.basicdata.convert;

import com.hk.basicdata.domain.PoolConsumable;
import com.hk.basicdata.domain.dto.PoolConsumableDTO;
import com.hk.basicdata.domain.vo.PoolConsumableVO;
import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 资源池耗材消耗模型转换器。
 *
 * @author hk
 * @date 2026-10-30 18:00:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface PoolConsumableConvert extends BaseConvert<PoolConsumable, PoolConsumableDTO, PoolConsumableVO> {
}
