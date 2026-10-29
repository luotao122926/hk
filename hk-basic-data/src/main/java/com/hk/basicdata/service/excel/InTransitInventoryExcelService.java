package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.InTransitInventoryConvert;
import com.hk.basicdata.domain.InTransitInventory;
import com.hk.basicdata.domain.PlanUnit;
import com.hk.basicdata.domain.excel.InTransitInventoryExcel;
import com.hk.basicdata.mapper.PlanUnitMapper;
import com.hk.basicdata.service.IInTransitInventoryService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.excel.converter.ExcelModelMapper;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 在途库存导入导出服务。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
@Service
public class InTransitInventoryExcelService extends AbstractExcelService<InTransitInventoryExcel, InTransitInventory, IInTransitInventoryService, PlanUnit, Void, Void, Void> {

    @Resource
    private IInTransitInventoryService inTransitInventoryService;

    @Resource
    private InTransitInventoryConvert inTransitInventoryConvert;

    @Resource
    private PlanUnitMapper planUnitMapper;

    /**
     * 获取持久化业务服务。
     *
     * @return 在途库存业务服务
     */
    @Override
    protected IInTransitInventoryService getService() {
        return inTransitInventoryService;
    }

    /**
     * 获取导入导出业务编码。
     *
     * @return 业务编码
     */
    @Override
    public String getBusinessType() {
        return "inTransitInventory";
    }

    /**
     * 获取工作表名称。
     *
     * @return 工作表名称
     */
    @Override
    public String getSheetName() {
        return "在途库存";
    }

    /**
     * 获取独立导入导出模型。
     *
     * @return 模型类型
     */
    @Override
    public Class<InTransitInventoryExcel> getEntityClass() {
        return InTransitInventoryExcel.class;
    }

    /**
     * 获取持久化实体类型。
     *
     * @return 实体类型
     */
    @Override
    protected Class<InTransitInventory> getPersistenceClass() {
        return InTransitInventory.class;
    }

    /**
     * 按页面数据权限查询导出数据。
     *
     * @param query 查询条件
     * @return 导出数据
     */
    @Override
    protected List<InTransitInventory> selectPersistenceData(InTransitInventory query) {
        return inTransitInventoryConvert.toEntityListFromVoList(
                inTransitInventoryService.selectInTransitInventoryList(inTransitInventoryConvert.toDto(query)));
    }

    /**
     * 转换独立导入模型。
     *
     * @param source 导入模型
     * @return 数据库实体
     */
    @Override
    protected InTransitInventory convertToPersistence(InTransitInventoryExcel source) {
        return ExcelModelMapper.map(source, InTransitInventory.class);
    }

    /**
     * 转换独立导出模型。
     *
     * @param source 数据库实体
     * @return 导出模型
     */
    @Override
    protected InTransitInventoryExcel convertToExcel(InTransitInventory source) {
        return ExcelModelMapper.map(source, InTransitInventoryExcel.class);
    }

    /**
     * 分批预加载已有记录和关联数据，逐行校验不访问数据库。
     *
     * @param dataList       导入数据
     * @param updateSupport  是否支持更新
     * @param operName       操作人员
     * @param validationData 本次导入独享的强类型校验数据
     */
    @Override
    protected void prepareValidation(List<InTransitInventory> dataList, boolean updateSupport, String operName,
                                     ValidationData<PlanUnit, Void, Void, Void> validationData) {
        Set<Long> unitIds = new LinkedHashSet<>();
        for (InTransitInventory row : dataList) {
            if (row.getPlanUnitId() != null) {
                unitIds.add(row.getPlanUnitId());
            }
        }
        Map<Object, PlanUnit> units = validationData.getSources();
        List<Long> codes = new ArrayList<>(unitIds);
        if (updateSupport) {
            throw new ServiceException("该业务没有唯一业务行编号，仅支持新增导入，请通过编辑修改已有记录");
        }
        for (int offset = 0; offset < codes.size(); offset += BatchMapper.DEFAULT_BATCH_SIZE) {
            List<Long> batch = codes.subList(offset, Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, codes.size()));
            for (PlanUnit row : planUnitMapper.selectList(Wrappers.<PlanUnit>lambdaQuery().in(PlanUnit::getId, batch))) {
                units.put(row.getId(), row);
            }
        }

        for (InTransitInventory row : dataList) {
            PlanUnit unit = units.get(row.getPlanUnitId());
            if (unit != null) {
                row.setPlanUnitId(unit.getId());
                row.setItemId(unit.getItemId());
                row.setItemCode(unit.getItemCode());
                row.setItemName(unit.getItemName());
                row.setPlanLocationId(unit.getPlanLocationId());
                row.setPlanLocationCode(unit.getPlanLocationCode());
                row.setPlanLocationName(unit.getPlanLocationName());
            }
        }
    }

    /**
     * 校验字段长度、枚举、数量和跨字段规则。
     *
     * @param item    导入实体
     * @param context 校验上下文
     * @param errors  当前行错误
     */
    @Override
    protected void validateFieldLegal(InTransitInventory item, ImportValidationContext<InTransitInventory, ValidationData<PlanUnit, Void, Void, Void>> context, List<String> errors) {
        if (item.getStatus() == null || item.getStatus().isBlank()) {
            item.setStatus(CommonStatus.ENABLED.getCode());
        }
        validator.validate(inTransitInventoryConvert.toDto(item)).forEach(error -> errors.add(error.getMessage()));
    }

    /**
     * 校验外键并按来源填充关联快照。
     *
     * @param item    导入实体
     * @param context 校验上下文
     * @param errors  当前行错误
     */
    @Override
    protected void validateForeignKey(InTransitInventory item, ImportValidationContext<InTransitInventory, ValidationData<PlanUnit, Void, Void, Void>> context, List<String> errors) {
        PlanUnit source = context.validationData().getSources().get(item.getPlanUnitId());
        if (source == null) {
            errors.add("计划单元标识不存在");
        }
    }

    /**
     * 统一业务编码大小写及尾部空格。
     *
     * @param value 原始编码
     * @return 规范化编码
     */
    private String normalize(String value) {
        return value == null ? "" : value.stripTrailing().toLowerCase(Locale.ROOT);
    }
}
