package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.ProductGroupConvert;
import com.hk.basicdata.domain.ProductGroup;
import com.hk.basicdata.domain.excel.ProductGroupExcel;
import com.hk.basicdata.service.IProductGroupService;
import com.hk.common.core.excel.converter.ExcelModelMapper;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 产品组 Excel 服务。
 *
 * @author hk
 * @date 2026-09-09 11:00:00
 */
@Service
public class ProductGroupExcelService extends AbstractExcelService<ProductGroupExcel, ProductGroup, IProductGroupService> {

    @Resource
    private IProductGroupService productGroupService;

    @Resource
    private ProductGroupConvert productGroupConvert;

    @Override
    protected IProductGroupService getService() {
        return productGroupService;
    }

    @Override
    public String getBusinessType() {
        return "productGroup";
    }

    @Override
    public String getSheetName() {
        return "产品组数据";
    }

    @Override
    @SuppressWarnings("unchecked")
    public Class<ProductGroupExcel> getEntityClass() {
        return ProductGroupExcel.class;
    }

    @Override
    protected List<ProductGroup> selectPersistenceData(ProductGroup query) {
        return productGroupConvert.toEntityListFromVoList(
                productGroupService.selectProductGroupList(productGroupConvert.toDto(query)));
    }

    @Override
    protected ProductGroup convertToPersistence(ProductGroupExcel source) {
        return ExcelModelMapper.map(source, ProductGroup.class);
    }

    @Override
    protected ProductGroupExcel convertToExcel(ProductGroup source) {
        return ExcelModelMapper.map(source, ProductGroupExcel.class);
    }

    @Override
    protected Class<ProductGroup> getPersistenceClass() {
        return ProductGroup.class;
    }

    @Override
    protected void prepareValidation(List<ProductGroup> dataList, boolean updateSupport, String operName,
                                     Map<String, Object> attributes) {
        Map<String, Long> existing = new HashMap<>();
        List<String> codes = dataList.stream().map(ProductGroup::getProductGroupCode)
                .filter(v -> v != null && !v.isBlank()).distinct().toList();
        if (!codes.isEmpty()) {
            productGroupService.list(Wrappers.<ProductGroup>lambdaQuery().in(ProductGroup::getProductGroupCode, codes))
                    .forEach(row -> existing.put(row.getProductGroupCode(), row.getId()));
        }
        attributes.put("existingProductGroupCodes", existing);
    }

    @Override
    protected void validateBatchUnique(ProductGroup item, ImportValidationContext<ProductGroup> context, List<String> errors) {
        if (item != null) {
            validateBatchUnique("productGroupCode", item.getProductGroupCode(), "产品组编码", context, errors);
        }
    }

    @Override
    protected void validateUniqueness(ProductGroup item, ImportValidationContext<ProductGroup> context, List<String> errors) {
        if (item == null) {
            return;
        }
        @SuppressWarnings("unchecked")
        Map<String, Long> existing = (Map<String, Long>) context.getAttribute("existingProductGroupCodes");
        Long id = existing == null ? null : existing.get(item.getProductGroupCode());
        if (id == null) {
            return;
        }
        if (context.isUpdateSupport()) {
            item.setId(id);
        } else if (!id.equals(item.getId())) {
            errors.add("产品组编码已存在");
        }
    }
}
