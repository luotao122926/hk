package com.hk.basicdata.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.basicdata.domain.Customer;

import java.util.List;

/**
 * 客户信息数据访问接口。
 *
 * @author hk
 * @date 2026-08-20 00:00:00
 */
public interface CustomerMapper extends BaseMapper<Customer> {

    /**
     * 根据条件查询客户列表。
     *
     * @param customer 查询条件
     * @return 客户信息列表
     */
    List<Customer> selectCustomerList(Customer customer);

    /**
     * 根据客户编码查询客户信息。
     *
     * @param customerCode 客户编码
     * @return 客户信息，不存在时返回空
     */
    Customer selectByCustomerCode(String customerCode);
}
