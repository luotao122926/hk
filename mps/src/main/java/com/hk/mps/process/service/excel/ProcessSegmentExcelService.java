package com.hk.mps.process.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.mps.process.convert.ProcessSegmentConvert;
import com.hk.mps.process.domain.ProcessSegment;
import com.hk.mps.process.domain.dto.ProcessSegmentDTO;
import com.hk.mps.process.domain.excel.ProcessSegmentExcel;
import com.hk.mps.process.service.IProcessSegmentService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.datasource.utils.BatchQueryUtils;
import org.springframework.stereotype.Service;
import java.text.Normalizer;
import com.hk.basicdata.api.domain.vo.OrganizationApiVO;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;

/**
 * 工艺段导入导出，编码唯一性按批次预取，支持按编码更新。
 *
 * @author hk
 * @date 2026-11-25 17:18:00
 */
@Service
public class ProcessSegmentExcelService extends AbstractExcelService<ProcessSegmentExcel, ProcessSegment> {

    private final IProcessSegmentService processSegmentService;

    private final ProcessSegmentConvert processSegmentConvert;

    /**
     * 注册工艺段导入导出策略。
     *
     * @param processSegmentService 工艺段业务服务
     * @param processSegmentConvert 模型转换器
     */
    public ProcessSegmentExcelService(IProcessSegmentService processSegmentService, ProcessSegmentConvert processSegmentConvert) {
        super(processSegmentService, "processSegment", "工艺段", processSegmentConvert::toDto);
        this.processSegmentService = processSegmentService;
        this.processSegmentConvert = processSegmentConvert;
    }

    /**
     * 预加载当前批次编码对应的主键。
     *
     * @param context 批次校验上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<ProcessSegment> context) {
        List<String> orgCodes = context.dataList().stream().filter(Objects::nonNull).map(ProcessSegment::getOrgCode)
                .filter(code -> code != null && !code.isBlank()).distinct().toList();
        var organizations = context.getCache("organizations", OrganizationApiVO.class);
        processSegmentService.selectOrganizationSnapshots(orgCodes)
                .forEach(row -> organizations.put(codeKey(row.getOrgCode()), row));
        List<String> codes = context.dataList().stream().filter(Objects::nonNull).map(ProcessSegment::getProcessSegmentCode)
                .filter(code -> code != null && !code.isBlank()).distinct().toList();
        var existing = context.getCache(EXISTING, String.class);
        BatchQueryUtils.query(codes, batch -> processSegmentService.list(
                Wrappers.<ProcessSegment>lambdaQuery().in(ProcessSegment::getProcessSegmentCode, batch)))
                .forEach(row -> existing.put(codeKey(row.getProcessSegmentCode()), String.valueOf(row.getId())));
    }

    /**
     * 规范化不区分大小写和重音的编码，兼容数据库唯一索引。
     *
     * @param code 工艺段编码
     * @return 唯一性比较键
     */
    private String codeKey(String code) {
        return Normalizer.normalize(code.stripTrailing(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }

    /**
     * 获取当前行的批内唯一键。
     *
     * @param item 导入实体
     * @param context 批次上下文
     * @return 规范化编码，空编码返回空
     */
    @Override
    protected Object getBatchUniqueValue(ProcessSegment item, ImportValidationContext<ProcessSegment> context) {
        return item == null || item.getProcessSegmentCode() == null || item.getProcessSegmentCode().isBlank()
                ? null : codeKey(item.getProcessSegmentCode());
    }

    /**
     * 提供重复编码提示字段。
     *
     * @return 字段中文名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "工艺段编码";
    }

    /**
     * 按权限查询导出所需持久化数据。
     *
     * @param query 查询条件
     * @return 工艺段实体列表
     */
    @Override
    protected List<ProcessSegment> selectPersistenceData(ProcessSegment query) {
        return processSegmentConvert.toEntityListFromVoList(processSegmentService.selectProcessSegmentList(processSegmentConvert.toDto(query)));
    }

    /**
     * 将导入行显式转换为实体。
     *
     * @param source 导入行
     * @return 工艺段实体
     */
    @Override
    protected ProcessSegment convertToPersistence(ProcessSegmentExcel source) {
        return processSegmentConvert.fromExcel(source);
    }

    /**
     * 将实体显式转换为导出行。
     *
     * @param source 工艺段实体
     * @return 导出行
     */
    @Override
    protected ProcessSegmentExcel convertToExcel(ProcessSegment source) {
        return processSegmentConvert.toExcel(source);
    }

    /**
     * 提供完整查询对象类型，保留审计范围和主键集合条件。
     *
     * @return 工艺段查询类型
     */
    @Override
    public Class<?> getQueryClass() {
        return ProcessSegmentDTO.class;
    }

    /**
     * 按完整查询条件和数据权限导出。
     *
     * @param query 工艺段查询对象
     * @return 导出行列表
     */
    @Override
    public List<ProcessSegmentExcel> selectExportDataByQuery(Object query) {
        return processSegmentService.selectProcessSegmentList((ProcessSegmentDTO) query).stream()
                .map(processSegmentConvert::toEntityFromVo).map(processSegmentConvert::toExcel).toList();
    }

    /**
     * 使用批次缓存校验生产组织并写入组织快照，逐行不调用远程服务。
     *
     * @param item 导入实体
     * @param context 批次上下文
     * @param errors 当前行错误集合
     */
    @Override
    protected void validateForeignKey(ProcessSegment item, ImportValidationContext<ProcessSegment> context, List<String> errors) {
        if (item.getOrgCode() == null || item.getOrgCode().isBlank()) {
            return;
        }
        OrganizationApiVO source = context.getCache("organizations", OrganizationApiVO.class).get(codeKey(item.getOrgCode()));
        if (source == null || source.getId() == null) {
            errors.add("组织编码对应的生产组织不存在或来源快照缺少标识");
            return;
        }
        item.setOrgId(source.getId());
        item.setOrgCode(source.getOrgCode());
        item.setOrgName(source.getOrgName());
    }
}
