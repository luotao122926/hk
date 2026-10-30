package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.ProductGroupSpecificationConvert;
import com.hk.basicdata.domain.ProductFamily;
import com.hk.basicdata.domain.ProductGroupSpecification;
import com.hk.basicdata.domain.excel.ProductGroupSpecificationExcel;
import com.hk.basicdata.service.IProductFamilyService;
import com.hk.basicdata.service.IProductGroupSpecificationService;
import com.hk.common.core.excel.converter.ExcelModelMapper;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.SOURCES;

/**
 * 产品组规格 Excel 服务。
 *
 * @author hk
 * @date 2026-09-09 11:00:00
 */
@Service
public class ProductGroupSpecificationExcelService
        extends AbstractExcelService<ProductGroupSpecificationExcel, ProductGroupSpecification> {

    @Resource
    private IProductGroupSpecificationService productGroupSpecificationService;

    @Resource
    private ProductGroupSpecificationConvert productGroupSpecificationConvert;

    @Resource
    private IProductFamilyService productFamilyService;

    @Override
    protected IProductGroupSpecificationService getService() {
        return productGroupSpecificationService;
    }

    @Override
    public String getBusinessType() {
        return "productGroupSpecification";
    }

    @Override
    public String getSheetName() {
        return "产品组规格";
    }

    @Override
    public Class<ProductGroupSpecificationExcel> getEntityClass() {
        return ProductGroupSpecificationExcel.class;
    }

    @Override
    protected List<ProductGroupSpecification> selectPersistenceData(ProductGroupSpecification query) {
        return productGroupSpecificationConvert.toEntityListFromVoList(
                productGroupSpecificationService.selectProductGroupSpecificationList(
                        productGroupSpecificationConvert.toDto(query)));
    }

    @Override
    protected ProductGroupSpecification convertToPersistence(ProductGroupSpecificationExcel source) {
        return ExcelModelMapper.map(source, ProductGroupSpecification.class);
    }

    @Override
    protected ProductGroupSpecificationExcel convertToExcel(ProductGroupSpecification source) {
        return ExcelModelMapper.map(source, ProductGroupSpecificationExcel.class);
    }

    @Override
    protected Class<ProductGroupSpecification> getPersistenceClass() {
        return ProductGroupSpecification.class;
    }

    /**
     * 批量准备关联数据和唯一性校验索引，逐行校验时只读取本批次数据。
     *
     * @param dataList 导入实体集合
     * @param updateSupport 是否支持更新
     * @param operName 操作人
     * @return 本次导入独享的业务校验数据
     */
    @Override
    protected ImportValidationContext<ProductGroupSpecification> prepareValidation(List<ProductGroupSpecification> dataList, boolean updateSupport, String operName) {
        ImportValidationContext<ProductGroupSpecification> validationData = new ImportValidationContext<>(0, updateSupport, operName, dataList);
        List<String> codes = dataList.stream().map(ProductGroupSpecification::getProductGroupCode)
                .filter(code -> code != null && !code.isBlank()).distinct().toList();
        Map<String, String> groups = validationData.getCache(SOURCES, String.class);
        if (!codes.isEmpty()) {
            productFamilyService.list(Wrappers.<ProductFamily>lambdaQuery().in(ProductFamily::getProductFamilyCode, codes))
                    .forEach(group -> groups.put(group.getProductFamilyCode(), String.valueOf(group.getId())));
        }
        Map<String, String> existing = validationData.getCache(EXISTING, String.class);
        if (!codes.isEmpty()) {
            productGroupSpecificationService.list(Wrappers.<ProductGroupSpecification>lambdaQuery()
                            .in(ProductGroupSpecification::getProductGroupCode, codes))
                    .forEach(row -> existing.put(key(row.getProductGroupCode(), row.getSpecification()), String.valueOf(row.getId())));
        }
        return validationData;
    }

    /**
     * 使用本批次预加载数据校验关联关系。
     *
     * @param item 当前导入实体
     * @param context 当前批次校验上下文
     * @param errors 当前行错误集合
     */
    @Override
    protected void validateForeignKey(ProductGroupSpecification item,
                                      ImportValidationContext<ProductGroupSpecification> context,
                                      List<String> errors) {
        if (item == null) {
            return;
        }
        String id = context.getCache(SOURCES, String.class).get(item.getProductGroupCode());
        if (id == null) {
            errors.add("产品组编码不存在");
        } else {
            item.setProductGroupId(Long.valueOf(id));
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
    protected Object getBatchUniqueValue(ProductGroupSpecification item,
                                         ImportValidationContext<ProductGroupSpecification> context) {
        if (item == null) {
            return null;
        }
        return key(item.getProductGroupCode(), item.getSpecification());
    }

    /**
     * 获取重复数据提示中的业务字段名称。
     *
     * @return 唯一性规则名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "产品组编码和规格";
    }

    /**
     * 校验已有数据的唯一性，支持更新时回填主键。
     *
     * @param item 当前导入实体
     * @param context 当前批次校验上下文
     * @param errors 当前行错误集合
     */
    @Override
    protected void validateUniqueness(ProductGroupSpecification item,
                                      ImportValidationContext<ProductGroupSpecification> context,
                                      List<String> errors) {
        if (item == null) {
            return;
        }
        String id = context.getCache(EXISTING, String.class).get(key(item.getProductGroupCode(), item.getSpecification()));
        if (id == null) {
            return;
        }
        if (context.updateSupport()) {
            item.setId(Long.valueOf(id));
        } else {
            errors.add("产品组编码和规格已存在");
        }
    }

    /**
     * 组合产品组规格唯一键。
     *
     * @param code          产品组编码
     * @param specification 规格
     * @return 组合后的业务键
     */
    private String key(String code, String specification) {
        return (code == null ? "" : code) + "\u0001" + (specification == null ? "" : specification);
    }

}
