package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.ProductGroupSpecificationConvert;
import com.hk.basicdata.domain.ProductGroup;
import com.hk.basicdata.domain.ProductGroupSpecification;
import com.hk.basicdata.domain.excel.ProductGroupSpecificationExcel;
import com.hk.basicdata.service.IProductGroupService;
import com.hk.basicdata.service.IProductGroupSpecificationService;
import com.hk.common.core.excel.converter.ExcelModelMapper;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 产品组规格 Excel 服务。
 *
 * @author hk
 * @date 2026-09-09 11:00:00
 */
@Service
public class ProductGroupSpecificationExcelService
        extends AbstractExcelService<ProductGroupSpecificationExcel, ProductGroupSpecification, IProductGroupSpecificationService> {

    @Resource
    private IProductGroupSpecificationService productGroupSpecificationService;

    @Resource
    private ProductGroupSpecificationConvert productGroupSpecificationConvert;

    @Resource
    private IProductGroupService productGroupService;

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
    @SuppressWarnings("unchecked")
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

    @Override
    protected void prepareValidation(List<ProductGroupSpecification> dataList, boolean updateSupport, String operName,
                                     Map<String, Object> attributes) {
        List<String> codes = dataList.stream().map(ProductGroupSpecification::getProductGroupCode)
                .filter(code -> code != null && !code.isBlank()).distinct().toList();
        Map<String, Long> groups = new HashMap<>();
        if (!codes.isEmpty()) {
            productGroupService.list(Wrappers.<ProductGroup>lambdaQuery().in(ProductGroup::getProductGroupCode, codes))
                    .forEach(group -> groups.put(group.getProductGroupCode(), group.getId()));
        }
        Map<String, Long> existing = new HashMap<>();
        if (!codes.isEmpty()) {
            productGroupSpecificationService.list(Wrappers.<ProductGroupSpecification>lambdaQuery()
                            .in(ProductGroupSpecification::getProductGroupCode, codes))
                    .forEach(row -> existing.put(key(row.getProductGroupCode(), row.getSpecification()), row.getId()));
        }
        attributes.put("productGroups", groups);
        attributes.put("existingSpecifications", existing);
    }

    @Override
    protected void validateForeignKey(ProductGroupSpecification item,
                                      ImportValidationContext<ProductGroupSpecification> context,
                                      List<String> errors) {
        if (item == null) {
            return;
        }
        @SuppressWarnings("unchecked")
        Map<String, Long> groups = (Map<String, Long>) context.getAttribute("productGroups");
        Long id = groups == null ? null : groups.get(item.getProductGroupCode());
        if (id == null) {
            errors.add("产品组编码不存在");
        } else {
            item.setProductGroupId(id);
        }
    }

    @Override
    protected void validateBatchUnique(ProductGroupSpecification item,
                                       ImportValidationContext<ProductGroupSpecification> context,
                                       List<String> errors) {
        if (item != null) {
            validateBatchUnique("groupSpecification",
                    key(item.getProductGroupCode(), item.getSpecification()), "产品组编码和规格", context, errors);
        }
    }

    @Override
    protected void validateUniqueness(ProductGroupSpecification item,
                                      ImportValidationContext<ProductGroupSpecification> context,
                                      List<String> errors) {
        if (item == null) {
            return;
        }
        @SuppressWarnings("unchecked")
        Map<String, Long> existing = (Map<String, Long>) context.getAttribute("existingSpecifications");
        Long id = existing == null ? null : existing.get(key(item.getProductGroupCode(), item.getSpecification()));
        if (id == null) {
            return;
        }
        if (context.isUpdateSupport()) {
            item.setId(id);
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
