package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.WarehouseConvert;
import com.hk.basicdata.domain.Organization;
import com.hk.basicdata.domain.Warehouse;
import com.hk.basicdata.domain.excel.WarehouseExcel;
import com.hk.basicdata.service.IOrganizationService;
import com.hk.basicdata.service.IWarehouseService;
import com.hk.common.core.excel.converter.ExcelModelMapper;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.SOURCES;

/**
 * 仓库信息 Excel 服务。
 *
 * @author hk
 * @date 2026-09-09 11:00:00
 */
@Service
public class WarehouseExcelService extends AbstractExcelService<WarehouseExcel, Warehouse> {

    @Resource
    private IWarehouseService warehouseService;

    @Resource
    private WarehouseConvert warehouseConvert;

    @Resource
    private IOrganizationService organizationService;

    @Override
    protected IWarehouseService getService() {
        return warehouseService;
    }

    @Override
    public String getBusinessType() {
        return "warehouse";
    }

    @Override
    public String getSheetName() {
        return "仓库数据";
    }

    @Override
    public Class<WarehouseExcel> getEntityClass() {
        return WarehouseExcel.class;
    }

    @Override
    protected List<Warehouse> selectPersistenceData(Warehouse query) {
        return warehouseConvert.toEntityListFromVoList(
                warehouseService.selectWarehouseList(warehouseConvert.toDto(query)));
    }

    @Override
    protected Warehouse convertToPersistence(WarehouseExcel source) {
        return ExcelModelMapper.map(source, Warehouse.class);
    }

    @Override
    protected WarehouseExcel convertToExcel(Warehouse source) {
        return ExcelModelMapper.map(source, WarehouseExcel.class);
    }

    @Override
    protected Class<Warehouse> getPersistenceClass() {
        return Warehouse.class;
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
    protected ImportValidationContext<Warehouse> prepareValidation(List<Warehouse> dataList, boolean updateSupport, String operName) {
        ImportValidationContext<Warehouse> validationData = new ImportValidationContext<>(0, updateSupport, operName, dataList);
        Set<String> orgCodes = new LinkedHashSet<>();
        Set<String> warehouseCodes = new LinkedHashSet<>();
        for (Warehouse row : dataList) {
            if (row.getOrgCode() != null && !row.getOrgCode().isBlank()) {
                orgCodes.add(row.getOrgCode());
            }
            if (row.getWarehouseCode() != null && !row.getWarehouseCode().isBlank()) {
                warehouseCodes.add(row.getWarehouseCode());
            }
        }
        Map<String, Organization> organizations = validationData.getCache(SOURCES, Organization.class);
        if (!orgCodes.isEmpty()) {
            organizationService.list(Wrappers.<Organization>lambdaQuery().in(Organization::getOrgCode, orgCodes))
                    .forEach(org -> organizations.put(org.getOrgCode(), org));
        }
        Map<String, String> existing = validationData.getCache(EXISTING, String.class);
        if (!warehouseCodes.isEmpty() && !orgCodes.isEmpty()) {
            warehouseService.list(Wrappers.<Warehouse>lambdaQuery().in(Warehouse::getWarehouseCode, warehouseCodes)
                            .in(Warehouse::getOrgCode, orgCodes))
                    .forEach(row -> existing.put(key(row.getWarehouseCode(), row.getOrgCode()), String.valueOf(row.getId())));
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
    protected void validateForeignKey(Warehouse item, ImportValidationContext<Warehouse> context,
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
    protected Object getBatchUniqueValue(Warehouse item, ImportValidationContext<Warehouse> context) {
        if (item == null) {
            return null;
        }
        return key(item.getWarehouseCode(), item.getOrgCode());
    }

    /**
     * 获取重复数据提示中的业务字段名称。
     *
     * @return 唯一性规则名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "仓库编码和组织编码";
    }

    /**
     * 校验已有数据的唯一性，支持更新时回填主键。
     *
     * @param item 当前导入实体
     * @param context 当前批次校验上下文
     * @param errors 当前行错误集合
     */
    @Override
    protected void validateUniqueness(Warehouse item, ImportValidationContext<Warehouse> context,
                                      List<String> errors) {
        if (item == null) {
            return;
        }
        String id = context.getCache(EXISTING, String.class).get(key(item.getWarehouseCode(), item.getOrgCode()));
        if (id == null) {
            return;
        }
        if (context.updateSupport()) {
            item.setId(Long.valueOf(id));
        } else {
            errors.add("仓库编码和组织编码已存在");
        }
    }

    /**
     * 组合仓库业务唯一键。
     *
     * @param warehouseCode 仓库编码
     * @param orgCode       组织编码
     * @return 组合后的业务键
     */
    private String key(String warehouseCode, String orgCode) {
        return (warehouseCode == null ? "" : warehouseCode) + "\u0001" + (orgCode == null ? "" : orgCode);
    }

}
