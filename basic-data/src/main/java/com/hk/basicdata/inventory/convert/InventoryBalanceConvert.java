package com.hk.basicdata.inventory.convert;

import com.hk.basicdata.inventory.domain.InventoryBalance;
import com.hk.basicdata.inventory.domain.dto.InventoryBalanceDTO;
import com.hk.basicdata.inventory.domain.vo.InventoryBalanceVO;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 库存余额对象转换器。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface InventoryBalanceConvert extends BaseConvert<InventoryBalance, InventoryBalanceDTO, InventoryBalanceVO> {
}


