package com.hk.basicdata.demand.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.datasource.utils.BatchQueryUtils;
import com.hk.basicdata.demand.convert.SalesOrderConvert;
import com.hk.basicdata.customer.domain.Customer;
import com.hk.basicdata.demand.domain.SalesOrder;
import com.hk.basicdata.demand.domain.excel.SalesOrderExcel;
import com.hk.basicdata.customer.mapper.CustomerMapper;
import com.hk.basicdata.demand.service.ISalesOrderService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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

    /**
     * 当前导入批次每个订单的首条优先级记录。
     */
    private static final String BATCH_ORDERS = "batchOrders";

    /**
     * 数据库中每个订单的首条优先级记录。
     */
    private static final String STORED_ORDERS = "storedOrders";

    /**
     * 数据库中每个订单已有的行数，用于排除当前更新行。
     */
    private static final String ORDER_COUNTS = "orderCounts";

    /**
     * 同一订单在批次或数据库中存在多个优先级的错误提示。
     */
    private static final String PRIORITY_ERRORS = "priorityErrors";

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
        Map<String, SalesOrder> batchOrders = context.getCache(BATCH_ORDERS, SalesOrder.class);
        Map<String, String> priorityErrors = context.getCache(PRIORITY_ERRORS, String.class);
        for (SalesOrder row : dataList) {
            if (row != null) {
                if (row.getOrderCode() == null || row.getOrderCode().isBlank()) {
                    row.setOrderCode(UUID.randomUUID().toString().replace("-", "").substring(0, 20));
                }
                codeSet.add(row.getOrderCode());
                String orderCode = normalize(row.getOrderCode());
                SalesOrder first = batchOrders.putIfAbsent(orderCode, row);
                if (first != null && !Objects.equals(first.getPriority(), row.getPriority())) {
                    priorityErrors.put(orderCode, "同一订单编码只能存在一个优先级，本批次优先级不一致");
                }
                if (row.getCustomerCode() != null && !row.getCustomerCode().isBlank()) {
                    customerCodes.add(row.getCustomerCode());
                }
            }
        }
        Map<String, SalesOrder> existing = context.getCache(EXISTING, SalesOrder.class);
        Map<String, SalesOrder> storedOrders = context.getCache(STORED_ORDERS, SalesOrder.class);
        Map<String, Integer> orderCounts = context.getCache(ORDER_COUNTS, Integer.class);
        List<String> codes = new ArrayList<>(codeSet);
        BatchQueryUtils.query(codes, batch -> salesOrderService.list(
                Wrappers.<SalesOrder>lambdaQuery().in(SalesOrder::getOrderCode, batch)))
                .forEach(row -> {
                    existing.put(orderLineKey(row), row);
                    String orderCode = normalize(row.getOrderCode());
                    orderCounts.merge(orderCode, 1, Integer::sum);
                    SalesOrder first = storedOrders.putIfAbsent(orderCode, row);
                    if (first != null && !Objects.equals(first.getPriority(), row.getPriority())) {
                        priorityErrors.put(orderCode, "同一订单编码只能存在一个优先级，数据库已有优先级不一致");
                    }
                });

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
        return orderLineKey(item);
    }

    /**
     * 获取重复数据提示中的业务字段名称。
     *
     * @return 唯一性规则名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "订单编码与订单行号";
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
        SalesOrder original = context.getCache(EXISTING, SalesOrder.class).get(orderLineKey(item));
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
        SalesOrder original = context.getCache(EXISTING, SalesOrder.class).get(orderLineKey(item));
        if (original != null) {
            if (context.updateSupport()) {
                item.setId(original.getId());
            } else {
                errors.add("订单编码与订单行号已存在");
            }
        }
    }

    /**
     * 复用字段约束并校验本批次、数据库已有订单行的优先级一致性，空优先级仅与空值一致。
     * 更新时只排除当前行，其余已有订单行仍必须保持一致。
     *
     * @param item 导入实体
     * @param context 当前批次上下文
     * @param errors 当前行错误
     */
    @Override
    protected void validateFieldLegal(SalesOrder item, ImportValidationContext<SalesOrder> context,
                                      List<String> errors) {
        super.validateFieldLegal(item, context, errors);
        String orderCode = normalize(item.getOrderCode());
        String priorityError = context.getCache(PRIORITY_ERRORS, String.class).get(orderCode);
        if (priorityError != null) {
            errors.add(priorityError);
            return;
        }
        SalesOrder original = context.getCache(EXISTING, SalesOrder.class).get(orderLineKey(item));
        int excluded = context.updateSupport() && original != null ? 1 : 0;
        int storedCount = context.getCache(ORDER_COUNTS, Integer.class).getOrDefault(orderCode, 0);
        SalesOrder stored = context.getCache(STORED_ORDERS, SalesOrder.class).get(orderCode);
        if (storedCount > excluded && stored != null && !Objects.equals(stored.getPriority(), item.getPriority())) {
            errors.add("同一订单编码只能存在一个优先级，与数据库已有订单行不一致");
        }
    }

    /**
     * 构建带编码长度的组合索引，避免编码或行号中的分隔字符造成键冲突。
     *
     * @param item 订单行实体
     * @return 规范化的订单编码与行号组合键
     */
    private String orderLineKey(SalesOrder item) {
        String orderCode = normalize(item.getOrderCode());
        return orderCode.length() + ":" + orderCode + normalize(item.getOrderLineNo());
    }

}
