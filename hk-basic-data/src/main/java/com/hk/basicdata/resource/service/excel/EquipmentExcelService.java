package com.hk.basicdata.resource.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.resource.convert.EquipmentConvert;
import com.hk.basicdata.resource.domain.Equipment;
import com.hk.basicdata.resource.domain.excel.EquipmentExcel;
import com.hk.basicdata.resource.service.IEquipmentService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;

/**
 * 设备信息 Excel 服务。
 *
 * @author hk
 * @date 2026-10-30 10:30:00
 */
@Service
public class EquipmentExcelService extends AbstractExcelService<EquipmentExcel, Equipment> {

    @Resource
    private IEquipmentService equipmentService;

    private final EquipmentConvert equipmentConvert;

    /**
     * 注册设备数据导入导出业务。
     *
     * @param equipmentService 业务持久化服务
     * @param equipmentConvert 业务对象转换器
     */
    public EquipmentExcelService(IEquipmentService equipmentService, EquipmentConvert equipmentConvert) {
        super(equipmentService, "equipment", "设备数据", equipmentConvert::toDto);
        this.equipmentService = equipmentService;
        this.equipmentConvert = equipmentConvert;
    }

    /**
     * 按业务查询及数据权限获取待导出的数据。
     *
     * @param query 导出查询条件
     * @return 待导出的持久化数据集合
     */
    @Override
    protected List<Equipment> selectPersistenceData(Equipment query) {
        return equipmentConvert.toEntityListFromVoList(equipmentService.selectEquipmentList(equipmentConvert.toDto(query)));
    }

    /**
     * 批量预加载当前导入所需的唯一性和关联数据，逐行校验仅读取本批次缓存。
     *
     * @param context 父类创建的当前导入批次上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<Equipment> context) {
        List<Equipment> dataList = context.dataList();
        Map<String, String> existing = context.getCache(EXISTING, String.class);
        List<String> codes = dataList.stream().map(Equipment::getEquipmentCode)
                .filter(v -> v != null && !v.isBlank()).distinct().toList();
        if (!codes.isEmpty()) {
            equipmentService.list(Wrappers.<Equipment>lambdaQuery().in(Equipment::getEquipmentCode, codes))
                    .forEach(row -> existing.put(row.getEquipmentCode(), String.valueOf(row.getId())));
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

}
