package com.hk.basicdata.convert;

import com.hk.basicdata.domain.WipInventory;
import com.hk.basicdata.domain.dto.WipInventoryDTO;
import com.hk.basicdata.domain.vo.WipInventoryVO;
import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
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


