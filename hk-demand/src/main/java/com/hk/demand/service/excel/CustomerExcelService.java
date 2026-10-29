package com.hk.demand.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.excel.converter.ExcelModelMapper;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.common.security.utils.DictUtils;
import com.hk.demand.constant.DemandConstants;
import com.hk.demand.convert.CustomerConvert;
import com.hk.demand.domain.Customer;
import com.hk.demand.domain.excel.CustomerExcel;
import com.hk.demand.service.ICustomerService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 客户信息导入导出服务。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
@Service
public class CustomerExcelService extends AbstractExcelService<CustomerExcel, Customer, ICustomerService, Void, Customer, Void, Void> {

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
     * @param dataList       导入数据
     * @param updateSupport  是否支持更新
     * @param operName       操作人员
     * @param validationData 本次导入独享的强类型校验数据
     */
    @Override
    protected void prepareValidation(List<Customer> dataList, boolean updateSupport, String operName,
                                     ValidationData<Void, Customer, Void, Void> validationData) {
        Set<String> codeSet = new LinkedHashSet<>();
        for (Customer row : dataList) {
            if (row != null) {
                if (row.getCustomerCode() != null && !row.getCustomerCode().isBlank()) {
                    codeSet.add(row.getCustomerCode());
                }
            }
        }
        Map<Object, Customer> existing = validationData.getExisting();
        List<String> codes = new ArrayList<>(codeSet);
        for (int offset = 0; offset < codes.size(); offset += BatchMapper.DEFAULT_BATCH_SIZE) {
            List<String> batch = codes.subList(offset, Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, codes.size()));
            for (Customer row : customerService.list(Wrappers.<Customer>lambdaQuery().in(Customer::getCustomerCode, batch))) {
                existing.put(normalize(row.getCustomerCode()), row);
            }
        }

        if (dataList.stream().anyMatch(row -> row != null && row.getCustomerGrade() != null && !row.getCustomerGrade().isBlank())) {
            validationData.setDictionaryValues(DictUtils.getRequiredDictValues(DemandConstants.CUSTOMER_GRADE_DICT));
        }
    }

    /**
     * 校验必填、长度、数值精度和日期区间。
     *
     * @param item    导入实体
     * @param context 校验上下文
     * @param errors  当前行错误
     */
    @Override
    protected void validateFieldLegal(Customer item, ImportValidationContext<Customer, ValidationData<Void, Customer, Void, Void>> context, List<String> errors) {
        if (item.getCustomerGrade() != null && !item.getCustomerGrade().isBlank()) {
            Set<String> grades = context.validationData().getDictionaryValues();
            if (!grades.contains(item.getCustomerGrade())) {
                errors.add("客户等级不在启用的数据字典中");
            }
        }
        if (item.getStatus() == null || item.getStatus().isBlank()) {
            item.setStatus(CommonStatus.ENABLED.getCode());
        }
        validator.validate(customerConvert.toDto(item)).forEach(error -> errors.add(error.getMessage()));
    }

    /**
     * 获取当前业务的批内唯一性校验值，组合键沿用业务编码规范。
     *
     * @param item    导入实体
     * @param context 当前批次上下文
     * @return 唯一性校验值，不参与校验时返回空
     */
    @Override
    protected Object getBatchUniqueValue(Customer item, ImportValidationContext<Customer, ValidationData<Void, Customer, Void, Void>> context) {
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
    protected void validateUniqueness(Customer item, ImportValidationContext<Customer, ValidationData<Void, Customer, Void, Void>> context, List<String> errors) {
        Customer original = context.validationData().getExisting().get(normalize(item.getCustomerCode()));
        if (original != null) {
            if (context.updateSupport()) {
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
