package com.hk.demand.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.excel.converter.ExcelModelMapper;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.demand.convert.DemandConvert;
import com.hk.demand.domain.Demand;
import com.hk.demand.domain.excel.DemandExcel;
import com.hk.demand.service.IDemandService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 其他需求导入导出服务。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
@Service
public class DemandExcelService extends AbstractExcelService<DemandExcel, Demand, IDemandService, Void, Demand, Void, Void> {

    @Resource
    private IDemandService demandService;

    @Resource
    private DemandConvert demandConvert;

    /**
     * 获取持久化业务服务。
     *
     * @return 其他需求业务服务
     */
    @Override
    protected IDemandService getService() {
        return demandService;
    }

    /**
     * 获取导入导出业务编码。
     *
     * @return 业务编码
     */
    @Override
    public String getBusinessType() {
        return "demand";
    }

    /**
     * 获取工作表名称。
     *
     * @return 工作表名称
     */
    @Override
    public String getSheetName() {
        return "其他需求";
    }

    /**
     * 获取独立导入导出模型。
     *
     * @return 模型类型
     */
    @Override
    public Class<DemandExcel> getEntityClass() {
        return DemandExcel.class;
    }

    /**
     * 获取持久化实体类型。
     *
     * @return 实体类型
     */
    @Override
    protected Class<Demand> getPersistenceClass() {
        return Demand.class;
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
     * 转换独立导入模型。
     *
     * @param source 导入模型
     * @return 数据库实体
     */
    @Override
    protected Demand convertToPersistence(DemandExcel source) {
        return ExcelModelMapper.map(source, Demand.class);
    }

    /**
     * 转换独立导出模型。
     *
     * @param source 数据库实体
     * @return 导出模型
     */
    @Override
    protected DemandExcel convertToExcel(Demand source) {
        return ExcelModelMapper.map(source, DemandExcel.class);
    }

    /**
     * 分批预加载唯一编号，行校验不查询数据库。
     *
     * @param dataList       导入数据
     * @param updateSupport  是否支持更新
     * @param operName       操作人员
     * @param validationData 本次导入独享的强类型校验数据
     */
    @Override
    protected void prepareValidation(List<Demand> dataList, boolean updateSupport, String operName,
                                     ValidationData<Void, Demand, Void, Void> validationData) {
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
        Map<Object, Demand> existing = validationData.getExisting();
        List<String> codes = new ArrayList<>(codeSet);
        for (int offset = 0; offset < codes.size(); offset += BatchMapper.DEFAULT_BATCH_SIZE) {
            List<String> batch = codes.subList(offset, Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, codes.size()));
            for (Demand row : demandService.list(Wrappers.<Demand>lambdaQuery().in(Demand::getDemandRowId, batch))) {
                existing.put(normalize(row.getDemandRowId()), row);
            }
        }

    }

    /**
     * 校验必填、长度、数值精度和日期区间。
     *
     * @param item    导入实体
     * @param context 校验上下文
     * @param errors  当前行错误
     */
    @Override
    protected void validateFieldLegal(Demand item, ImportValidationContext<Demand, ValidationData<Void, Demand, Void, Void>> context, List<String> errors) {
        if (item.getStatus() == null || item.getStatus().isBlank()) {
            item.setStatus(CommonStatus.ENABLED.getCode());
        }
        validator.validate(demandConvert.toDto(item)).forEach(error -> errors.add(error.getMessage()));
    }

    /**
     * 获取当前业务的批内唯一性校验值，组合键沿用业务编码规范。
     *
     * @param item    导入实体
     * @param context 当前批次上下文
     * @return 唯一性校验值，不参与校验时返回空
     */
    @Override
    protected Object getBatchUniqueValue(Demand item, ImportValidationContext<Demand, ValidationData<Void, Demand, Void, Void>> context) {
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
    protected void validateUniqueness(Demand item, ImportValidationContext<Demand, ValidationData<Void, Demand, Void, Void>> context, List<String> errors) {
        Demand original = context.validationData().getExisting().get(normalize(item.getDemandRowId()));
        if (original != null) {
            if (context.updateSupport()) {
                item.setId(original.getId());
            } else {
                errors.add("需求行编号已存在");
            }
        }
    }

    /**
     * 统一业务编码的大小写及尾部空格比较。
     *
     * @param value 原始编码
     * @return 规范化编码
     */
    private String normalize(String value) {
        return value == null ? "" : value.stripTrailing().toLowerCase(Locale.ROOT);
    }
}
