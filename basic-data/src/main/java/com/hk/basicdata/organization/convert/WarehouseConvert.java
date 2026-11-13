package com.hk.basicdata.organization.convert;

import com.hk.basicdata.organization.domain.Warehouse;
import com.hk.basicdata.organization.domain.dto.WarehouseDTO;
import com.hk.basicdata.organization.domain.vo.WarehouseVO;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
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
