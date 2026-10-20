package com.hk.basicdata.service.impl;

import com.hk.basicdata.convert.CustomerConvert;
import com.hk.basicdata.domain.Customer;
import com.hk.basicdata.domain.dto.CustomerDTO;
import com.hk.basicdata.domain.vo.CustomerVO;
import com.hk.basicdata.mapper.CustomerMapper;
import com.hk.basicdata.service.ICustomerService;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.core.utils.StringUtils;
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

    @Resource
    private CustomerConvert customerConvert;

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
     * 校验客户编码是否唯一。
     *
     * @param dto 客户信息
     * @return 唯一时返回 true
     */
    @Override
    public boolean checkCustomerCodeUnique(CustomerDTO dto) {
        Customer customer = customerConvert.toEntity(dto);
        Long customerId = StringUtils.isNull(customer.getId()) ? -1L : customer.getId();
        CustomerVO source = customerMapper.selectByCustomerCode(customer.getCustomerCode());
        Customer existingCustomer = source == null ? null : customerConvert.toEntityFromVo(source);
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
    @Transactional(rollbackFor = Exception.class)
    public int deleteCustomerByIds(Long[] ids) {
        return removeBatchByIds(Arrays.asList(ids)) ? ids.length : 0;
    }
}
