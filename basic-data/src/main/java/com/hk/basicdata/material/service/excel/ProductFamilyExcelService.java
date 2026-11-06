package com.hk.basicdata.material.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.material.convert.ProductFamilyConvert;
import com.hk.basicdata.material.domain.ProductFamily;
import com.hk.basicdata.material.domain.excel.ProductFamilyExcel;
import com.hk.basicdata.material.service.IProductFamilyService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;

/**
 * 产品组 Excel 服务。
 *
 * @author hk
 * @date 2026-10-30 10:30:00
 */
@Service
public class ProductFamilyExcelService extends AbstractExcelService<ProductFamilyExcel, ProductFamily> {

    @Resource
    private IProductFamilyService productFamilyService;

    private final ProductFamilyConvert productFamilyConvert;

    /**
     * 注册产品组数据导入导出业务。
     *
     * @param productFamilyService 业务持久化服务
     * @param productFamilyConvert 业务对象转换器
     */
    public ProductFamilyExcelService(IProductFamilyService productFamilyService, ProductFamilyConvert productFamilyConvert) {
        super(productFamilyService, "productFamily", "产品组数据", productFamilyConvert::toDto);
        this.productFamilyService = productFamilyService;
        this.productFamilyConvert = productFamilyConvert;
    }

    /**
     * 按业务查询及数据权限获取待导出的数据。
     *
     * @param query 导出查询条件
     * @return 待导出的持久化数据集合
     */
    @Override
    protected List<ProductFamily> selectPersistenceData(ProductFamily query) {
        return productFamilyConvert.toEntityListFromVoList(
                productFamilyService.selectProductFamilyList(productFamilyConvert.toDto(query)));
    }

    /**
     * 批量预加载当前导入所需的唯一性和关联数据，逐行校验仅读取本批次缓存。
     *
     * @param context 父类创建的当前导入批次上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<ProductFamily> context) {
        List<ProductFamily> dataList = context.dataList();
        Map<String, String> existing = context.getCache(EXISTING, String.class);
        List<String> codes = dataList.stream().map(ProductFamily::getProductFamilyCode)
                .filter(v -> v != null && !v.isBlank()).distinct().toList();
        if (!codes.isEmpty()) {
            productFamilyService.list(Wrappers.<ProductFamily>lambdaQuery().in(ProductFamily::getProductFamilyCode, codes))
                    .forEach(row -> existing.put(row.getProductFamilyCode(), String.valueOf(row.getId())));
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
    protected Object getBatchUniqueValue(ProductFamily item, ImportValidationContext<ProductFamily> context) {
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

}
