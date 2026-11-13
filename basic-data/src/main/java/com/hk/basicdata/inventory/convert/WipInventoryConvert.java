package com.hk.basicdata.inventory.convert;

import com.hk.basicdata.inventory.domain.WipInventory;
import com.hk.basicdata.inventory.domain.dto.WipInventoryDTO;
import com.hk.basicdata.inventory.domain.vo.WipInventoryVO;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 在制库存对象转换器。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface WipInventoryConvert extends BaseConvert<WipInventory, WipInventoryDTO, WipInventoryVO> {
}


