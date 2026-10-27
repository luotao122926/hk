package com.hk.basicdata.service.impl;

import com.hk.basicdata.domain.Customer;
import com.hk.basicdata.domain.dto.CustomerDTO;
import com.hk.basicdata.domain.vo.CustomerVO;
import com.hk.basicdata.mapper.CustomerMapper;
import com.hk.basicdata.service.ICustomerService;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

/**
 * 客户信息服务实现。
 *
 * @author hk
 * @date 2026-08-20 00:00:00
 */
@Service
public class CustomerServiceImpl extends BaseServiceImpl<CustomerMapper, Customer, CustomerVO>
        implements ICustomerService {

    @Resource
    private CustomerMapper customerMapper;

    /**
     * 根据条件查询客户列表。
     *
     * @param query 查询条件
     * @return 客户信息列表
     */
    @Override
    public List<CustomerVO> selectCustomerList(CustomerDTO query) {
        return queryWithDataPermission(CustomerMapper.class, "selectCustomerList", () -> customerMapper.selectCustomerList(query));
    }

    /**
     * 仅根据客户编码校验唯一性，不排除当前记录。
     *
     * @param customerCode 客户编码
     * @return 未存在相同唯一字段组合时返回 true
     */
    @Override
    public boolean checkCustomerCodeUnique(String customerCode) {
        return customerMapper.selectByCustomerCode(customerCode) == null;
    }

    /**
     * 批量删除客户信息。
     *
     * @param ids 客户标识数组
     * @return 删除的数据量
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteCustomerByIds(Long[] ids) {
        return removeBatchByIds(Arrays.asList(ids)) ? ids.length : 0;
    }
}
