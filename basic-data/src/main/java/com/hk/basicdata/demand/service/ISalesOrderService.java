package com.hk.basicdata.demand.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.common.core.exception.ServiceException;
import com.hk.basicdata.demand.domain.SalesOrder;
import com.hk.basicdata.demand.domain.dto.SalesOrderDTO;
import com.hk.basicdata.demand.domain.vo.SalesOrderVO;

import java.util.List;
import com.hk.basicdata.api.domain.dto.SalesOrderQueryApiDTO;
import com.hk.basicdata.api.domain.vo.SalesOrderApiVO;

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
     * 校验并新增客户订单行。
     *
     * @param dto 业务数据
     * @return 是否新增成功
     * @throws ServiceException 关联、字段或唯一性校验失败时抛出
     */
    boolean insertSalesOrder(SalesOrderDTO dto);

    /**
     * 校验并更新客户订单行。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     * @throws ServiceException 记录不存在或校验失败时抛出
     */
    boolean updateSalesOrder(SalesOrderDTO dto);
}
