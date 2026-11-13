package com.hk.basicdata.inventory.convert;

import com.hk.basicdata.inventory.domain.InTransitInventory;
import com.hk.basicdata.inventory.domain.dto.InTransitInventoryDTO;
import com.hk.basicdata.inventory.domain.vo.InTransitInventoryVO;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 在途库存对象转换器。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface InTransitInventoryConvert extends BaseConvert<InTransitInventory, InTransitInventoryDTO, InTransitInventoryVO> {
}


