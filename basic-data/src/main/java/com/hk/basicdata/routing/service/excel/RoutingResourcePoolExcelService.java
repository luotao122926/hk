package com.hk.basicdata.routing.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.routing.convert.RoutingResourcePoolConvert;
import com.hk.basicdata.routing.domain.RoutingResourcePool;
import com.hk.basicdata.routing.domain.dto.RoutingResourcePoolDTO;
import com.hk.basicdata.routing.domain.excel.RoutingResourcePoolExcel;
import com.hk.basicdata.routing.service.IRoutingResourcePoolService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.datasource.utils.BatchQueryUtils;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import com.hk.basicdata.routing.domain.Routing;
import com.hk.basicdata.routing.mapper.RoutingMapper;
import com.hk.basicdata.resource.domain.ResourcePool;
import com.hk.basicdata.resource.mapper.ResourcePoolMapper;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;

/**
 * 工序资源池导入导出，按工序与资源池组合覆盖更新。
 *
 * @author hk
 * @date 2026-11-16 15:54:45
 */
@Service
public class RoutingResourcePoolExcelService extends AbstractExcelService<RoutingResourcePoolExcel, RoutingResourcePool> {

    @Resource
    private RoutingMapper routingMapper;

    @Resource
    private ResourcePoolMapper resourcePoolMapper;

    private final IRoutingResourcePoolService routingResourcePoolService;

    private final RoutingResourcePoolConvert routingResourcePoolConvert;

    /**
     * 注册工序资源池关联导入导出策略。
     *
     * @param routingResourcePoolService 工序资源池关联业务服务
     * @param routingResourcePoolConvert 模型转换器
     */
    public RoutingResourcePoolExcelService(IRoutingResourcePoolService routingResourcePoolService, RoutingResourcePoolConvert routingResourcePoolConvert) {
        super(routingResourcePoolService, "routingResourcePool", "工序资源池", routingResourcePoolConvert::toDto);
        this.routingResourcePoolService = routingResourcePoolService;
        this.routingResourcePoolConvert = routingResourcePoolConvert;
    }

    /**
     * 批量预取唯一关联、资源池及工序，当前批次内完成关联解析。
     *
     * @param context 当前导入批次
     */
    @Override
    protected void prepareValidation(ImportValidationContext<RoutingResourcePool> context) {
        List<String> poolCodes = context.dataList().stream().filter(Objects::nonNull).map(RoutingResourcePool::getPoolCode)
                .filter(value -> value != null && !value.isBlank()).distinct().toList();
        var existing = context.getCache(EXISTING, String.class);
        BatchQueryUtils.query(poolCodes, batch -> routingResourcePoolService.list(
                Wrappers.<RoutingResourcePool>lambdaQuery().in(RoutingResourcePool::getPoolCode, batch)))
                .forEach(row -> existing.put(associationKey(row), String.valueOf(row.getId())));
        var pools = context.getCache("pools", ResourcePool.class);
        BatchQueryUtils.query(poolCodes, batch -> resourcePoolMapper.selectList(
                Wrappers.<ResourcePool>lambdaQuery().in(ResourcePool::getPoolCode, batch)))
                .forEach(row -> pools.put(normalizeCode(row.getPoolCode()), row));
        List<String> codes = context.dataList().stream().filter(Objects::nonNull).map(RoutingResourcePool::getRoutingCode)
                .filter(value -> value != null && !value.isBlank()).distinct().toList();
        var routingList = context.getCache("routingList", Routing.class);
        BatchQueryUtils.query(codes, batch -> routingMapper.selectList(
                Wrappers.<Routing>lambdaQuery().in(Routing::getRoutingCode, batch)))
                .forEach(row -> routingList.put(normalizeCode(row.getRoutingCode()), row));
        for (RoutingResourcePool row : context.dataList()) {
            if (row == null) continue;
            Routing routing = routingList.get(normalizeCode(row.getRoutingCode()));
            row.setRoutingId(routing == null ? null : routing.getId());
            row.setRoutingName(routing == null ? null : routing.getRoutingName());
            if (routing != null) row.setRoutingCode(routing.getRoutingCode());
            ResourcePool pool = pools.get(normalizeCode(row.getPoolCode()));
            row.setPoolId(pool == null ? null : pool.getId());
            row.setPoolName(pool == null ? null : pool.getPoolName());
            if (pool != null) row.setPoolCode(pool.getPoolCode());
        }
    }

