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
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;

/**
 * 设备信息 Excel 服务。
 *
 * @author hk
 * @date 2026-09-09 11:00:00
 */
@Service
public class EquipmentExcelService extends AbstractExcelService<EquipmentExcel, Equipment> {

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

    /**
     * 批量准备关联数据和唯一性校验索引，逐行校验时只读取本批次数据。
     *
     * @param dataList 导入实体集合
     * @param updateSupport 是否支持更新
     * @param operName 操作人
     * @return 本次导入独享的业务校验数据
     */
    @Override
    protected ImportValidationContext<Equipment> prepareValidation(List<Equipment> dataList, boolean updateSupport, String operName) {
        ImportValidationContext<Equipment> validationData = new ImportValidationContext<>(0, updateSupport, operName, dataList);
        Map<String, String> existing = validationData.getCache(EXISTING, String.class);
        List<String> codes = dataList.stream().map(Equipment::getEquipmentCode)
                .filter(v -> v != null && !v.isBlank()).distinct().toList();
        if (!codes.isEmpty()) {
            equipmentService.list(Wrappers.<Equipment>lambdaQuery().in(Equipment::getEquipmentCode, codes))
                    .forEach(row -> existing.put(row.getEquipmentCode(), String.valueOf(row.getId())));
        }
        return validationData;
    }

    /**
     * 获取当前业务的批内唯一性校验值，组合键沿用业务编码规范。
     *
     * @param item    导入实体
     * @param context 当前批次上下文
     * @return 唯一性校验值，不参与校验时返回空
     */
    @Override
    protected Object getBatchUniqueValue(Equipment item, ImportValidationContext<Equipment> context) {
        if (item == null) {
            return null;
        }
        return item.getEquipmentCode();
    }

    /**
     * 获取重复数据提示中的业务字段名称。
     *
     * @return 唯一性规则名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "设备编码";
    }

    /**
     * 校验已有数据的唯一性，支持更新时回填主键。
     *
     * @param item 当前导入实体
     * @param context 当前批次校验上下文
     * @param errors 当前行错误集合
     */
    @Override
    protected void validateUniqueness(Equipment item, ImportValidationContext<Equipment> context, List<String> errors) {
        if (item == null) {
            return;
        }
        String id = context.getCache(EXISTING, String.class).get(item.getEquipmentCode());
        if (id == null) {
            return;
        }
        if (context.updateSupport()) {
            item.setId(Long.valueOf(id));
        } else {
            errors.add("设备编码已存在");
        }
    }

}
