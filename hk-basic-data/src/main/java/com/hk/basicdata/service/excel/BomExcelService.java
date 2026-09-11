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

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 标准BOM数据 Excel 服务。
 *
 * @author hk
 * @date 2026-09-09 11:00:00
 */
@Service
public class BomExcelService extends AbstractExcelService<BomExcel, Bom, IBomService> {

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
                                     Map<String, Object> attributes) {
        Map<String, Long> existing = new HashMap<>();
        List<String> materials = dataList.stream().map(Bom::getMaterialCode).filter(v -> v != null && !v.isBlank()).distinct().toList();
        List<String> parents = dataList.stream().map(Bom::getParentMaterialCode).filter(v -> v != null && !v.isBlank()).distinct().toList();
        if (!materials.isEmpty() && !parents.isEmpty()) {
            bomService.list(Wrappers.<Bom>lambdaQuery().in(Bom::getMaterialCode, materials)
                    .in(Bom::getParentMaterialCode, parents)).forEach(row ->
                    existing.put(key(row.getMaterialCode(), row.getParentMaterialCode(), row.getVersion()), row.getId()));
        }
        attributes.put("existingBomKeys", existing);
    }

    @Override
    protected void validateBatchUnique(Bom item, ImportValidationContext<Bom> context, List<String> errors) {
        if (item != null) {
            validateBatchUnique("bomKey", key(item.getMaterialCode(), item.getParentMaterialCode(), item.getVersion()),
                    "物料编码、父件编码和版本号", context, errors);
        }
    }

    @Override
    protected void validateUniqueness(Bom item, ImportValidationContext<Bom> context, List<String> errors) {
        if (item == null) {
            return;
        }
        @SuppressWarnings("unchecked")
        Map<String, Long> existing = (Map<String, Long>) context.getAttribute("existingBomKeys");
        Long id = existing == null ? null : existing.get(key(item.getMaterialCode(), item.getParentMaterialCode(), item.getVersion()));
        if (id == null) {
            return;
        }
        if (context.isUpdateSupport()) {
            item.setId(id);
        } else if (!id.equals(item.getId())) {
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
