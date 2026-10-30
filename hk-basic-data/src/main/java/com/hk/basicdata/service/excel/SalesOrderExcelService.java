package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.datasource.utils.BatchQueryUtils;
import com.hk.basicdata.convert.SalesOrderConvert;
import com.hk.basicdata.domain.Customer;
import com.hk.basicdata.domain.SalesOrder;
import com.hk.basicdata.domain.excel.SalesOrderExcel;
import com.hk.basicdata.mapper.CustomerMapper;
import com.hk.basicdata.service.ISalesOrderService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.SOURCES;

/**
 * 客户订单行导入导出服务。
 *
 * @author hk
 * @date 2026-10-30 10:30:00
 */
@Service
public class SalesOrderExcelService extends AbstractExcelService<SalesOrderExcel, SalesOrder> {

    @Resource
    private CustomerMapper customerMapper;

    @Resource
    private ISalesOrderService salesOrderService;

    private final SalesOrderConvert salesOrderConvert;

    /**
     * 注册客户订单行导入导出业务。
     *
     * @param salesOrderService 业务持久化服务
     * @param salesOrderConvert 业务对象转换器
     */
    public SalesOrderExcelService(ISalesOrderService salesOrderService, SalesOrderConvert salesOrderConvert) {
        super(salesOrderService, "salesOrder", "客户订单行", salesOrderConvert::toDto);
        this.salesOrderService = salesOrderService;
        this.salesOrderConvert = salesOrderConvert;
    }

    /**
     * 按页面数据权限查询导出数据。
     *
     * @param query 查询条件
     * @return 导出数据
     */
    @Override
    protected List<SalesOrder> selectPersistenceData(SalesOrder query) {
        return salesOrderConvert.toEntityListFromVoList(
                salesOrderService.selectSalesOrderList(salesOrderConvert.toDto(query)));
    }

    /**
     * 批量预加载当前导入所需的唯一性和关联数据，逐行校验仅读取本批次缓存。
     *
     * @param context 父类创建的当前导入批次上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<SalesOrder> context) {
        List<SalesOrder> dataList = context.dataList();
        Set<String> codeSet = new LinkedHashSet<>();
        Set<String> customerCodes = new LinkedHashSet<>();
        for (SalesOrder row : dataList) {
            if (row != null) {
                if (row.getOrderLineId() == null || row.getOrderLineId().isBlank()) {
                    row.setOrderLineId(UUID.randomUUID().toString().replace("-", "").substring(0, 20));
                }
                codeSet.add(row.getOrderLineId());
                if (row.getCustomerCode() != null && !row.getCustomerCode().isBlank()) {
                    customerCodes.add(row.getCustomerCode());
                }
            }
        }
        Map<String, SalesOrder> existing = context.getCache(EXISTING, SalesOrder.class);
        List<String> codes = new ArrayList<>(codeSet);
        BatchQueryUtils.query(codes, batch -> salesOrderService.list(
                Wrappers.<SalesOrder>lambdaQuery().in(SalesOrder::getOrderLineId, batch)))
                .forEach(row -> existing.put(normalize(row.getOrderLineId()), row));

        Map<String, Customer> customers = context.getCache(SOURCES, Customer.class);
        codes = new ArrayList<>(customerCodes);
        BatchQueryUtils.query(codes, batch -> customerMapper.selectList(
                Wrappers.<Customer>lambdaQuery().in(Customer::getCustomerCode, batch)))
                .forEach(row -> customers.put(normalize(row.getCustomerCode()), row));
    }

    /**
     * 获取当前业务的批内唯一性校验值，组合键沿用业务编码规范。
     *
     * @param item 导入实体
     * @param context 当前批次上下文
     * @return 唯一性校验值，不参与校验时返回空
     */
    @Override
    protected Object getBatchUniqueValue(SalesOrder item, ImportValidationContext<SalesOrder> context) {
        if (item == null) {
            return null;
        }
        return normalize(item.getOrderLineId());
    }

    /**
     * 获取重复数据提示中的业务字段名称。
     *
     * @return 唯一性规则名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "订单行编号";
    }

    /**
     * 从批量缓存校验客户并填充来源快照；已有订单保留原停用客户引用。
     *
     * @param item 导入实体
     * @param context 校验上下文
     * @param errors 当前行错误
     */
    @Override
    protected void validateForeignKey(SalesOrder item, ImportValidationContext<SalesOrder> context, List<String> errors) {
        Customer customer = context.getCache(SOURCES, Customer.class).get(normalize(item.getCustomerCode()));
        SalesOrder original = context.getCache(EXISTING, SalesOrder.class).get(normalize(item.getOrderLineId()));
        if (customer == null) {
            errors.add("客户编码不存在");
            return;
        }
        boolean sameCustomer = context.updateSupport() && original != null
                && customer.getId().equals(original.getCustomerId());
        if (!sameCustomer && !CommonStatus.ENABLED.getCode().equals(customer.getStatus())) {
            errors.add("停用客户不允许新增需求引用");
        }
        item.setCustomerId(customer.getId());
        item.setCustomerCode(customer.getCustomerCode());
        item.setCustomerName(customer.getCustomerName());
    }

    /**
     * 独立校验数据库唯一性，支持更新时回填主键。
     *
     * @param item 导入实体
     * @param context 校验上下文
     * @param errors 当前行错误
     */
    @Override
    protected void validateUniqueness(SalesOrder item, ImportValidationContext<SalesOrder> context, List<String> errors) {
        SalesOrder original = context.getCache(EXISTING, SalesOrder.class).get(normalize(item.getOrderLineId()));
        if (original != null) {
            if (context.updateSupport()) {
                item.setId(original.getId());
            } else {
                errors.add("订单行编号已存在");
            }
        }
    }

}
