package com.hk.basicdata.routing.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.routing.convert.StandardRoutingResourcePoolConvert;
import com.hk.basicdata.routing.domain.StandardRoutingResourcePool;
import com.hk.basicdata.routing.domain.dto.StandardRoutingResourcePoolDTO;
import com.hk.basicdata.routing.domain.excel.StandardRoutingResourcePoolExcel;
import com.hk.basicdata.routing.service.IStandardRoutingResourcePoolService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.datasource.utils.BatchQueryUtils;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import com.hk.basicdata.routing.domain.StandardRouting;
import com.hk.basicdata.routing.mapper.StandardRoutingMapper;
import com.hk.basicdata.resource.domain.ResourcePool;
import com.hk.basicdata.resource.mapper.ResourcePoolMapper;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;

/**
 * 标准工序资源池导入导出，按标准工序与资源池组合覆盖更新。
 *
 * @author hk
 * @date 2026-11-16 15:54:45
 */
@Service
public class StandardRoutingResourcePoolExcelService extends AbstractExcelService<StandardRoutingResourcePoolExcel, StandardRoutingResourcePool> {

    @Resource
    private StandardRoutingMapper standardRoutingMapper;

    @Resource
    private ResourcePoolMapper resourcePoolMapper;

    private final IStandardRoutingResourcePoolService standardRoutingResourcePoolService;

    private final StandardRoutingResourcePoolConvert standardRoutingResourcePoolConvert;

    /**
     * 注册标准工序资源池关联导入导出策略。
     *
     * @param standardRoutingResourcePoolService 标准工序资源池关联业务服务
     * @param standardRoutingResourcePoolConvert 模型转换器
     */
    public StandardRoutingResourcePoolExcelService(IStandardRoutingResourcePoolService standardRoutingResourcePoolService, StandardRoutingResourcePoolConvert standardRoutingResourcePoolConvert) {
        super(standardRoutingResourcePoolService, "standardRoutingResourcePool", "标准工序资源池", standardRoutingResourcePoolConvert::toDto);
        this.standardRoutingResourcePoolService = standardRoutingResourcePoolService;
        this.standardRoutingResourcePoolConvert = standardRoutingResourcePoolConvert;
    }

