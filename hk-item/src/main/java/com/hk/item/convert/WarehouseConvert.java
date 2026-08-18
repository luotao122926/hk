package com.hk.item.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.item.domain.Warehouse;
import com.hk.item.domain.dto.WarehouseDTO;
import com.hk.item.domain.vo.WarehouseVO;
import org.mapstruct.Mapper;

/**
 * 仓库信息模型转换器。
 *
 * @author hk
 * @date 2026-08-18 16:36:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface WarehouseConvert extends BaseConvert<Warehouse, WarehouseDTO, WarehouseVO> {
}
