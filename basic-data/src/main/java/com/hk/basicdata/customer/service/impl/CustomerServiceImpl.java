package com.hk.basicdata.customer.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.security.auth.utils.SecurityUtils;
import com.hk.basicdata.customer.convert.CustomerConvert;
import com.hk.basicdata.customer.domain.Customer;
import com.hk.basicdata.customer.domain.dto.CustomerDTO;
import com.hk.basicdata.customer.domain.vo.CustomerVO;
import com.hk.basicdata.customer.mapper.CustomerMapper;
import com.hk.basicdata.customer.service.ICustomerService;
import jakarta.annotation.Resource;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 客户信息业务实现。
 *
 * @author hk
 * @date 2026-10-28 15:00:00
 */
@Service
public class CustomerServiceImpl extends BaseServiceImpl<CustomerMapper, Customer, CustomerVO>
        implements ICustomerService {

    @Resource
    private CustomerConvert customerConvert;

    /**
     * 查询受当前页面数据权限管控的主数据。
     *
     * @param query 查询条件
     * @return 客户信息列表
     */
    @Override
    public List<CustomerVO> selectCustomerList(CustomerDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectCustomerList",
                () -> getBaseMapper().selectCustomerList(query));
    }

    /**
     * 校验并新增客户信息。
     *
     * @param dto 业务数据
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertCustomer(CustomerDTO dto) {
        Customer entity = customerConvert.toEntity(dto);
        entity.setId(null);
        validateAndFill(entity, null);
        entity.setCreateBy(SecurityUtils.getUsername());
        entity.setCreateTime(new Date());
        entity.setUpdateBy(null);
        entity.setUpdateTime(null);
        return save(entity);
    }

    /**
     * 校验并更新客户信息。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateCustomer(CustomerDTO dto) {
        Customer original = dto.getId() == null ? null : getById(dto.getId());
        if (original == null) {
            throw new ServiceException("待修改的客户信息不存在");
        }
        Customer entity = customerConvert.toEntity(dto);
        validateAndFill(entity, original);
        entity.setCreateBy(original.getCreateBy());
        entity.setCreateTime(original.getCreateTime());
        entity.setUpdateBy(SecurityUtils.getUsername());
        entity.setUpdateTime(new Date());
        return updateById(entity);
    }

    /**
     * 统一校验关联、填充数据并检查字段和唯一性约束。
     *
     * @param entity   待新增或更新的数据
     * @param original 原记录，新增时为空
     */
    private void validateAndFill(Customer entity, Customer original) {
        if (entity.getCustomerWeight() == null) {
            entity.setCustomerWeight(original != null && original.getCustomerWeight() != null
                    ? original.getCustomerWeight() : 1);
        }
        var violations = validator.validate(customerConvert.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        if ((original == null || !entity.getCustomerCode().equals(original.getCustomerCode()))
                && count(Wrappers.<Customer>lambdaQuery().eq(Customer::getCustomerCode, entity.getCustomerCode())) > 0) {
            throw new ServiceException("客户编码已存在");
        }
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(original != null ? original.getStatus() : CommonStatus.ENABLED.getCode());
        }
        var statusViolations = validator.validateProperty(entity, "status");
        if (!statusViolations.isEmpty()) {
            throw new ServiceException(statusViolations.iterator().next().getMessage());
        }
    }
}
