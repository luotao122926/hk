package com.hk.basicdata.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.domain.Customer;
import com.hk.basicdata.domain.dto.CustomerDTO;
import com.hk.basicdata.domain.vo.CustomerVO;

import java.util.List;

/**
 * 客户信息服务。
 *
 * @author hk
 * @date 2026-08-20 00:00:00
 */
public interface ICustomerService extends IService<Customer> {

    /**
     * 根据条件查询客户列表。
     *
     * @param query 查询条件
     * @return 客户信息列表
     */
    List<CustomerVO> selectCustomerList(CustomerDTO query);

    /**
     * 校验客户编码是否唯一。
     *
     * @param dto 客户信息
     * @return 唯一时返回 true
     */
    boolean checkCustomerCodeUnique(CustomerDTO dto);

    /**
     * 批量删除客户信息。
     *
     * @param ids 客户标识数组
     * @return 删除的数据量
     */
    int deleteCustomerByIds(Long[] ids);
}
