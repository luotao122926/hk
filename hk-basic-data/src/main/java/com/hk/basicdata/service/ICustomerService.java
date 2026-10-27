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
     * 仅根据客户编码校验唯一性，不排除当前记录。
     *
     * @param customerCode 客户编码
     * @return 未存在相同唯一字段组合时返回 true
     */
    boolean checkCustomerCodeUnique(String customerCode);

    /**
     * 批量删除客户信息。
     *
     * @param ids 客户标识数组
     * @return 删除的数据量
     */
    int deleteCustomerByIds(Long[] ids);
}
