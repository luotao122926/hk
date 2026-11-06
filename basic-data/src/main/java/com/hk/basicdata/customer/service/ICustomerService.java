package com.hk.basicdata.customer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.common.core.exception.ServiceException;
import com.hk.basicdata.customer.domain.Customer;
import com.hk.basicdata.customer.domain.dto.CustomerDTO;
import com.hk.basicdata.customer.domain.vo.CustomerVO;

import java.util.List;

/**
 * 客户信息业务接口。
 *
 * @author hk
 * @date 2026-10-28 15:00:00
 */
public interface ICustomerService extends IService<Customer> {

    /**
     * 查询受页面数据权限管控的客户信息。
     *
     * @param query 查询条件
     * @return 业务数据列表
     */
    List<CustomerVO> selectCustomerList(CustomerDTO query);

    /**
     * 校验并新增客户信息。
     *
     * @param dto 业务数据
     * @return 是否新增成功
     * @throws ServiceException 关联、字段或唯一性校验失败时抛出
     */
    boolean insertCustomer(CustomerDTO dto);

    /**
     * 校验并更新客户信息。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     * @throws ServiceException 记录不存在或校验失败时抛出
     */
    boolean updateCustomer(CustomerDTO dto);
}
