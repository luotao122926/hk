package com.hk.demand.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.demand.domain.SalesOrder;
import com.hk.demand.domain.dto.SalesOrderDTO;
import com.hk.demand.domain.vo.SalesOrderVO;
import java.util.List;

/**
 * 客户订单行业务接口。
 *
 * @author hk
 * @date 2026-10-28 15:00:00
 */
public interface ISalesOrderService extends IService<SalesOrder> {

    /**
     * 查询受页面数据权限管控的客户订单行。
     *
     * @param query 查询条件
     * @return 业务数据列表
     */
    List<SalesOrderVO> selectSalesOrderList(SalesOrderDTO query);

    /**
     * 校验并保存客户订单行。
     *
     * @param dto 请求数据
     * @param update 是否更新已有数据
     * @return 是否保存成功
     */
    boolean saveSalesOrder(SalesOrderDTO dto, boolean update);
}
