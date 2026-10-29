package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.BomConvert;
import com.hk.basicdata.domain.Bom;
import com.hk.basicdata.domain.excel.BomExcel;
import com.hk.basicdata.service.IBomService;
import com.hk.common.core.excel.converter.ExcelModelMapper;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.core.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 标准BOM数据 Excel 服务。
 *
 * @author hk
 * @date 2026-09-09 11:00:00
 */
@Service
public class BomExcelService extends AbstractExcelService<BomExcel, Bom, IBomService, Void, Long, Void, Void> {

    @Resource
    private IBomService bomService;

    @Resource
    private BomConvert bomConvert;

    @Override
    protected IBomService getService() {
        return bomService;
    }

    @Override
    public String getBusinessType() {
        return "bom";
    }

    @Override
    public String getSheetName() {
        return "标准BOM数据";
    }

    @Override
    public Class<BomExcel> getEntityClass() {
        return BomExcel.class;
    }

    @Override
    protected List<Bom> selectPersistenceData(Bom query) {
        return bomConvert.toEntityListFromVoList(bomService.selectBomList(bomConvert.toDto(query)));
    }

    @Override
    protected Bom convertToPersistence(BomExcel source) {
        return ExcelModelMapper.map(source, Bom.class);
    }

    @Override
    protected BomExcel convertToExcel(Bom source) {
        return ExcelModelMapper.map(source, BomExcel.class);
    }

    @Override
    protected Class<Bom> getPersistenceClass() {
        return Bom.class;
    }

    @Override
    protected void prepareValidation(List<Bom> dataList, boolean updateSupport, String operName,
                                     ValidationData<Void, Long, Void, Void> validationData) {
        Map<Object, Long> existing = validationData.getExisting();
        List<String> materials = dataList.stream().map(Bom::getMaterialCode).filter(v -> v != null && !v.isBlank()).distinct().toList();
        List<String> parents = dataList.stream().map(Bom::getParentMaterialCode).filter(v -> v != null && !v.isBlank()).distinct().toList();
        if (!materials.isEmpty() && !parents.isEmpty()) {
            bomService.list(Wrappers.<Bom>lambdaQuery().in(Bom::getMaterialCode, materials)
                    .in(Bom::getParentMaterialCode, parents)).forEach(row ->
                    existing.put(key(row.getMaterialCode(), row.getParentMaterialCode(), row.getVersion()), row.getId()));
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
    protected Object getBatchUniqueValue(Bom item, ImportValidationContext<Bom, ValidationData<Void, Long, Void, Void>> context) {
        if (item == null) {
            return null;
        }
        return key(item.getMaterialCode(), item.getParentMaterialCode(), item.getVersion());
    }

    /**
     * 获取重复数据提示中的业务字段名称。
     *
     * @return 唯一性规则名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "物料编码、父件编码和版本号";
    }

    @Override
    protected void validateUniqueness(Bom item, ImportValidationContext<Bom, ValidationData<Void, Long, Void, Void>> context, List<String> errors) {
        if (item == null) {
            return;
        }
        Long id = context.validationData().getExisting().get(key(item.getMaterialCode(), item.getParentMaterialCode(), item.getVersion()));
        if (id == null) {
            return;
        }
        if (context.updateSupport()) {
            item.setId(id);
        } else {
            errors.add("物料编码、父件编码和版本号已存在");
        }
    }

    /**
     * 组合BOM业务唯一键。
     *
     * @param materialCode       物料编码
     * @param parentMaterialCode 父件编码
     * @param version            版本号
     * @return 组合后的业务键
     */
    private String key(String materialCode, String parentMaterialCode, String version) {
        return String.join("\u0001", StringUtils.defaultString(materialCode),
                StringUtils.defaultString(parentMaterialCode), StringUtils.defaultString(version));
    }
}
