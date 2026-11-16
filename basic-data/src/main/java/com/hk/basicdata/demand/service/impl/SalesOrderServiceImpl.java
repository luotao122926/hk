package com.hk.basicdata.demand.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.security.auth.utils.SecurityUtils;
import com.hk.basicdata.demand.convert.SalesOrderConvert;
import com.hk.basicdata.customer.domain.Customer;
import com.hk.basicdata.demand.domain.SalesOrder;
import com.hk.basicdata.demand.domain.dto.SalesOrderDTO;
import com.hk.basicdata.demand.domain.vo.SalesOrderVO;
import com.hk.basicdata.customer.mapper.CustomerMapper;
import com.hk.basicdata.demand.mapper.SalesOrderMapper;
import com.hk.basicdata.demand.service.ISalesOrderService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import com.hk.basicdata.api.domain.dto.SalesOrderQueryApiDTO;
import com.hk.basicdata.api.domain.vo.SalesOrderApiVO;
import java.util.UUID;

/**
 * 客户订单行业务实现。
 *
 * @author hk
 * @date 2026-10-28 15:00:00
 */
@Service
public class SalesOrderServiceImpl extends BaseServiceImpl<SalesOrderMapper, SalesOrder, SalesOrderVO>
        implements ISalesOrderService {

    @Resource
    private SalesOrderConvert salesOrderConvert;

    @Resource
    private CustomerMapper customerMapper;

    /**
     * 查询受当前页面数据权限管控的主数据。
     *
     * @param query 查询条件
     * @return 客户订单行列表
     */
    @Override
    public List<SalesOrderVO> selectSalesOrderList(SalesOrderDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectSalesOrderList",
                () -> getBaseMapper().selectSalesOrderList(query));
    }

    /**
     * 校验并新增客户订单行。
     *
     * @param dto 业务数据
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertSalesOrder(SalesOrderDTO dto) {
        SalesOrder entity = salesOrderConvert.toEntity(dto);
        entity.setId(null);
        validateAndFill(entity, null);
        entity.setCreateBy(SecurityUtils.getUsername());
        entity.setCreateTime(new Date());
        entity.setUpdateBy(null);
        entity.setUpdateTime(null);
        return save(entity);
    }

    /**
     * 校验并更新客户订单行。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateSalesOrder(SalesOrderDTO dto) {
        SalesOrder original = dto.getId() == null ? null : getById(dto.getId());
        if (original == null) {
            throw new ServiceException("待修改的客户订单行不存在");
        }
        SalesOrder entity = salesOrderConvert.toEntity(dto);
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
    private void validateAndFill(SalesOrder entity, SalesOrder original) {
        if (entity.getOrderCode() == null || entity.getOrderCode().isBlank()) {
            entity.setOrderCode(original != null ? original.getOrderCode() : UUID.randomUUID().toString().replace("-", "").substring(0, 20));
        }
        var violations = validator.validate(salesOrderConvert.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        if ((original == null || !entity.getOrderCode().equals(original.getOrderCode())
                || !entity.getOrderLineNo().equals(original.getOrderLineNo()))
                && count(Wrappers.<SalesOrder>lambdaQuery().eq(SalesOrder::getOrderCode, entity.getOrderCode())
                .eq(SalesOrder::getOrderLineNo, entity.getOrderLineNo())
                .ne(original != null, SalesOrder::getId, entity.getId())) > 0) {
            throw new ServiceException("订单编码与订单行号已存在");
        }
        var priorityQuery = Wrappers.<SalesOrder>lambdaQuery()
                .eq(SalesOrder::getOrderCode, entity.getOrderCode())
                .ne(original != null, SalesOrder::getId, entity.getId());
        if (entity.getPriority() == null) {
            priorityQuery.isNotNull(SalesOrder::getPriority);
        } else {
            priorityQuery.and(query -> query.ne(SalesOrder::getPriority, entity.getPriority())
                    .or().isNull(SalesOrder::getPriority));
        }
        if (count(priorityQuery) > 0) {
            throw new ServiceException("同一订单编码只能存在一个优先级");
        }
        Customer customer = customerMapper.selectOne(Wrappers.<Customer>lambdaQuery()
                .eq(Customer::getCustomerCode, entity.getCustomerCode()));
        if (customer == null) {
            throw new ServiceException("客户编码不存在");
        }
        boolean sameCustomer = original != null && customer.getId().equals(original.getCustomerId());
        if (!sameCustomer && !CommonStatus.ENABLED.getCode().equals(customer.getStatus())) {
            throw new ServiceException("停用客户不允许新增需求引用");
        }
        entity.setCustomerId(customer.getId());
        entity.setCustomerCode(customer.getCustomerCode());
        entity.setCustomerName(customer.getCustomerName());
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(original != null ? original.getStatus() : CommonStatus.ENABLED.getCode());
        }
        var statusViolations = validator.validateProperty(entity, "status");
        if (!statusViolations.isEmpty()) {
            throw new ServiceException(statusViolations.iterator().next().getMessage());
        }
    }
}
