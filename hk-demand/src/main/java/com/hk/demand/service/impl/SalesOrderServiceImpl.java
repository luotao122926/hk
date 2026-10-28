package com.hk.demand.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.demand.convert.SalesOrderConvert;
import com.hk.demand.domain.SalesOrder;
import com.hk.demand.domain.Customer;
import com.hk.demand.domain.dto.SalesOrderDTO;
import com.hk.demand.domain.vo.SalesOrderVO;
import com.hk.demand.mapper.SalesOrderMapper;
import com.hk.demand.mapper.CustomerMapper;
import com.hk.demand.service.ISalesOrderService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.enums.YesOrNo;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.security.utils.SecurityUtils;
import jakarta.annotation.Resource;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;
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
    private Validator validator;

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
        return queryWithDataPermission(SalesOrderMapper.class, "selectSalesOrderList",
                () -> getBaseMapper().selectSalesOrderList(query));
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
    public boolean saveSalesOrder(SalesOrderDTO dto, boolean update) {
        SalesOrder original = update && dto.getId() != null ? getById(dto.getId()) : null;
        if (update && original == null) {
            throw new ServiceException("待修改的客户订单行不存在");
        }
        if (dto.getOrderLineId() == null || dto.getOrderLineId().isBlank()) {
            dto.setOrderLineId(update ? original.getOrderLineId() : UUID.randomUUID().toString().replace("-", "").substring(0, 20));
        }
        var violations = validator.validate(dto);
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        if ((!update || !dto.getOrderLineId().equals(original.getOrderLineId()))
                && count(Wrappers.<SalesOrder>lambdaQuery().eq(SalesOrder::getOrderLineId, dto.getOrderLineId())) > 0) {
            throw new ServiceException("订单行编号已存在");
        }
        SalesOrder entity = salesOrderConvert.toEntity(dto);
        Customer customer = customerMapper.selectOne(Wrappers.<Customer>lambdaQuery()
                .eq(Customer::getCustomerCode, dto.getCustomerCode()));
        if (customer == null) {
            throw new ServiceException("客户编码不存在");
        }
        boolean sameCustomer = original != null && customer.getId().equals(original.getCustomerId());
        if (!sameCustomer && (!YesOrNo.YES.getValue().equals(customer.getEnabledFlag())
                || !CommonStatus.ENABLED.getCode().equals(customer.getStatus()))) {
            throw new ServiceException("停用客户不允许新增需求引用");
        }
        entity.setCustomerId(customer.getId());
        entity.setCustomerCode(customer.getCustomerCode());
        entity.setCustomerName(customer.getCustomerName());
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