    /**
     * 规范化数据库不区分大小写及重音的编码。
     *
     * @param value 编码
     * @return 比较键，空值返回空字符串
     */
    private String normalizeCode(String value) {
        return value == null ? "" : Normalizer.normalize(value.stripTrailing(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }

    /**
     * 构造工序与资源池的组合键。
     *
     * @param item 关联
     * @return 组合键
     */
    private String associationKey(RoutingResourcePool item) {
        return item.getRoutingId() + ":" + normalizeCode(item.getPoolCode());
    }

    /**
     * 提供批内唯一键，无效必填字段由字段校验报告。
     *
     * @param item 导入关联
     * @param context 当前批次
     * @return 组合键，缺少必填值时为空
     */
    @Override
    protected Object getBatchUniqueValue(RoutingResourcePool item, ImportValidationContext<RoutingResourcePool> context) {
        return item == null || item.getRoutingId() == null || item.getPoolCode() == null || item.getPoolCode().isBlank()
                ? null : associationKey(item);
    }

    /**
     * 提供重复关联的提示名称。
     *
     * @return 唯一关联名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "工序与资源池组合";
    }

    /**
     * 校验工序及资源池编码必须命中有效记录。
     *
     * @param item 导入关联
     * @param context 当前批次
     * @param errors 当前行错误
     */
    @Override
    protected void validateForeignKey(RoutingResourcePool item, ImportValidationContext<RoutingResourcePool> context, List<String> errors) {
        if (item.getRoutingId() == null) errors.add("工序编码不能为空且必须存在");
        if (item.getPoolId() == null) errors.add("资源池编码不能为空且必须存在");
    }

    /**
     * 按权限查询导出所需持久化数据。
     *
     * @param query 查询条件
     * @return 关联实体列表
     */
    @Override
    protected List<RoutingResourcePool> selectPersistenceData(RoutingResourcePool query) {
        return routingResourcePoolConvert.toEntityListFromVoList(routingResourcePoolService.selectRoutingResourcePoolList(routingResourcePoolConvert.toDto(query)));
    }

    /**
     * 将导入行显式转换为实体。
     *
     * @param source 导入行
     * @return 关联实体
     */
    @Override
    protected RoutingResourcePool convertToPersistence(RoutingResourcePoolExcel source) {
        return routingResourcePoolConvert.fromExcel(source);
    }

    /**
     * 将实体显式转换为导出行。
     *
     * @param source 关联实体
     * @return 导出行
     */
    @Override
    protected RoutingResourcePoolExcel convertToExcel(RoutingResourcePool source) {
        return routingResourcePoolConvert.toExcel(source);
    }

    /**
     * 提供完整查询对象类型，保留审计范围和主键集合条件。
     *
     * @return 关联查询类型
     */
    @Override
    public Class<?> getQueryClass() {
        return RoutingResourcePoolDTO.class;
    }

    /**
     * 按完整查询条件和数据权限导出。
     *
     * @param query 关联查询对象
     * @return 导出行列表
     */
    @Override
    public List<RoutingResourcePoolExcel> selectExportDataByQuery(Object query) {
        return routingResourcePoolService.selectRoutingResourcePoolList((RoutingResourcePoolDTO) query).stream()
                .map(routingResourcePoolConvert::toEntityFromVo).map(routingResourcePoolConvert::toExcel).toList();
    }
}
