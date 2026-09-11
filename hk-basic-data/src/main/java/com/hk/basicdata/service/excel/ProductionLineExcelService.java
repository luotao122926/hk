package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.ProductionLineConvert;
import com.hk.basicdata.domain.Organization;
import com.hk.basicdata.domain.ProductionLine;
import com.hk.basicdata.domain.excel.ProductionLineExcel;
import com.hk.basicdata.service.IOrganizationService;
import com.hk.basicdata.service.IProductionLineService;
import com.hk.common.core.excel.converter.ExcelModelMapper;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.core.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 产线信息 Excel 服务。
 *
 * @author hk
 * @date 2026-09-09 11:00:00
 */
@Service
public class ProductionLineExcelService extends AbstractExcelService<ProductionLineExcel, ProductionLine, IProductionLineService> {

    @Resource
    private IProductionLineService productionLineService;

    @Resource
    private ProductionLineConvert productionLineConvert;

    @Resource
    private IOrganizationService organizationService;

    @Override
    protected IProductionLineService getService() {
        return productionLineService;
    }

    @Override
    public String getBusinessType() {
        return "productionLine";
    }

    @Override
    public String getSheetName() {
        return "产线数据";
    }

    @Override
    @SuppressWarnings("unchecked")
    public Class<ProductionLineExcel> getEntityClass() {
        return ProductionLineExcel.class;
    }

    @Override
    protected List<ProductionLine> selectPersistenceData(ProductionLine query) {
        return productionLineConvert.toEntityListFromVoList(
                productionLineService.selectProductionLineList(productionLineConvert.toDto(query)));
    }

    @Override
    protected ProductionLine convertToPersistence(ProductionLineExcel source) {
        return ExcelModelMapper.map(source, ProductionLine.class);
    }

    @Override
    protected ProductionLineExcel convertToExcel(ProductionLine source) {
        return ExcelModelMapper.map(source, ProductionLineExcel.class);
    }

    @Override
    protected Class<ProductionLine> getPersistenceClass() {
        return ProductionLine.class;
    }

    @Override
    protected void prepareValidation(List<ProductionLine> dataList, boolean updateSupport, String operName,
                                     Map<String, Object> attributes) {
        List<String> orgCodes = dataList.stream().map(ProductionLine::getOrgCode)
                .filter(v -> v != null && !v.isBlank()).distinct().toList();
        Map<String, Organization> organizations = new HashMap<>();
        if (!orgCodes.isEmpty()) {
            organizationService.list(Wrappers.<Organization>lambdaQuery().in(Organization::getOrgCode, orgCodes))
                    .forEach(org -> organizations.put(org.getOrgCode(), org));
        }
        List<String> lineCodes = dataList.stream().map(ProductionLine::getLineCode)
                .filter(v -> v != null && !v.isBlank()).distinct().toList();
        Map<String, Long> existing = new HashMap<>();
        if (!lineCodes.isEmpty() && !orgCodes.isEmpty()) {
            productionLineService.list(Wrappers.<ProductionLine>lambdaQuery().in(ProductionLine::getLineCode, lineCodes)
                            .in(ProductionLine::getOrgCode, orgCodes))
                    .forEach(row -> existing.put(key(row.getLineCode(), row.getOrgCode()), row.getId()));
        }
        attributes.put("organizations", organizations);
        attributes.put("existingProductionLines", existing);
    }

    @Override
    protected void validateForeignKey(ProductionLine item, ImportValidationContext<ProductionLine> context,
                                      List<String> errors) {
        if (item == null) {
            return;
        }
        @SuppressWarnings("unchecked")
        Map<String, Organization> organizations = (Map<String, Organization>) context.getAttribute("organizations");
        Organization org = organizations == null ? null : organizations.get(item.getOrgCode());
        if (org == null) {
            errors.add("组织编码不存在");
        } else {
            item.setOrgId(org.getId());
            item.setOrgName(org.getOrgName());
        }
    }

    @Override
    protected void validateBatchUnique(ProductionLine item, ImportValidationContext<ProductionLine> context,
                                       List<String> errors) {
        if (item != null) {
            validateBatchUnique("lineKey", key(item.getLineCode(), item.getOrgCode()),
                    "产线编码和组织编码", context, errors);
        }
    }

    @Override
    protected void validateUniqueness(ProductionLine item, ImportValidationContext<ProductionLine> context,
                                      List<String> errors) {
        if (item == null) {
            return;
        }
        @SuppressWarnings("unchecked")
        Map<String, Long> existing = (Map<String, Long>) context.getAttribute("existingProductionLines");
        Long id = existing == null ? null : existing.get(key(item.getLineCode(), item.getOrgCode()));
        if (id == null) {
            return;
        }
        if (context.isUpdateSupport()) {
            item.setId(id);
        } else {
            errors.add("产线编码和组织编码已存在");
        }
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
