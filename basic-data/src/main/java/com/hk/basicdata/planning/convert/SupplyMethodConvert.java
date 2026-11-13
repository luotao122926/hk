package com.hk.basicdata.planning.convert;

import com.hk.basicdata.planning.domain.SupplyMethod;
import com.hk.basicdata.planning.domain.dto.SupplyMethodDTO;
import com.hk.basicdata.planning.domain.vo.SupplyMethodVO;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 物料供应方法模型转换器。
 *
 * @author hk
 * @date 2026-10-30 15:38:54
 */
@Mapper(config = BaseMapperStruct.class)
public interface SupplyMethodConvert extends BaseConvert<SupplyMethod, SupplyMethodDTO, SupplyMethodVO> {
}


