package com.hk.basicdata.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hk.basicdata.domain.Customer;
import com.hk.basicdata.mapper.CustomerMapper;
import com.hk.basicdata.service.ICustomerService;
import com.hk.common.core.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 客户信息服务实现。
 *
 * @author hk
 * @date 2026-08-20 00:00:00
 */
@Service
public class CustomerServiceImpl extends ServiceImpl<CustomerMapper, Customer>
        implements ICustomerService {

    /**
     * 客户信息数据访问接口。
     */
    @Resource
    private CustomerMapper customerMapper;

    /**
     * 根据条件查询客户列表。
     *
     * @param customer 查询条件
     * @return 客户信息列表
     */
    @Override
    public List<Customer> selectCustomerList(Customer customer) {
        return customerMapper.selectCustomerList(customer);
    }

    /**
     * 校验客户编码是否唯一。
     *
     * @param customer 客户信息
     * @return 唯一时返回 true
     */
    @Override
    public boolean checkCustomerCodeUnique(Customer customer) {
        Long customerId = StringUtils.isNull(customer.getId()) ? -1L : customer.getId();
        Customer existingCustomer = customerMapper.selectByCustomerCode(customer.getCustomerCode());
        return StringUtils.isNull(existingCustomer)
                || existingCustomer.getId().longValue() == customerId.longValue();
    }

    /**
     * 批量删除客户信息。
     *
     * @param ids 客户标识数组
     * @return 删除的数据量
     */
    @Override
    public int deleteCustomerByIds(Long[] ids) {
        return removeBatchByIds(Arrays.asList(ids)) ? ids.length : 0;
    }
}
