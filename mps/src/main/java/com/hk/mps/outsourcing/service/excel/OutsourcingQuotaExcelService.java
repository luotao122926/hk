package com.hk.mps.outsourcing.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.mps.outsourcing.convert.OutsourcingQuotaConvert;
import com.hk.mps.outsourcing.domain.OutsourcingQuota;
import com.hk.mps.outsourcing.domain.dto.OutsourcingQuotaDTO;
import com.hk.mps.outsourcing.domain.excel.OutsourcingQuotaExcel;
import com.hk.mps.outsourcing.service.IOutsourcingQuotaService;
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
 * 外协限额导入导出，编码唯一性按批次预取，支持按编码更新。
 *
 * @author hk
 * @date 2026-11-25 15:00:00
 */
@Service
public class OutsourcingQuotaExcelService extends AbstractExcelService<OutsourcingQuotaExcel, OutsourcingQuota> {

    private final IOutsourcingQuotaService outsourcingQuotaService;

    private final OutsourcingQuotaConvert outsourcingQuotaConvert;

    /**
     * 注册外协限额导入导出策略。
     *
     * @param outsourcingQuotaService 外协限额业务服务
     * @param outsourcingQuotaConvert 模型转换器
     */
    public OutsourcingQuotaExcelService(IOutsourcingQuotaService outsourcingQuotaService, OutsourcingQuotaConvert outsourcingQuotaConvert) {
        super(outsourcingQuotaService, "outsourcingQuota", "外协限额", outsourcingQuotaConvert::toDto);
        this.outsourcingQuotaService = outsourcingQuotaService;
        this.outsourcingQuotaConvert = outsourcingQuotaConvert;
    }

    /**
     * 预加载当前批次编码对应的主键。
     *
     * @param context 批次校验上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<OutsourcingQuota> context) {
        List<String> codes = context.dataList().stream().filter(Objects::nonNull).map(OutsourcingQuota::getCompanyCode)
                .filter(code -> code != null && !code.isBlank()).distinct().toList();
        var companies = context.getCache("companies", OrganizationApiVO.class);
        outsourcingQuotaService.selectCompanySnapshots(codes)
                .forEach(row -> companies.put(codeKey(row.getOrgCode()), row));
        var existing = context.getCache(EXISTING, String.class);
        BatchQueryUtils.query(codes, batch -> outsourcingQuotaService.list(
                Wrappers.<OutsourcingQuota>lambdaQuery().in(OutsourcingQuota::getCompanyCode, batch)))
                .forEach(row -> existing.put(codeKey(row.getCompanyCode()), String.valueOf(row.getId())));
    }

    /**
     * 规范化不区分大小写和重音的编码，兼容数据库唯一索引。
     *
     * @param code 公司编码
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
    protected Object getBatchUniqueValue(OutsourcingQuota item, ImportValidationContext<OutsourcingQuota> context) {
        return item == null || item.getCompanyCode() == null || item.getCompanyCode().isBlank()
                ? null : codeKey(item.getCompanyCode());
    }

    /**
     * 提供重复编码提示字段。
     *
     * @return 字段中文名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "公司编码";
    }

    /**
     * 按权限查询导出所需持久化数据。
     *
     * @param query 查询条件
     * @return 外协限额实体列表
     */
    @Override
    protected List<OutsourcingQuota> selectPersistenceData(OutsourcingQuota query) {
        return outsourcingQuotaConvert.toEntityListFromVoList(outsourcingQuotaService.selectOutsourcingQuotaList(outsourcingQuotaConvert.toDto(query)));
    }

    /**
     * 将导入行显式转换为实体。
     *
     * @param source 导入行
     * @return 外协限额实体
     */
    @Override
    protected OutsourcingQuota convertToPersistence(OutsourcingQuotaExcel source) {
        return outsourcingQuotaConvert.fromExcel(source);
    }

    /**
     * 将实体显式转换为导出行。
     *
     * @param source 外协限额实体
     * @return 导出行
     */
    @Override
    protected OutsourcingQuotaExcel convertToExcel(OutsourcingQuota source) {
        return outsourcingQuotaConvert.toExcel(source);
    }

    /**
     * 提供完整查询对象类型，保留审计范围和主键集合条件。
     *
     * @return 外协限额查询类型
     */
    @Override
    public Class<?> getQueryClass() {
        return OutsourcingQuotaDTO.class;
    }

    /**
     * 按完整查询条件和数据权限导出。
     *
     * @param query 外协限额查询对象
     * @return 导出行列表
     */
    @Override
    public List<OutsourcingQuotaExcel> selectExportDataByQuery(Object query) {
        return outsourcingQuotaService.selectOutsourcingQuotaList((OutsourcingQuotaDTO) query).stream()
                .map(outsourcingQuotaConvert::toEntityFromVo).map(outsourcingQuotaConvert::toExcel).toList();
    }
    /**
     * 使用批次缓存校验生产组织并写入标准公司名称，逐行不调用远程服务。
     *
     * @param item 导入实体
     * @param context 批次上下文
     * @param errors 当前行错误集合
     */
    @Override
    protected void validateForeignKey(OutsourcingQuota item, ImportValidationContext<OutsourcingQuota> context, List<String> errors) {
        if (item.getCompanyCode() == null || item.getCompanyCode().isBlank()) {
            return;
        }
        OrganizationApiVO source = context.getCache("companies", OrganizationApiVO.class).get(codeKey(item.getCompanyCode()));
        if (source == null) {
            errors.add("公司编码对应的生产组织不存在");
            return;
        }
        item.setCompanyCode(source.getOrgCode());
        item.setCompanyName(source.getOrgName());
    }
}
