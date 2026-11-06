package com.hk.basicdata.inventory.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.inventory.convert.InTransitInventoryConvert;
import com.hk.basicdata.inventory.domain.InTransitInventory;
import com.hk.basicdata.planning.domain.PlanUnit;
import com.hk.basicdata.inventory.domain.excel.InTransitInventoryExcel;
import com.hk.basicdata.planning.mapper.PlanUnitMapper;
import com.hk.basicdata.inventory.service.IInTransitInventoryService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.datasource.utils.BatchQueryUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.SOURCES;

/**
 * 在途库存导入导出服务。
 *
 * @author hk
 * @date 2026-10-30 10:30:00
 */
@Service
public class InTransitInventoryExcelService extends AbstractExcelService<InTransitInventoryExcel, InTransitInventory> {

    @Resource
    private IInTransitInventoryService inTransitInventoryService;

    private final InTransitInventoryConvert inTransitInventoryConvert;

    @Resource
    private PlanUnitMapper planUnitMapper;

    /**
     * 注册在途库存导入导出业务。
     *
     * @param inTransitInventoryService 业务持久化服务
     * @param inTransitInventoryConvert 业务对象转换器
     */
    public InTransitInventoryExcelService(IInTransitInventoryService inTransitInventoryService, InTransitInventoryConvert inTransitInventoryConvert) {
        super(inTransitInventoryService, "inTransitInventory", "在途库存", inTransitInventoryConvert::toDto);
        this.inTransitInventoryService = inTransitInventoryService;
        this.inTransitInventoryConvert = inTransitInventoryConvert;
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
     * 批量预加载当前导入所需的唯一性和关联数据，逐行校验仅读取本批次缓存。
     *
     * @param context 父类创建的当前导入批次上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<InTransitInventory> context) {
        List<InTransitInventory> dataList = context.dataList();
        Set<Long> unitIds = new LinkedHashSet<>();
        for (InTransitInventory row : dataList) {
            if (row.getPlanUnitId() != null) {
                unitIds.add(row.getPlanUnitId());
            }
        }
        Map<String, PlanUnit> units = context.getCache(SOURCES, PlanUnit.class);
        List<Long> codes = new ArrayList<>(unitIds);
        if (context.updateSupport()) {
            throw new ServiceException("该业务没有唯一业务行编号，仅支持新增导入，请通过编辑修改已有记录");
        }
        BatchQueryUtils.query(codes, batch -> planUnitMapper.selectList(
                Wrappers.<PlanUnit>lambdaQuery().in(PlanUnit::getId, batch)))
                .forEach(row -> units.put(String.valueOf(row.getId()), row));

        for (InTransitInventory row : dataList) {
            PlanUnit unit = context.getCache(SOURCES, PlanUnit.class).get(String.valueOf(row.getPlanUnitId()));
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
     * 校验外键并按来源填充关联快照。
     *
     * @param item    导入实体
     * @param context 校验上下文
     * @param errors  当前行错误
     */
    @Override
    protected void validateForeignKey(InTransitInventory item, ImportValidationContext<InTransitInventory> context, List<String> errors) {
        PlanUnit source = context.getCache(SOURCES, PlanUnit.class).get(String.valueOf(item.getPlanUnitId()));
        if (source == null) {
            errors.add("计划单元标识不存在");
        }
    }

}
