package com.hk.mps.routing.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.api.domain.vo.ItemSnapshotApiVO;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.datasource.utils.BatchQueryUtils;
import com.hk.mps.process.domain.ProcessSegment;
import com.hk.mps.process.mapper.ProcessSegmentMapper;
import com.hk.mps.routing.convert.ItemRoutingStageConvert;
import com.hk.mps.routing.domain.ItemRoutingStage;
import com.hk.mps.routing.domain.dto.ItemRoutingStageDTO;
import com.hk.mps.routing.domain.excel.ItemRoutingStageExcel;
import com.hk.mps.routing.service.IItemRoutingStageService;
import org.springframework.stereotype.Service;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;

/**
 * 物料工艺路线导入导出，按物料、版本、工艺段组合键覆盖更新。
 *
 * @author hk
 * @date 2026-11-25 18:12:00
 */
@Service
public class ItemRoutingStageExcelService extends AbstractExcelService<ItemRoutingStageExcel, ItemRoutingStage> {

    private final IItemRoutingStageService service;

    private final ItemRoutingStageConvert convert;

    private final ProcessSegmentMapper segmentMapper;

    /**
     * 注册物料工艺路线导入导出策略。
     *
     * @param service 业务持久化服务
     * @param convert 模型转换器
     * @param segmentMapper 工艺段查询接口
     */
    public ItemRoutingStageExcelService(IItemRoutingStageService service, ItemRoutingStageConvert convert, ProcessSegmentMapper segmentMapper) {
        super(service, "itemRoutingStage", "物料工艺路线", convert::toDto);
        this.service = service;
        this.convert = convert;
        this.segmentMapper = segmentMapper;
    }

    /**
     * 按批次预取来源物料、工艺段及已有组合键，逐行校验不查库或调用远程服务。
     *
     * @param context 导入批次上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<ItemRoutingStage> context) {
        List<String> itemCodes = context.dataList().stream().filter(Objects::nonNull).map(ItemRoutingStage::getItemCode)
                .filter(code -> code != null && !code.isBlank()).distinct().toList();
        var items = context.getCache("items", ItemSnapshotApiVO.class);
        service.selectItemSnapshots(itemCodes).forEach(row -> items.put(normalized(row.getItemCode()), row));
        List<String> segmentCodes = context.dataList().stream().filter(Objects::nonNull).map(ItemRoutingStage::getProcessSegmentCode)
                .filter(code -> code != null && !code.isBlank()).distinct().toList();
        var segments = context.getCache("segments", ProcessSegment.class);
        BatchQueryUtils.query(segmentCodes, batch -> segmentMapper.selectList(Wrappers.<ProcessSegment>lambdaQuery()
                .in(ProcessSegment::getProcessSegmentCode, batch)))
                .forEach(row -> segments.put(normalized(row.getProcessSegmentCode()), row));
        var existing = context.getCache(EXISTING, String.class);
        BatchQueryUtils.query(itemCodes, batch -> service.list(Wrappers.<ItemRoutingStage>lambdaQuery().in(ItemRoutingStage::getItemCode, batch)))
                .forEach(row -> existing.put(businessKey(row), row.getId().toString()));
    }

    /**
     * 按数据库编码比较规则处理大小写、重音和尾部空白。
     *
     * @param value 原始编码或版本
     * @return 规范化比较值
     */
    private String normalized(String value) {
        return value == null ? "" : Normalizer.normalize(value.stripTrailing(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }

    /**
     * 使用长度前缀构造组合键，避免编码中分隔符引起碰撞。
     *
     * @param item 导入或已有实体
     * @return 物料、版本及工艺段组合键
     */
    private String businessKey(ItemRoutingStage item) {
        String code = normalized(item.getItemCode());
        String version = normalized(item.getRoutingVersion());
        String segment = normalized(item.getProcessSegmentCode());
        return code.length() + ":" + code + version.length() + ":" + version + segment;
    }

    /**
     * 提供当前批次的组合唯一值，必填字段缺失时由字段校验处理。
     *
     * @param item 导入实体
     * @param context 批次上下文
     * @return 组合键或空
     */
    @Override
    protected Object getBatchUniqueValue(ItemRoutingStage item, ImportValidationContext<ItemRoutingStage> context) {
        return item == null || item.getItemCode() == null || item.getItemCode().isBlank()
                || item.getRoutingVersion() == null || item.getRoutingVersion().isBlank()
                || item.getProcessSegmentCode() == null || item.getProcessSegmentCode().isBlank() ? null : businessKey(item);
    }

    /**
     * 提供组合重复提示名称。
     *
     * @return 业务组合描述
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "物料、工艺路线版本和工艺段组合";
    }

    /**
     * 校验并写入来源快照，禁止导入不存在的物料或工艺段。
     *
     * @param item 导入实体
     * @param context 导入上下文
     * @param errors 当前行错误集合
     */
    @Override
    protected void validateForeignKey(ItemRoutingStage item, ImportValidationContext<ItemRoutingStage> context, List<String> errors) {
        ItemSnapshotApiVO source = context.getCache("items", ItemSnapshotApiVO.class).get(normalized(item.getItemCode()));
        if (source == null || source.getId() == null) {
            errors.add("物料编码对应的物料不存在");
        } else {
            item.setItemId(source.getId());
            item.setItemCode(source.getItemCode());
            item.setItemName(source.getItemName());
        }
        ProcessSegment segment = context.getCache("segments", ProcessSegment.class).get(normalized(item.getProcessSegmentCode()));
        if (segment == null) {
            errors.add("工艺段编码对应的工艺段不存在");
        } else {
            item.setProcessSegmentId(segment.getId());
            item.setProcessSegmentCode(segment.getProcessSegmentCode());
            item.setProcessSegmentName(segment.getProcessSegmentName());
        }
    }

    /**
     * 根据页面权限读取导出数据。
     *
     * @param query 查询实体
     * @return 持久化数据集合
     */
    @Override
    protected List<ItemRoutingStage> selectPersistenceData(ItemRoutingStage query) {
        return convert.toEntityListFromVoList(service.selectItemRoutingStageList(convert.toDto(query)));
    }

    /**
     * 转换导入行。
     *
     * @param source 导入模型
     * @return 持久化实体
     */
    @Override
    protected ItemRoutingStage convertToPersistence(ItemRoutingStageExcel source) {
        return convert.fromExcel(source);
    }

    /**
     * 转换导出行。
     *
     * @param source 持久化实体
     * @return 导出模型
     */
    @Override
    protected ItemRoutingStageExcel convertToExcel(ItemRoutingStage source) {
        return convert.toExcel(source);
    }

    /**
     * 提供完整查询DTO。
     *
     * @return DTO类型
     */
    @Override
    public Class<?> getQueryClass() {
        return ItemRoutingStageDTO.class;
    }

    /**
     * 根据完整查询条件及数据权限导出。
     *
     * @param query DTO查询对象
     * @return 导出行集合
     */
    @Override
    public List<ItemRoutingStageExcel> selectExportDataByQuery(Object query) {
        return service.selectItemRoutingStageList((ItemRoutingStageDTO) query).stream()
                .map(convert::toEntityFromVo).map(convert::toExcel).toList();
    }
}