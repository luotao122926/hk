package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.ProductFamilyConvert;
import com.hk.basicdata.domain.ProductFamily;
import com.hk.basicdata.domain.excel.ProductFamilyExcel;
import com.hk.basicdata.service.IProductFamilyService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.excel.converter.ExcelModelMapper;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import jakarta.annotation.Resource;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 产品组 Excel 服务。
 *
 * @author hk
 * @date 2026-09-09 11:00:00
 */
@Service
public class ProductFamilyExcelService extends AbstractExcelService<ProductFamilyExcel, ProductFamily, IProductFamilyService, Void, Long, Void, Void> {

    @Resource
    private IProductFamilyService productFamilyService;

    @Resource
    private ProductFamilyConvert productFamilyConvert;

    @Resource
    private Validator productFamilyValidator;

    /**
     * 按产品组请求规则校验导入字段的长度、聚合层级和启用标识。
     *
     * @param item    导入产品组
     * @param context 本批导入上下文
     * @param errors  校验错误集合
     */
    @Override
    protected void validateFieldLegal(ProductFamily item, ImportValidationContext<ProductFamily, ValidationData<Void, Long, Void, Void>> context,
                                      List<String> errors) {
        if (item.getStatus() == null || item.getStatus().isBlank()) {
            item.setStatus(CommonStatus.ENABLED.getCode());
        }
        productFamilyValidator.validate(productFamilyConvert.toDto(item))
                .forEach(violation -> errors.add(violation.getMessage()));
    }

    @Override
    protected IProductFamilyService getService() {
        return productFamilyService;
    }

    @Override
    public String getBusinessType() {
        return "productFamily";
    }

    @Override
    public String getSheetName() {
        return "产品组数据";
    }

    @Override
    public Class<ProductFamilyExcel> getEntityClass() {
        return ProductFamilyExcel.class;
    }

    @Override
    protected List<ProductFamily> selectPersistenceData(ProductFamily query) {
        return productFamilyConvert.toEntityListFromVoList(
                productFamilyService.selectProductFamilyList(productFamilyConvert.toDto(query)));
    }

    @Override
    protected ProductFamily convertToPersistence(ProductFamilyExcel source) {
        return ExcelModelMapper.map(source, ProductFamily.class);
    }

    @Override
    protected ProductFamilyExcel convertToExcel(ProductFamily source) {
        return ExcelModelMapper.map(source, ProductFamilyExcel.class);
    }

    @Override
    protected Class<ProductFamily> getPersistenceClass() {
        return ProductFamily.class;
    }

    @Override
    protected void prepareValidation(List<ProductFamily> dataList, boolean updateSupport, String operName,
                                     ValidationData<Void, Long, Void, Void> validationData) {
        Map<Object, Long> existing = validationData.getExisting();
        List<String> codes = dataList.stream().map(ProductFamily::getProductFamilyCode)
                .filter(v -> v != null && !v.isBlank()).distinct().toList();
        if (!codes.isEmpty()) {
            productFamilyService.list(Wrappers.<ProductFamily>lambdaQuery().in(ProductFamily::getProductFamilyCode, codes))
                    .forEach(row -> existing.put(row.getProductFamilyCode(), row.getId()));
        }

    }

    /**
     * 获取当前业务的批内唯一性校验值，组合键沿用业务编码规范。
     *
     * @param item    导入实体
     * @param context 当前批次上下文
     * @return 唯一性校验值，不参与校验时返回空
     */
    @Override
    protected Object getBatchUniqueValue(ProductFamily item, ImportValidationContext<ProductFamily, ValidationData<Void, Long, Void, Void>> context) {
        if (item == null) {
            return null;
        }
        return item.getProductFamilyCode();
    }

    /**
     * 获取重复数据提示中的业务字段名称。
     *
     * @return 唯一性规则名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "产品组编码";
    }

    @Override
    protected void validateUniqueness(ProductFamily item, ImportValidationContext<ProductFamily, ValidationData<Void, Long, Void, Void>> context, List<String> errors) {
        if (item == null) {
            return;
        }
        Long id = context.validationData().getExisting().get(item.getProductFamilyCode());
        if (id == null) {
            return;
        }
        if (context.updateSupport()) {
            item.setId(id);
        } else {
            errors.add("产品组编码已存在");
        }
    }
}
