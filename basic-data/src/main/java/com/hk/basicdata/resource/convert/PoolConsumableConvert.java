package com.hk.basicdata.resource.convert;

import com.hk.basicdata.resource.domain.PoolConsumable;
import com.hk.basicdata.resource.domain.dto.PoolConsumableDTO;
import com.hk.basicdata.resource.domain.vo.PoolConsumableVO;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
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
