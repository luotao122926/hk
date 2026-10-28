package com.hk.demand.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.demand.convert.CustomerConvert;
import com.hk.demand.domain.Customer;
import com.hk.demand.domain.excel.CustomerExcel;
import com.hk.demand.service.ICustomerService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.enums.YesOrNo;
import com.hk.common.core.excel.converter.ExcelModelMapper;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import com.hk.demand.constant.DemandConstants;
import com.hk.common.security.utils.DictUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 客户信息导入导出服务。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
@Service
public class CustomerExcelService extends AbstractExcelService<CustomerExcel, Customer, ICustomerService> {

    /**
     * 已有业务编号缓存键。
     */
    private static final String EXISTING = "existingCustomerCodes";

    @Resource
    private ICustomerService customerService;

    @Resource
    private CustomerConvert customerConvert;

    /**
     * 获取持久化业务服务。
     *
     * @return 客户信息业务服务
     */
    @Override
    protected ICustomerService getService() {
        return customerService;
    }

    /**
     * 获取导入导出业务编码。
     *
     * @return 业务编码
     */
    @Override
    public String getBusinessType() {
        return "customer";
    }

    /**
     * 获取工作表名称。
     *
     * @return 工作表名称
     */
    @Override
    public String getSheetName() {
        return "客户信息";
    }

    /**
     * 获取独立导入导出模型。
     *
     * @return 模型类型
     */
    @Override
    public Class<CustomerExcel> getEntityClass() {
        return CustomerExcel.class;
    }

    /**
     * 获取持久化实体类型。
     *
     * @return 实体类型
     */
    @Override
    protected Class<Customer> getPersistenceClass() {
        return Customer.class;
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
     * 转换独立导入模型。
     *
     * @param source 导入模型
     * @return 数据库实体
     */
    @Override
    protected Customer convertToPersistence(CustomerExcel source) {
        return ExcelModelMapper.map(source, Customer.class);
    }

    /**
     * 转换独立导出模型。
     *
     * @param source 数据库实体
     * @return 导出模型
     */
    @Override
    protected CustomerExcel convertToExcel(Customer source) {
        return ExcelModelMapper.map(source, CustomerExcel.class);
    }

    /**
     * 分批预加载唯一编号，行校验不查询数据库。
     *
     * @param dataList 导入数据
     * @param updateSupport 是否支持更新
     * @param operName 操作人员
     * @param attributes 批次共享属性
     */
    @Override
    protected void prepareValidation(List<Customer> dataList, boolean updateSupport, String operName,
                                     Map<String, Object> attributes) {
        Set<String> codeSet = new LinkedHashSet<>();
        for (Customer row : dataList) {
            if (row != null) {
                if (row.getCustomerCode() != null && !row.getCustomerCode().isBlank()) {
                    codeSet.add(row.getCustomerCode());
                }
            }
        }
        Map<String, Customer> existing = new HashMap<>();
        List<String> codes = new ArrayList<>(codeSet);
        for (int offset = 0; offset < codes.size(); offset += BatchMapper.DEFAULT_BATCH_SIZE) {
            List<String> batch = codes.subList(offset, Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, codes.size()));
            for (Customer row : customerService.list(Wrappers.<Customer>lambdaQuery().in(Customer::getCustomerCode, batch))) {
                existing.put(normalize(row.getCustomerCode()), row);
            }
        }
        attributes.put(EXISTING, existing);
        if (dataList.stream().anyMatch(row -> row != null && row.getCustomerGrade() != null && !row.getCustomerGrade().isBlank())) {
            attributes.put(DemandConstants.CUSTOMER_GRADE_DICT, DictUtils.getRequiredDictValues(DemandConstants.CUSTOMER_GRADE_DICT));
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
    protected void validateFieldLegal(Customer item, ImportValidationContext<Customer> context, List<String> errors) {
        if (item.getEnabledFlag() == null || item.getEnabledFlag().isBlank()) {
            item.setEnabledFlag(YesOrNo.YES.getValue());
        }
        if (item.getCustomerGrade() != null && !item.getCustomerGrade().isBlank()) {
            Object values = context.getAttribute(DemandConstants.CUSTOMER_GRADE_DICT);
            if (!(values instanceof Set<?> grades) || !grades.contains(item.getCustomerGrade())) {
                errors.add("客户等级不在启用的数据字典中");
            }
        }
        if (item.getStatus() == null || item.getStatus().isBlank()) {
            item.setStatus(CommonStatus.ENABLED.getCode());
        }
        validator.validate(customerConvert.toDto(item)).forEach(error -> errors.add(error.getMessage()));
    }

    /**
     * 独立校验导入批次内的业务编号重复。
     *
     * @param item 导入实体
     * @param context 校验上下文
     * @param errors 当前行错误
     */
    @Override
    protected void validateBatchUnique(Customer item, ImportValidationContext<Customer> context, List<String> errors) {
        validateBatchUnique("customerCode", normalize(item.getCustomerCode()), "客户编码", context, errors);
    }

    /**
     * 独立校验数据库唯一性，支持更新时回填主键。
     *
     * @param item 导入实体
     * @param context 校验上下文
     * @param errors 当前行错误
     */
    @Override
    protected void validateUniqueness(Customer item, ImportValidationContext<Customer> context, List<String> errors) {
        Map<?, ?> existing = (Map<?, ?>) context.getAttribute(EXISTING);
        Object source = existing.get(normalize(item.getCustomerCode()));
        if (source instanceof Customer original) {
            if (context.isUpdateSupport()) {
                item.setId(original.getId());
            } else {
                errors.add("客户编码已存在");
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
