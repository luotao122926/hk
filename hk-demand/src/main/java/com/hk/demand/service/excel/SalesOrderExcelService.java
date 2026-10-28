package com.hk.demand.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.demand.convert.SalesOrderConvert;
import com.hk.demand.domain.SalesOrder;
import com.hk.demand.domain.excel.SalesOrderExcel;
import com.hk.demand.service.ISalesOrderService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.enums.YesOrNo;
import com.hk.common.core.excel.converter.ExcelModelMapper;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import com.hk.demand.domain.Customer;
import com.hk.demand.mapper.CustomerMapper;
import java.util.UUID;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 客户订单行导入导出服务。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
@Service
public class SalesOrderExcelService extends AbstractExcelService<SalesOrderExcel, SalesOrder, ISalesOrderService> {

    /**
     * 已有业务编号缓存键。
     */
    private static final String EXISTING = "existingSalesOrderCodes";

    /**
     * 客户来源缓存键。
     */
    private static final String CUSTOMERS = "salesOrderCustomers";

    @Resource
    private CustomerMapper customerMapper;

    @Resource
    private ISalesOrderService salesOrderService;

    @Resource
    private SalesOrderConvert salesOrderConvert;

    /**
     * 获取持久化业务服务。
     *
     * @return 客户订单行业务服务
     */
    @Override
    protected ISalesOrderService getService() {
        return salesOrderService;
    }

    /**
     * 获取导入导出业务编码。
     *
     * @return 业务编码
     */
    @Override
    public String getBusinessType() {
        return "salesOrder";
    }

    /**
     * 获取工作表名称。
     *
     * @return 工作表名称
     */
    @Override
    public String getSheetName() {
        return "客户订单行";
    }

    /**
     * 获取独立导入导出模型。
     *
     * @return 模型类型
     */
    @Override
    public Class<SalesOrderExcel> getEntityClass() {
        return SalesOrderExcel.class;
    }

    /**
     * 获取持久化实体类型。
     *
     * @return 实体类型
     */
    @Override
    protected Class<SalesOrder> getPersistenceClass() {
        return SalesOrder.class;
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
     * 转换独立导入模型。
     *
     * @param source 导入模型
     * @return 数据库实体
     */
    @Override
    protected SalesOrder convertToPersistence(SalesOrderExcel source) {
        return ExcelModelMapper.map(source, SalesOrder.class);
    }

    /**
     * 转换独立导出模型。
     *
     * @param source 数据库实体
     * @return 导出模型
     */
    @Override
    protected SalesOrderExcel convertToExcel(SalesOrder source) {
        return ExcelModelMapper.map(source, SalesOrderExcel.class);
    }

    /**
     * 分批预加载唯一编号和客户来源，行校验不查询数据库。
     *
     * @param dataList 导入数据
     * @param updateSupport 是否支持更新
     * @param operName 操作人员
     * @param attributes 批次共享属性
     */
    @Override
    protected void prepareValidation(List<SalesOrder> dataList, boolean updateSupport, String operName,
                                     Map<String, Object> attributes) {
        Set<String> codeSet = new LinkedHashSet<>();
        for (SalesOrder row : dataList) {
            if (row != null) {
                if (row.getOrderLineId() == null || row.getOrderLineId().isBlank()) {
                    row.setOrderLineId(UUID.randomUUID().toString().replace("-", "").substring(0, 20));
                }
                if (row.getOrderLineId() != null && !row.getOrderLineId().isBlank()) {
                    codeSet.add(row.getOrderLineId());
                }
            }
        }
        Map<String, SalesOrder> existing = new HashMap<>();
        List<String> codes = new ArrayList<>(codeSet);
        for (int offset = 0; offset < codes.size(); offset += BatchMapper.DEFAULT_BATCH_SIZE) {
            List<String> batch = codes.subList(offset, Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, codes.size()));
            for (SalesOrder row : salesOrderService.list(Wrappers.<SalesOrder>lambdaQuery().in(SalesOrder::getOrderLineId, batch))) {
                existing.put(normalize(row.getOrderLineId()), row);
            }
        }
        attributes.put(EXISTING, existing);
        Set<String> customerCodes = new LinkedHashSet<>();
        for (SalesOrder row : dataList) {
            if (row != null && row.getCustomerCode() != null && !row.getCustomerCode().isBlank()) {
                customerCodes.add(row.getCustomerCode());
            }
        }
        Map<String, Customer> customers = new HashMap<>();
        codes = new ArrayList<>(customerCodes);
        for (int offset = 0; offset < codes.size(); offset += BatchMapper.DEFAULT_BATCH_SIZE) {
            List<String> batch = codes.subList(offset, Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, codes.size()));
            for (Customer row : customerMapper.selectList(Wrappers.<Customer>lambdaQuery().in(Customer::getCustomerCode, batch))) {
                customers.put(normalize(row.getCustomerCode()), row);
            }
        }
        attributes.put(CUSTOMERS, customers);
    }

    /**
     * 校验必填、长度、数值精度和日期区间。
     *
     * @param item 导入实体
     * @param context 校验上下文
     * @param errors 当前行错误
     */
    @Override
    protected void validateFieldLegal(SalesOrder item, ImportValidationContext<SalesOrder> context, List<String> errors) {
        if (item.getStatus() == null || item.getStatus().isBlank()) {
            item.setStatus(CommonStatus.ENABLED.getCode());
        }
        validator.validate(salesOrderConvert.toDto(item)).forEach(error -> errors.add(error.getMessage()));
    }

    /**
     * 独立校验导入批次内的业务编号重复。
     *
     * @param item 导入实体
     * @param context 校验上下文
     * @param errors 当前行错误
     */
    @Override
    protected void validateBatchUnique(SalesOrder item, ImportValidationContext<SalesOrder> context, List<String> errors) {
        validateBatchUnique("orderLineId", normalize(item.getOrderLineId()), "订单行编号", context, errors);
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
        Map<?, ?> customers = (Map<?, ?>) context.getAttribute(CUSTOMERS);
        Map<?, ?> existing = (Map<?, ?>) context.getAttribute(EXISTING);
        Object source = customers.get(normalize(item.getCustomerCode()));
        Object previous = existing.get(normalize(item.getOrderLineId()));
        if (!(source instanceof Customer customer)) {
            errors.add("客户编码不存在");
            return;
        }
        boolean sameCustomer = context.isUpdateSupport() && previous instanceof SalesOrder original
                && customer.getId().equals(original.getCustomerId());
        if (!sameCustomer && (!YesOrNo.YES.getValue().equals(customer.getEnabledFlag())
                || !CommonStatus.ENABLED.getCode().equals(customer.getStatus()))) {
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
        Map<?, ?> existing = (Map<?, ?>) context.getAttribute(EXISTING);
        Object source = existing.get(normalize(item.getOrderLineId()));
        if (source instanceof SalesOrder original) {
            if (context.isUpdateSupport()) {
                item.setId(original.getId());
            } else {
                errors.add("订单行编号已存在");
            }
        }
    }

    /**
     * 统一业务编码的大小写及尾部空格比较。
     *
     * @param value 原始编码
     * @return 规范化编码
     */
    private String normalize(String value) {
        return value == null ? "" : value.stripTrailing().toLowerCase(Locale.ROOT);
    }
}
