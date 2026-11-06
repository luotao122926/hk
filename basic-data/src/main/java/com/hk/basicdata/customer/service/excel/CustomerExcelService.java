package com.hk.basicdata.customer.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.datasource.utils.BatchQueryUtils;
import com.hk.basicdata.customer.convert.CustomerConvert;
import com.hk.basicdata.customer.domain.Customer;
import com.hk.basicdata.customer.domain.excel.CustomerExcel;
import com.hk.basicdata.customer.service.ICustomerService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;

/**
 * 客户信息导入导出服务。
 *
 * @author hk
 * @date 2026-10-30 10:30:00
 */
@Service
public class CustomerExcelService extends AbstractExcelService<CustomerExcel, Customer> {

    @Resource
    private ICustomerService customerService;

    private final CustomerConvert customerConvert;

    /**
     * 注册客户信息导入导出业务。
     *
     * @param customerService 业务持久化服务
     * @param customerConvert 业务对象转换器
     */
    public CustomerExcelService(ICustomerService customerService, CustomerConvert customerConvert) {
        super(customerService, "customer", "客户信息", customerConvert::toDto);
        this.customerService = customerService;
        this.customerConvert = customerConvert;
    }

    /**
     * 按页面数据权限查询导出数据。
     *
     * @param query 查询条件
     * @return 导出数据
     */
    @Override
    protected List<Customer> selectPersistenceData(Customer query) {
        return customerConvert.toEntityListFromVoList(
                customerService.selectCustomerList(customerConvert.toDto(query)));
    }

    /**
     * 批量预加载当前导入所需的唯一性和关联数据，逐行校验仅读取本批次缓存。
     *
     * @param context 父类创建的当前导入批次上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<Customer> context) {
        List<Customer> dataList = context.dataList();
        Set<String> codeSet = new LinkedHashSet<>();
        for (Customer row : dataList) {
            if (row != null) {
                if (row.getCustomerCode() != null && !row.getCustomerCode().isBlank()) {
                    codeSet.add(row.getCustomerCode());
                }
            }
        }
        Map<String, Customer> existing = context.getCache(EXISTING, Customer.class);
        List<String> codes = new ArrayList<>(codeSet);
        BatchQueryUtils.query(codes, batch -> customerService.list(
                Wrappers.<Customer>lambdaQuery().in(Customer::getCustomerCode, batch)))
                .forEach(row -> existing.put(normalize(row.getCustomerCode()), row));
    }

    /**
     * 获取当前业务的批内唯一性校验值，组合键沿用业务编码规范。
     *
     * @param item    导入实体
     * @param context 当前批次上下文
     * @return 唯一性校验值，不参与校验时返回空
     */
    @Override
    protected Object getBatchUniqueValue(Customer item, ImportValidationContext<Customer> context) {
        if (item == null) {
            return null;
        }
        return normalize(item.getCustomerCode());
    }

    /**
     * 获取重复数据提示中的业务字段名称。
     *
     * @return 唯一性规则名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "客户编码";
    }

    /**
     * 独立校验数据库唯一性，支持更新时回填主键。
     *
     * @param item    导入实体
     * @param context 校验上下文
     * @param errors  当前行错误
     */
    @Override
    protected void validateUniqueness(Customer item, ImportValidationContext<Customer> context, List<String> errors) {
        Customer original = context.getCache(EXISTING, Customer.class).get(normalize(item.getCustomerCode()));
        if (original != null) {
            if (context.updateSupport()) {
                item.setId(original.getId());
            } else {
                errors.add("客户编码已存在");
            }
        }
    }

}
