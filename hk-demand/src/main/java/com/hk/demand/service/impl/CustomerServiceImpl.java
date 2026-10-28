package com.hk.demand.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.demand.convert.CustomerConvert;
import com.hk.demand.domain.Customer;
import com.hk.demand.domain.dto.CustomerDTO;
import com.hk.demand.domain.vo.CustomerVO;
import com.hk.demand.mapper.CustomerMapper;
import com.hk.demand.service.ICustomerService;
import com.hk.demand.constant.DemandConstants;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.common.security.utils.DictUtils;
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

    @Resource
    private Validator validator;

    /**
     * 查询受当前页面数据权限管控的主数据。
     *
     * @param query 查询条件
     * @return 客户信息列表
     */
    @Override
    public List<CustomerVO> selectCustomerList(CustomerDTO query) {
        return queryWithDataPermission(CustomerMapper.class, "selectCustomerList",
                () -> getBaseMapper().selectCustomerList(query));
    }

    /**
     * 校验唯一编号和业务约束后保存，关联名称使用保存时快照。
     *
     * @param dto 请求数据
     * @param update 是否更新
     * @return 是否保存成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveCustomer(CustomerDTO dto, boolean update) {
        Customer original = update && dto.getId() != null ? getById(dto.getId()) : null;
        if (update && original == null) {
            throw new ServiceException("待修改的客户信息不存在");
        }
        var violations = validator.validate(dto);
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        if ((!update || !dto.getCustomerCode().equals(original.getCustomerCode()))
                && count(Wrappers.<Customer>lambdaQuery().eq(Customer::getCustomerCode, dto.getCustomerCode())) > 0) {
            throw new ServiceException("客户编码已存在");
        }
        if (dto.getCustomerGrade() != null && !dto.getCustomerGrade().isBlank()
                && (original == null || !dto.getCustomerGrade().equals(original.getCustomerGrade()))
                && !DictUtils.getRequiredDictValues(DemandConstants.CUSTOMER_GRADE_DICT).contains(dto.getCustomerGrade())) {
            throw new ServiceException("客户等级不在启用的数据字典中");
        }
        Customer entity = customerConvert.toEntity(dto);
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(update ? original.getStatus() : CommonStatus.ENABLED.getCode());
        }
        var statusViolations = validator.validateProperty(entity, "status");
        if (!statusViolations.isEmpty()) {
            throw new ServiceException(statusViolations.iterator().next().getMessage());
        }
        if (update) {
            entity.setCreateBy(original.getCreateBy());
            entity.setCreateTime(original.getCreateTime());
            entity.setUpdateBy(SecurityUtils.getUsername());
            entity.setUpdateTime(new Date());
            return updateById(entity);
        }
        entity.setId(null);
        entity.setCreateBy(SecurityUtils.getUsername());
        entity.setCreateTime(new Date());
        entity.setUpdateBy(null);
        entity.setUpdateTime(null);
        return save(entity);
    }
}
