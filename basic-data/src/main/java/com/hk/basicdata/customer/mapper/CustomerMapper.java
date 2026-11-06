package com.hk.basicdata.customer.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.basicdata.customer.domain.Customer;
import com.hk.basicdata.customer.domain.dto.CustomerDTO;
import com.hk.basicdata.customer.domain.vo.CustomerVO;

import java.util.List;

/**
 * 客户信息持久化接口。
 *
 * @author hk
 * @date 2026-10-28 15:00:00
 */
public interface CustomerMapper extends BatchMapper<Customer> {

    /**
     * 按条件查询客户信息。
     *
     * @param query 查询条件
     * @return 完整业务数据
     */
    List<CustomerVO> selectCustomerList(CustomerDTO query);
}
