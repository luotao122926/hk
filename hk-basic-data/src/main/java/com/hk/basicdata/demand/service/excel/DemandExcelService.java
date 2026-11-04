package com.hk.basicdata.demand.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.datasource.utils.BatchQueryUtils;
import com.hk.basicdata.demand.convert.DemandConvert;
import com.hk.basicdata.demand.domain.Demand;
import com.hk.basicdata.demand.domain.excel.DemandExcel;
import com.hk.basicdata.demand.service.IDemandService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;

/**
 * 其他需求导入导出服务。
 *
 * @author hk
 * @date 2026-10-30 10:30:00
 */
@Service
public class DemandExcelService extends AbstractExcelService<DemandExcel, Demand> {

    @Resource
    private IDemandService demandService;

    private final DemandConvert demandConvert;

    /**
     * 注册其他需求导入导出业务。
     *
     * @param demandService 业务持久化服务
     * @param demandConvert 业务对象转换器
     */
    public DemandExcelService(IDemandService demandService, DemandConvert demandConvert) {
        super(demandService, "demand", "其他需求", demandConvert::toDto);
        this.demandService = demandService;
        this.demandConvert = demandConvert;
    }

    /**
     * 按页面数据权限查询导出数据。
     *
     * @param query 查询条件
     * @return 导出数据
     */
    @Override
    protected List<Demand> selectPersistenceData(Demand query) {
        return demandConvert.toEntityListFromVoList(
                demandService.selectDemandList(demandConvert.toDto(query)));
    }

    /**
     * 批量预加载当前导入所需的唯一性和关联数据，逐行校验仅读取本批次缓存。
     *
     * @param context 父类创建的当前导入批次上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<Demand> context) {
        List<Demand> dataList = context.dataList();
        Set<String> codeSet = new LinkedHashSet<>();
        for (Demand row : dataList) {
            if (row != null) {
                if (row.getDemandRowId() == null || row.getDemandRowId().isBlank()) {
                    row.setDemandRowId(UUID.randomUUID().toString().replace("-", "").substring(0, 20));
                }
                if (row.getDemandRowId() != null && !row.getDemandRowId().isBlank()) {
                    codeSet.add(row.getDemandRowId());
                }
            }
        }
        Map<String, Demand> existing = context.getCache(EXISTING, Demand.class);
        List<String> codes = new ArrayList<>(codeSet);
        BatchQueryUtils.query(codes, batch -> demandService.list(
                Wrappers.<Demand>lambdaQuery().in(Demand::getDemandRowId, batch)))
                .forEach(row -> existing.put(normalize(row.getDemandRowId()), row));
    }

    /**
     * 获取当前业务的批内唯一性校验值，组合键沿用业务编码规范。
     *
     * @param item    导入实体
     * @param context 当前批次上下文
     * @return 唯一性校验值，不参与校验时返回空
     */
    @Override
    protected Object getBatchUniqueValue(Demand item, ImportValidationContext<Demand> context) {
        if (item == null) {
            return null;
        }
        return normalize(item.getDemandRowId());
    }

    /**
     * 获取重复数据提示中的业务字段名称。
     *
     * @return 唯一性规则名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "需求行编号";
    }

    /**
     * 独立校验数据库唯一性，支持更新时回填主键。
     *
     * @param item    导入实体
     * @param context 校验上下文
     * @param errors  当前行错误
     */
    @Override
    protected void validateUniqueness(Demand item, ImportValidationContext<Demand> context, List<String> errors) {
        Demand original = context.getCache(EXISTING, Demand.class).get(normalize(item.getDemandRowId()));
        if (original != null) {
            if (context.updateSupport()) {
                item.setId(original.getId());
            } else {
                errors.add("需求行编号已存在");
            }
        }
    }

}
