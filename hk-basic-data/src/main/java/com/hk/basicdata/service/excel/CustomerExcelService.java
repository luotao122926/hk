package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.CustomerConvert;
import com.hk.basicdata.domain.Customer;
import com.hk.basicdata.domain.excel.CustomerExcel;
import com.hk.basicdata.service.ICustomerService;
import com.hk.common.core.excel.converter.ExcelModelMapper;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 客户信息 Excel 服务。
 *
 * @author hk
 * @date 2026-09-09 11:00:00
 */
@Service
public class CustomerExcelService extends AbstractExcelService<CustomerExcel, Customer, ICustomerService> {

    @Resource
    private ICustomerService customerService;

    @Resource
    private CustomerConvert customerConvert;

    @Override
    protected ICustomerService getService() {
        return customerService;
    }

    @Override
    public String getBusinessType() {
        return "customer";
    }

    @Override
    public String getSheetName() {
        return "客户数据";
    }

    @Override
    @SuppressWarnings("unchecked")
    public Class<CustomerExcel> getEntityClass() {
        return CustomerExcel.class;
    }

    @Override
    protected List<Customer> selectPersistenceData(Customer query) {
        return customerConvert.toEntityListFromVoList(
                customerService.selectCustomerList(customerConvert.toDto(query)));
    }

    @Override
    protected Customer convertToPersistence(CustomerExcel source) {
        return ExcelModelMapper.map(source, Customer.class);
    }

    @Override
    protected CustomerExcel convertToExcel(Customer source) {
        return ExcelModelMapper.map(source, CustomerExcel.class);
    }

    @Override
    protected Class<Customer> getPersistenceClass() {
        return Customer.class;
    }

    @Override
    protected void prepareValidation(List<Customer> dataList, boolean updateSupport, String operName,
                                     Map<String, Object> attributes) {
        Map<String, Long> existing = new HashMap<>();
        List<String> codes = dataList.stream().map(Customer::getCustomerCode)
                .filter(v -> v != null && !v.isBlank()).distinct().toList();
        if (!codes.isEmpty()) {
            customerService.list(Wrappers.<Customer>lambdaQuery().in(Customer::getCustomerCode, codes))
                    .forEach(row -> existing.put(row.getCustomerCode(), row.getId()));
        }
        attributes.put("existingCustomerCodes", existing);
    }

    @Override
    protected void validateBatchUnique(Customer item, ImportValidationContext<Customer> context, List<String> errors) {
        if (item != null) {
            validateBatchUnique("customerCode", item.getCustomerCode(), "客户编码", context, errors);
        }
    }

    @Override
    protected void validateUniqueness(Customer item, ImportValidationContext<Customer> context, List<String> errors) {
        if (item == null) {
            return;
        }
        @SuppressWarnings("unchecked")
        Map<String, Long> existing = (Map<String, Long>) context.getAttribute("existingCustomerCodes");
        Long id = existing == null ? null : existing.get(item.getCustomerCode());
        if (id == null) {
            return;
        }
        if (context.isUpdateSupport()) {
            item.setId(id);
        } else if (!id.equals(item.getId())) {
            errors.add("客户编码已存在");
        }
    }
}
