package com.hk.basicdata.material.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.material.convert.BomConvert;
import com.hk.basicdata.material.domain.Bom;
import com.hk.basicdata.material.domain.excel.BomExcel;
import com.hk.basicdata.material.service.IBomService;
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

/**
 * 标准BOM数据 Excel 服务。
 *
 * @author hk
 * @date 2026-10-30 10:30:00
 */
@Service
public class BomExcelService extends AbstractExcelService<BomExcel, Bom> {

    @Resource
    private IBomService bomService;

    private final BomConvert bomConvert;

    /**
     * 注册标准BOM数据导入导出业务。
     *
     * @param bomService 业务持久化服务
     * @param bomConvert 业务对象转换器
     */
    public BomExcelService(IBomService bomService, BomConvert bomConvert) {
        super(bomService, "bom", "标准BOM数据", bomConvert::toDto);
        this.bomService = bomService;
        this.bomConvert = bomConvert;
    }

    /**
     * 按业务查询及数据权限获取待导出的数据。
     *
     * @param query 导出查询条件
     * @return 待导出的持久化数据集合
     */
    @Override
    protected List<Bom> selectPersistenceData(Bom query) {
        return bomConvert.toEntityListFromVoList(bomService.selectBomList(bomConvert.toDto(query)));
    }

    /**
     * 批量预加载当前导入所需的唯一性和关联数据，逐行校验仅读取本批次缓存。
     *
     * @param context 父类创建的当前导入批次上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<Bom> context) {
        List<Bom> dataList = context.dataList();
        Map<String, String> existing = context.getCache(EXISTING, String.class);
        Set<String> materials = new LinkedHashSet<>();
        Set<String> parents = new LinkedHashSet<>();
        for (Bom row : dataList) {
            if (row.getMaterialCode() != null && !row.getMaterialCode().isBlank()) {
                materials.add(row.getMaterialCode());
            }
            if (row.getParentMaterialCode() != null && !row.getParentMaterialCode().isBlank()) {
                parents.add(row.getParentMaterialCode());
            }
        }
        if (!materials.isEmpty() && !parents.isEmpty()) {
            bomService.list(Wrappers.<Bom>lambdaQuery().in(Bom::getMaterialCode, materials)
                    .in(Bom::getParentMaterialCode, parents)).forEach(row ->
                    existing.put(key(row.getMaterialCode(), row.getParentMaterialCode(), row.getVersion()), String.valueOf(row.getId())));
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
    protected Object getBatchUniqueValue(Bom item, ImportValidationContext<Bom> context) {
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
