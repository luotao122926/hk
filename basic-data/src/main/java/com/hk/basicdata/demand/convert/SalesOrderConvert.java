package com.hk.basicdata.demand.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.basicdata.demand.domain.SalesOrder;
import com.hk.basicdata.demand.domain.dto.SalesOrderDTO;
import com.hk.basicdata.demand.domain.vo.SalesOrderVO;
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