    /**
     * 批量预取唯一关联、资源池及标准工序，当前批次内完成关联解析。
     *
     * @param context 当前导入批次
     */
    @Override
    protected void prepareValidation(ImportValidationContext<StandardRoutingResourcePool> context) {
        List<String> poolCodes = context.dataList().stream().filter(Objects::nonNull).map(StandardRoutingResourcePool::getPoolCode)
                .filter(value -> value != null && !value.isBlank()).distinct().toList();
        var existing = context.getCache(EXISTING, String.class);
        BatchQueryUtils.query(poolCodes, batch -> standardRoutingResourcePoolService.list(
                Wrappers.<StandardRoutingResourcePool>lambdaQuery().in(StandardRoutingResourcePool::getPoolCode, batch)))
                .forEach(row -> existing.put(associationKey(row), String.valueOf(row.getId())));
        var pools = context.getCache("pools", ResourcePool.class);
        BatchQueryUtils.query(poolCodes, batch -> resourcePoolMapper.selectList(
                Wrappers.<ResourcePool>lambdaQuery().in(ResourcePool::getPoolCode, batch)))
                .forEach(row -> pools.put(normalizeCode(row.getPoolCode()), row));
        List<String> codes = context.dataList().stream().filter(Objects::nonNull).map(StandardRoutingResourcePool::getStandardRoutingCode)
                .filter(value -> value != null && !value.isBlank()).distinct().toList();
        var standardRoutingList = context.getCache("standardRoutingList", StandardRouting.class);
        BatchQueryUtils.query(codes, batch -> standardRoutingMapper.selectList(
                Wrappers.<StandardRouting>lambdaQuery().in(StandardRouting::getStandardRoutingCode, batch)))
                .forEach(row -> standardRoutingList.put(normalizeCode(row.getStandardRoutingCode()), row));
        for (StandardRoutingResourcePool row : context.dataList()) {
            if (row == null) continue;
            StandardRouting standardRouting = standardRoutingList.get(normalizeCode(row.getStandardRoutingCode()));
            row.setStandardRoutingId(standardRouting == null ? null : standardRouting.getId());
            row.setStandardRoutingName(standardRouting == null ? null : standardRouting.getStandardRoutingName());
            if (standardRouting != null) row.setStandardRoutingCode(standardRouting.getStandardRoutingCode());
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
     * 构造标准工序与资源池的组合键。
     *
     * @param item 关联
     * @return 组合键
     */
    private String associationKey(StandardRoutingResourcePool item) {
        return item.getStandardRoutingId() + ":" + normalizeCode(item.getPoolCode());
    }

    /**
     * 提供批内唯一键，无效必填字段由字段校验报告。
     *
     * @param item 导入关联
     * @param context 当前批次
     * @return 组合键，缺少必填值时为空
     */
    @Override
    protected Object getBatchUniqueValue(StandardRoutingResourcePool item, ImportValidationContext<StandardRoutingResourcePool> context) {
        return item == null || item.getStandardRoutingId() == null || item.getPoolCode() == null || item.getPoolCode().isBlank()
                ? null : associationKey(item);
    }

    /**
     * 提供重复关联的提示名称。
     *
     * @return 唯一关联名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "标准工序与资源池组合";
    }

    /**
     * 校验标准工序及资源池编码必须命中有效记录。
     *
     * @param item 导入关联
     * @param context 当前批次
     * @param errors 当前行错误
     */
    @Override
    protected void validateForeignKey(StandardRoutingResourcePool item, ImportValidationContext<StandardRoutingResourcePool> context, List<String> errors) {
        if (item.getStandardRoutingId() == null) errors.add("标准工序编码不能为空且必须存在");
        if (item.getPoolId() == null) errors.add("资源池编码不能为空且必须存在");
    }

    /**
     * 按权限查询导出所需持久化数据。
     *
     * @param query 查询条件
     * @return 关联实体列表
     */
    @Override
    protected List<StandardRoutingResourcePool> selectPersistenceData(StandardRoutingResourcePool query) {
        return standardRoutingResourcePoolConvert.toEntityListFromVoList(standardRoutingResourcePoolService.selectStandardRoutingResourcePoolList(standardRoutingResourcePoolConvert.toDto(query)));
    }

    /**
     * 将导入行显式转换为实体。
     *
     * @param source 导入行
     * @return 关联实体
     */
    @Override
    protected StandardRoutingResourcePool convertToPersistence(StandardRoutingResourcePoolExcel source) {
        return standardRoutingResourcePoolConvert.fromExcel(source);
    }

    /**
     * 将实体显式转换为导出行。
     *
     * @param source 关联实体
     * @return 导出行
     */
    @Override
    protected StandardRoutingResourcePoolExcel convertToExcel(StandardRoutingResourcePool source) {
        return standardRoutingResourcePoolConvert.toExcel(source);
    }

    /**
     * 提供完整查询对象类型，保留审计范围和主键集合条件。
     *
     * @return 关联查询类型
     */
    @Override
    public Class<?> getQueryClass() {
        return StandardRoutingResourcePoolDTO.class;
    }

    /**
     * 按完整查询条件和数据权限导出。
     *
     * @param query 关联查询对象
     * @return 导出行列表
     */
    @Override
    public List<StandardRoutingResourcePoolExcel> selectExportDataByQuery(Object query) {
        return standardRoutingResourcePoolService.selectStandardRoutingResourcePoolList((StandardRoutingResourcePoolDTO) query).stream()
                .map(standardRoutingResourcePoolConvert::toEntityFromVo).map(standardRoutingResourcePoolConvert::toExcel).toList();
    }
}
