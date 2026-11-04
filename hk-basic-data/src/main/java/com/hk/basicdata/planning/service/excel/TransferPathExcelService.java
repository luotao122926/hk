package com.hk.basicdata.planning.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.planning.convert.TransferPathConvert;
import com.hk.basicdata.material.domain.Item;
import com.hk.basicdata.planning.domain.PlanLocation;
import com.hk.basicdata.planning.domain.TransferPath;
import com.hk.basicdata.planning.domain.excel.TransferPathExcel;
import com.hk.basicdata.material.mapper.ItemMapper;
import com.hk.basicdata.planning.mapper.PlanLocationMapper;
import com.hk.basicdata.planning.service.ITransferPathService;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.datasource.utils.BatchQueryUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import static com.hk.common.core.excel.importer.model.ImportValidationContext.REFERENCES;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.SOURCES;

/**
 * 转运路径导入导出，按批次查询关联数据，导入仅新增。
 *
 * @author hk
 * @date 2026-10-30 15:43:46
 */
@Service
public class TransferPathExcelService extends AbstractExcelService<TransferPathExcel, TransferPath> {

    private final ITransferPathService businessService;

    private final TransferPathConvert converter;

    @Resource
    private ItemMapper itemMapper;

    @Resource
    private PlanLocationMapper locationMapper;

    /**
     * 注册独立导入导出模型及 DTO 字段校验。
     *
     * @param businessService 业务持久化服务
     * @param converter 业务转换器
     */
    public TransferPathExcelService(ITransferPathService businessService, TransferPathConvert converter) {
        super(businessService, "transferPath", "转运路径", converter::toDto);
        this.businessService = businessService;
        this.converter = converter;
    }

    /**
     * 按主列表的页面数据权限导出。
     *
     * @param query 导出条件
     * @return 持久化模型集合
     */
    @Override
    protected List<TransferPath> selectPersistenceData(TransferPath query) {
        return converter.toEntityListFromVoList(businessService.selectTransferPathList(converter.toDto(query)));
    }

    /**
     * 合并来源与终点编码后一次批量查询地点，再填充所有关联快照。
     * 缓存归属于本次导入，逐行校验不访问数据库。
     *
     * @param context 当前导入上下文
     * @throws ServiceException 请求导入更新时抛出
     */
    @Override
    protected void prepareValidation(ImportValidationContext<TransferPath> context) {
        if (context.updateSupport()) {
            throw new ServiceException("转运路径仅支持新增导入");
        }
        Set<String> itemCodes = new LinkedHashSet<>();
        Set<String> locationCodes = new LinkedHashSet<>();
        for (TransferPath row : context.dataList()) {
            if (row.getItemCode() != null && !row.getItemCode().isBlank()) {
                itemCodes.add(row.getItemCode());
            }
            if (row.getFromPlanLocation() != null && !row.getFromPlanLocation().isBlank()) {
                locationCodes.add(row.getFromPlanLocation());
            }
            if (row.getToPlanLocation() != null && !row.getToPlanLocation().isBlank()) {
                locationCodes.add(row.getToPlanLocation());
            }
        }
        Map<String, Item> items = context.getCache(SOURCES, Item.class);
        BatchQueryUtils.query(itemCodes, batch -> itemMapper.selectList(Wrappers.<Item>lambdaQuery()
                        .in(Item::getItemCode, batch)))
                .forEach(item -> items.put(normalize(item.getItemCode()), item));
        Map<String, PlanLocation> locations = context.getCache(REFERENCES, PlanLocation.class);
        BatchQueryUtils.query(locationCodes, batch -> locationMapper.selectList(Wrappers.<PlanLocation>lambdaQuery()
                        .in(PlanLocation::getPlanLocationCode, batch)))
                .forEach(location -> locations.put(normalize(location.getPlanLocationCode()), location));
        for (TransferPath row : context.dataList()) {
            Item item = items.get(normalize(row.getItemCode()));
            row.setItemId(item == null ? null : item.getId());
            row.setItemName(item == null ? null : item.getItemName());
            if (item != null) {
                row.setItemCode(item.getItemCode());
            }
            PlanLocation from = locations.get(normalize(row.getFromPlanLocation()));
            row.setFromPlanLocationId(from == null ? null : from.getId());
            row.setFromPlanLocationName(from == null ? null : from.getLocationName());
            if (from != null) {
                row.setFromPlanLocation(from.getPlanLocationCode());
            }
            PlanLocation to = locations.get(normalize(row.getToPlanLocation()));
            row.setToPlanLocationId(to == null ? null : to.getId());
            row.setToPlanLocationName(to == null ? null : to.getLocationName());
            if (to != null) {
                row.setToPlanLocation(to.getPlanLocationCode());
            }
        }
    }

    /**
     * 使用批次缓存校验关联，并通过真实地点标识禁止自转运。
     *
     * @param item 当前行
     * @param context 当前导入上下文
     * @param errors 当前行错误集合
     */
    @Override
    protected void validateForeignKey(TransferPath item, ImportValidationContext<TransferPath> context,
                                      List<String> errors) {
        if (!context.getCache(SOURCES, Item.class).containsKey(normalize(item.getItemCode()))) {
            errors.add("物料编码不存在");
        }
        Map<String, PlanLocation> locations = context.getCache(REFERENCES, PlanLocation.class);
        PlanLocation from = locations.get(normalize(item.getFromPlanLocation()));
        PlanLocation to = locations.get(normalize(item.getToPlanLocation()));
        if (from == null) {
            errors.add("来源计划地点不存在");
        }
        if (to == null) {
            errors.add("终点计划地点不存在");
        }
        if (from != null && to != null && Objects.equals(from.getId(), to.getId())) {
            errors.add("来源计划地点与终点计划地点不能相同");
        }
    }
}
