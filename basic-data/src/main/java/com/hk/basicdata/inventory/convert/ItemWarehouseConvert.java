package com.hk.basicdata.inventory.convert;

import com.hk.basicdata.inventory.domain.ItemWarehouse;
import com.hk.basicdata.inventory.domain.dto.ItemWarehouseDTO;
import com.hk.basicdata.inventory.domain.vo.ItemWarehouseVO;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 物料仓库关系模型转换器。
 *
 * @author hk
 * @date 2026-10-28 00:00:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface ItemWarehouseConvert extends BaseConvert<ItemWarehouse, ItemWarehouseDTO, ItemWarehouseVO> {
}
