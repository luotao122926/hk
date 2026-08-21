package com.hk.basicdata.convert;

import com.hk.basicdata.domain.Warehouse;
import com.hk.basicdata.domain.dto.WarehouseDTO;
import com.hk.basicdata.domain.vo.WarehouseVO;
import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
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
