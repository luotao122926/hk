package com.hk.demand.convert;

import com.hk.demand.domain.SalesOrder;
import com.hk.demand.domain.dto.SalesOrderDTO;
import com.hk.demand.domain.vo.SalesOrderVO;
import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 客户订单行模型转换器。
 *
 * @author hk
 * @date 2026-10-28 15:00:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface SalesOrderConvert extends BaseConvert<SalesOrder, SalesOrderDTO, SalesOrderVO> {
}
