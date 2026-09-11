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

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 仓库信息 Excel 服务。
 *
 * @author hk
 * @date 2026-09-09 11:00:00
 */
@Service
public class WarehouseExcelService extends AbstractExcelService<WarehouseExcel, Warehouse, IWarehouseService> {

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
    @SuppressWarnings("unchecked")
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

    @Override
    protected void prepareValidation(List<Warehouse> dataList, boolean updateSupport, String operName,
                                     Map<String, Object> attributes) {
        List<String> orgCodes = dataList.stream().map(Warehouse::getOrgCode)
                .filter(code -> code != null && !code.isBlank()).distinct().toList();
        Map<String, Organization> organizations = new HashMap<>();
        if (!orgCodes.isEmpty()) {
            organizationService.list(Wrappers.<Organization>lambdaQuery().in(Organization::getOrgCode, orgCodes))
                    .forEach(org -> organizations.put(org.getOrgCode(), org));
        }
        List<String> warehouseCodes = dataList.stream().map(Warehouse::getWarehouseCode)
                .filter(code -> code != null && !code.isBlank()).distinct().toList();
        Map<String, Long> existing = new HashMap<>();
        if (!warehouseCodes.isEmpty() && !orgCodes.isEmpty()) {
            warehouseService.list(Wrappers.<Warehouse>lambdaQuery().in(Warehouse::getWarehouseCode, warehouseCodes)
                            .in(Warehouse::getOrgCode, orgCodes))
                    .forEach(row -> existing.put(key(row.getWarehouseCode(), row.getOrgCode()), row.getId()));
        }
        attributes.put("organizations", organizations);
        attributes.put("existingWarehouses", existing);
    }

    @Override
    protected void validateForeignKey(Warehouse item, ImportValidationContext<Warehouse> context,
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
    protected void validateBatchUnique(Warehouse item, ImportValidationContext<Warehouse> context,
                                       List<String> errors) {
        if (item != null) {
            validateBatchUnique("warehouseKey", key(item.getWarehouseCode(), item.getOrgCode()),
                    "仓库编码和组织编码", context, errors);
        }
    }

    @Override
    protected void validateUniqueness(Warehouse item, ImportValidationContext<Warehouse> context,
                                      List<String> errors) {
        if (item == null) {
            return;
        }
        @SuppressWarnings("unchecked")
        Map<String, Long> existing = (Map<String, Long>) context.getAttribute("existingWarehouses");
        Long id = existing == null ? null : existing.get(key(item.getWarehouseCode(), item.getOrgCode()));
        if (id == null) {
            return;
        }
        if (context.isUpdateSupport()) {
            item.setId(id);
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
