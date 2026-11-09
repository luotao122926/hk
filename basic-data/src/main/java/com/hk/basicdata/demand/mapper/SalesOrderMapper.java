package com.hk.basicdata.demand.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.basicdata.demand.domain.SalesOrder;
import com.hk.basicdata.demand.domain.dto.SalesOrderDTO;
import com.hk.basicdata.demand.domain.vo.SalesOrderVO;

import java.util.List;
import com.hk.basicdata.api.domain.dto.SalesOrderQueryApiDTO;
import com.hk.basicdata.api.domain.vo.SalesOrderApiVO;

/**
 * 客户订单行持久化接口。
 *
 * @author hk
 * @date 2026-10-28 15:00:00
 */
public interface SalesOrderMapper extends BatchMapper<SalesOrder> {

    /**
     * 按条件查询客户订单行。
     *
     * @param query 查询条件
     * @return 完整业务数据
     */
    List<SalesOrderVO> selectSalesOrderList(SalesOrderDTO query);
}
