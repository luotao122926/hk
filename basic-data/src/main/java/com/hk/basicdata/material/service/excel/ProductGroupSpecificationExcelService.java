package com.hk.basicdata.material.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.material.convert.ProductGroupSpecificationConvert;
import com.hk.basicdata.material.domain.ProductFamily;
import com.hk.basicdata.material.domain.ProductGroupSpecification;
import com.hk.basicdata.material.domain.excel.ProductGroupSpecificationExcel;
import com.hk.basicdata.material.service.IProductFamilyService;
import com.hk.basicdata.material.service.IProductGroupSpecificationService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.SOURCES;

/**
 * 产品组规格 Excel 服务。
 *
 * @author hk
 * @date 2026-10-30 10:30:00
 */
@Service
public class ProductGroupSpecificationExcelService
        extends AbstractExcelService<ProductGroupSpecificationExcel, ProductGroupSpecification> {

    @Resource
    private IProductGroupSpecificationService productGroupSpecificationService;

    private final ProductGroupSpecificationConvert productGroupSpecificationConvert;

    @Resource
    private IProductFamilyService productFamilyService;

    /**
     * 注册产品组规格导入导出业务。
     *
     * @param productGroupSpecificationService 业务持久化服务
     * @param productGroupSpecificationConvert 业务对象转换器
     */
    public ProductGroupSpecificationExcelService(IProductGroupSpecificationService productGroupSpecificationService, ProductGroupSpecificationConvert productGroupSpecificationConvert) {
        super(productGroupSpecificationService, "productGroupSpecification", "产品组规格", productGroupSpecificationConvert::toDto);
        this.productGroupSpecificationService = productGroupSpecificationService;
        this.productGroupSpecificationConvert = productGroupSpecificationConvert;
    }

    /**
     * 按业务查询及数据权限获取待导出的数据。
     *
     * @param query 导出查询条件
     * @return 待导出的持久化数据集合
     */
    @Override
    protected List<ProductGroupSpecification> selectPersistenceData(ProductGroupSpecification query) {
        return productGroupSpecificationConvert.toEntityListFromVoList(
                productGroupSpecificationService.selectProductGroupSpecificationList(
                        productGroupSpecificationConvert.toDto(query)));
    }

    /**
     * 批量预加载当前导入所需的唯一性和关联数据，逐行校验仅读取本批次缓存。
     *
     * @param context 父类创建的当前导入批次上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<ProductGroupSpecification> context) {
        List<ProductGroupSpecification> dataList = context.dataList();
        List<String> codes = dataList.stream().map(ProductGroupSpecification::getProductGroupCode)
                .filter(code -> code != null && !code.isBlank()).distinct().toList();
        Map<String, String> groups = context.getCache(SOURCES, String.class);
        if (!codes.isEmpty()) {
            productFamilyService.list(Wrappers.<ProductFamily>lambdaQuery().in(ProductFamily::getProductFamilyCode, codes))
                    .forEach(group -> groups.put(group.getProductFamilyCode(), String.valueOf(group.getId())));
        }
        Map<String, String> existing = context.getCache(EXISTING, String.class);
        if (!codes.isEmpty()) {
            productGroupSpecificationService.list(Wrappers.<ProductGroupSpecification>lambdaQuery()
                            .in(ProductGroupSpecification::getProductGroupCode, codes))
                    .forEach(row -> existing.put(key(row.getProductGroupCode(), row.getSpecification()), String.valueOf(row.getId())));
        }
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
