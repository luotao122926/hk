package com.hk.demand.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.demand.convert.SalesOrderConvert;
import com.hk.demand.domain.SalesOrder;
import com.hk.demand.domain.excel.SalesOrderExcel;
import com.hk.demand.service.ISalesOrderService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.excel.converter.ExcelModelMapper;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService.ValidationData;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import com.hk.demand.domain.Customer;
import com.hk.demand.mapper.CustomerMapper;
import java.util.UUID;
import java.util.ArrayList;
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
public class SalesOrderExcelService extends AbstractExcelService<SalesOrderExcel, SalesOrder, ISalesOrderService, Customer, SalesOrder, Void, Void> {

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
     * @param validationData 本次导入独享的强类型校验数据
     */
    @Override
    protected void prepareValidation(List<SalesOrder> dataList, boolean updateSupport, String operName,
                                     ValidationData<Customer, SalesOrder, Void, Void> validationData) {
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
        Map<Object, SalesOrder> existing = validationData.getExisting();
        List<String> codes = new ArrayList<>(codeSet);
        for (int offset = 0; offset < codes.size(); offset += BatchMapper.DEFAULT_BATCH_SIZE) {
            List<String> batch = codes.subList(offset, Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, codes.size()));
            for (SalesOrder row : salesOrderService.list(Wrappers.<SalesOrder>lambdaQuery().in(SalesOrder::getOrderLineId, batch))) {
                existing.put(normalize(row.getOrderLineId()), row);
            }
        }

        Set<String> customerCodes = new LinkedHashSet<>();
        for (SalesOrder row : dataList) {
            if (row != null && row.getCustomerCode() != null && !row.getCustomerCode().isBlank()) {
                customerCodes.add(row.getCustomerCode());
            }
        }
        Map<Object, Customer> customers = validationData.getSources();
        codes = new ArrayList<>(customerCodes);
        for (int offset = 0; offset < codes.size(); offset += BatchMapper.DEFAULT_BATCH_SIZE) {
            List<String> batch = codes.subList(offset, Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, codes.size()));
            for (Customer row : customerMapper.selectList(Wrappers.<Customer>lambdaQuery().in(Customer::getCustomerCode, batch))) {
                customers.put(normalize(row.getCustomerCode()), row);
            }
        }

    }

    /**
     * 校验必填、长度、数值精度和日期区间。
     *
     * @param item 导入实体
     * @param context 校验上下文
     * @param errors 当前行错误
     */
    @Override
    protected void validateFieldLegal(SalesOrder item, ImportValidationContext<SalesOrder, ValidationData<Customer, SalesOrder, Void, Void>> context, List<String> errors) {
        if (item.getStatus() == null || item.getStatus().isBlank()) {
            item.setStatus(CommonStatus.ENABLED.getCode());
        }
        validator.validate(salesOrderConvert.toDto(item)).forEach(error -> errors.add(error.getMessage()));
    }

    /**
     * 获取当前业务的批内唯一性校验值，组合键沿用业务编码规范。
     *
     * @param item 导入实体
     * @param context 当前批次上下文
     * @return 唯一性校验值，不参与校验时返回空
     */
    @Override
    protected Object getBatchUniqueValue(SalesOrder item, ImportValidationContext<SalesOrder, ValidationData<Customer, SalesOrder, Void, Void>> context) {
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
    protected void validateForeignKey(SalesOrder item, ImportValidationContext<SalesOrder, ValidationData<Customer, SalesOrder, Void, Void>> context, List<String> errors) {
        Customer customer = context.validationData().getSources().get(normalize(item.getCustomerCode()));
        SalesOrder original = context.validationData().getExisting().get(normalize(item.getOrderLineId()));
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
    protected void validateUniqueness(SalesOrder item, ImportValidationContext<SalesOrder, ValidationData<Customer, SalesOrder, Void, Void>> context, List<String> errors) {
        SalesOrder original = context.validationData().getExisting().get(normalize(item.getOrderLineId()));
        if (original != null) {
            if (context.updateSupport()) {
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
