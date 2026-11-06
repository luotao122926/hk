package com.hk.basicdata.organization.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.organization.convert.ProductionLineConvert;
import com.hk.basicdata.organization.domain.Organization;
import com.hk.basicdata.organization.domain.ProductionLine;
import com.hk.basicdata.organization.domain.excel.ProductionLineExcel;
import com.hk.basicdata.organization.service.IOrganizationService;
import com.hk.basicdata.organization.service.IProductionLineService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.core.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.SOURCES;

/**
 * 产线信息 Excel 服务。
 *
 * @author hk
 * @date 2026-10-30 10:30:00
 */
@Service
public class ProductionLineExcelService extends AbstractExcelService<ProductionLineExcel, ProductionLine> {

    @Resource
    private IProductionLineService productionLineService;

    private final ProductionLineConvert productionLineConvert;

    @Resource
    private IOrganizationService organizationService;

    /**
     * 注册产线数据导入导出业务。
     *
     * @param productionLineService 业务持久化服务
     * @param productionLineConvert 业务对象转换器
     */
    public ProductionLineExcelService(IProductionLineService productionLineService, ProductionLineConvert productionLineConvert) {
        super(productionLineService, "productionLine", "产线数据", productionLineConvert::toDto);
        this.productionLineService = productionLineService;
        this.productionLineConvert = productionLineConvert;
    }

    /**
     * 按业务查询及数据权限获取待导出的数据。
     *
     * @param query 导出查询条件
     * @return 待导出的持久化数据集合
     */
    @Override
    protected List<ProductionLine> selectPersistenceData(ProductionLine query) {
        return productionLineConvert.toEntityListFromVoList(
                productionLineService.selectProductionLineList(productionLineConvert.toDto(query)));
    }

    /**
     * 批量预加载当前导入所需的唯一性和关联数据，逐行校验仅读取本批次缓存。
     *
     * @param context 父类创建的当前导入批次上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<ProductionLine> context) {
        List<ProductionLine> dataList = context.dataList();
        Set<String> orgCodes = new LinkedHashSet<>();
        Set<String> lineCodes = new LinkedHashSet<>();
        for (ProductionLine row : dataList) {
            if (row.getOrgCode() != null && !row.getOrgCode().isBlank()) {
                orgCodes.add(row.getOrgCode());
            }
            if (row.getLineCode() != null && !row.getLineCode().isBlank()) {
                lineCodes.add(row.getLineCode());
            }
        }
        Map<String, Organization> organizations = context.getCache(SOURCES, Organization.class);
        if (!orgCodes.isEmpty()) {
            organizationService.list(Wrappers.<Organization>lambdaQuery().in(Organization::getOrgCode, orgCodes))
                    .forEach(org -> organizations.put(org.getOrgCode(), org));
        }
        Map<String, String> existing = context.getCache(EXISTING, String.class);
        if (!lineCodes.isEmpty() && !orgCodes.isEmpty()) {
            productionLineService.list(Wrappers.<ProductionLine>lambdaQuery().in(ProductionLine::getLineCode, lineCodes)
                            .in(ProductionLine::getOrgCode, orgCodes))
                    .forEach(row -> existing.put(key(row.getLineCode(), row.getOrgCode()), String.valueOf(row.getId())));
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
    protected void validateForeignKey(ProductionLine item, ImportValidationContext<ProductionLine> context,
                                      List<String> errors) {
        if (item == null) {
            return;
        }
        Organization org = context.getCache(SOURCES, Organization.class).get(item.getOrgCode());
        if (org == null) {
            errors.add("组织编码不存在");
        } else {
            item.setOrgId(org.getId());
            item.setOrgName(org.getOrgName());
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
    protected Object getBatchUniqueValue(ProductionLine item, ImportValidationContext<ProductionLine> context) {
        if (item == null) {
            return null;
        }
        return key(item.getLineCode(), item.getOrgCode());
    }

    /**
     * 获取重复数据提示中的业务字段名称。
     *
     * @return 唯一性规则名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "产线编码和组织编码";
    }

    /**
     * 组合产线业务唯一键。
     *
     * @param lineCode 产线编码
     * @param orgCode  组织编码
     * @return 组合后的业务键
     */
    private String key(String lineCode, String orgCode) {
        return StringUtils.defaultString(lineCode) + "\u0001" + StringUtils.defaultString(orgCode);
    }

}
