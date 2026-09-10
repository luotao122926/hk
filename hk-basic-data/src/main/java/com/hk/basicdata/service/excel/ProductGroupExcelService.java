package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.domain.ProductGroup;
import com.hk.basicdata.domain.excel.ProductGroupExcel;
import com.hk.basicdata.service.IProductGroupService;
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
public class ProductGroupExcelService extends AbstractExcelService<ProductGroup, IProductGroupService> {

    @Resource
    private IProductGroupService productGroupService;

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
    public Class<ProductGroup> getEntityClass() {
        return (Class<ProductGroup>) (Class<?>) ProductGroupExcel.class;
    }

    @Override
    public List<ProductGroup> selectExportData(ProductGroup query) {
        return productGroupService.selectProductGroupList(query);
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
