package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.EquipmentConvert;
import com.hk.basicdata.domain.Equipment;
import com.hk.basicdata.domain.excel.EquipmentExcel;
import com.hk.basicdata.service.IEquipmentService;
import com.hk.common.core.excel.converter.ExcelModelMapper;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 设备信息 Excel 服务。
 *
 * @author hk
 * @date 2026-09-09 11:00:00
 */
@Service
public class EquipmentExcelService extends AbstractExcelService<EquipmentExcel, Equipment, IEquipmentService> {

    @Resource
    private IEquipmentService equipmentService;

    @Resource
    private EquipmentConvert equipmentConvert;

    @Override
    protected IEquipmentService getService() {
        return equipmentService;
    }

    @Override
    public String getBusinessType() {
        return "equipment";
    }

    @Override
    public String getSheetName() {
        return "设备数据";
    }

    @Override
    @SuppressWarnings("unchecked")
    public Class<EquipmentExcel> getEntityClass() {
        return EquipmentExcel.class;
    }

    @Override
    protected List<Equipment> selectPersistenceData(Equipment query) {
        return equipmentConvert.toEntityListFromVoList(equipmentService.selectEquipmentList(equipmentConvert.toDto(query)));
    }

    @Override
    protected Equipment convertToPersistence(EquipmentExcel source) {
        return ExcelModelMapper.map(source, Equipment.class);
    }

    @Override
    protected EquipmentExcel convertToExcel(Equipment source) {
        return ExcelModelMapper.map(source, EquipmentExcel.class);
    }

    @Override
    protected Class<Equipment> getPersistenceClass() {
        return Equipment.class;
    }

    @Override
    protected void prepareValidation(List<Equipment> dataList, boolean updateSupport, String operName,
                                     Map<String, Object> attributes) {
        Map<String, Long> existing = new HashMap<>();
        List<String> codes = dataList.stream().map(Equipment::getEquipmentCode)
                .filter(v -> v != null && !v.isBlank()).distinct().toList();
        if (!codes.isEmpty()) {
            equipmentService.list(Wrappers.<Equipment>lambdaQuery().in(Equipment::getEquipmentCode, codes))
                    .forEach(row -> existing.put(row.getEquipmentCode(), row.getId()));
        }
        attributes.put("existingEquipmentCodes", existing);
    }

    @Override
    protected void validateBatchUnique(Equipment item, ImportValidationContext<Equipment> context, List<String> errors) {
        if (item != null) {
            validateBatchUnique("equipmentCode", item.getEquipmentCode(), "设备编码", context, errors);
        }
    }

    @Override
    protected void validateUniqueness(Equipment item, ImportValidationContext<Equipment> context, List<String> errors) {
        if (item == null) {
            return;
        }
        @SuppressWarnings("unchecked")
        Map<String, Long> existing = (Map<String, Long>) context.getAttribute("existingEquipmentCodes");
        Long id = existing == null ? null : existing.get(item.getEquipmentCode());
        if (id == null) {
            return;
        }
        if (context.isUpdateSupport()) {
            item.setId(id);
        } else if (!id.equals(item.getId())) {
            errors.add("设备编码已存在");
        }
    }
}
