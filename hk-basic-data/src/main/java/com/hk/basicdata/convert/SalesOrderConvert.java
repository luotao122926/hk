package com.hk.basicdata.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.basicdata.domain.SalesOrder;
import com.hk.basicdata.domain.dto.SalesOrderDTO;
import com.hk.basicdata.domain.vo.SalesOrderVO;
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
