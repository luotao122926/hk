package com.hk.mps.outsourcing.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.api.domain.dto.SupplierQueryApiDTO;
import com.hk.basicdata.api.domain.vo.SupplierApiVO;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.datasource.utils.BatchQueryUtils;
import com.hk.mps.outsourcing.convert.OutsourcingCapacityConvert;
import com.hk.mps.outsourcing.domain.OutsourcingCapacity;
import com.hk.mps.outsourcing.domain.dto.OutsourcingCapacityDTO;
import com.hk.mps.outsourcing.domain.excel.OutsourcingCapacityExcel;
import com.hk.mps.outsourcing.service.IOutsourcingCapacityService;
import org.springframework.stereotype.Service;
import java.text.Normalizer;
import java.util.*;
import java.util.stream.Collectors;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;

/**
 * 外协产能导入导出，按厂家标识判重，并以组织编码区分重码供应商。
 *
 * @author hk
 * @date 2026-11-25 17:52:00
 */
@Service
public class OutsourcingCapacityExcelService extends AbstractExcelService<OutsourcingCapacityExcel, OutsourcingCapacity> {

    private final IOutsourcingCapacityService capacityService;

    private final OutsourcingCapacityConvert convert;

    /**
     * 注册外协产能导入导出策略。
     *
     * @param capacityService 产能持久化服务
     * @param convert 业务模型转换器
     */
    public OutsourcingCapacityExcelService(IOutsourcingCapacityService capacityService, OutsourcingCapacityConvert convert) {
        super(capacityService, "outsourcingCapacity", "外协产能", convert::toDto);
        this.capacityService = capacityService;
        this.convert = convert;
    }

    /**
     * 一次性准备来源匹配索引及已有产能，逐行校验只访问本批次缓存。
     *
     * @param context 导入批次上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<OutsourcingCapacity> context) {
        List<String> codes = context.dataList().stream().filter(Objects::nonNull)
                .map(OutsourcingCapacity::getSupplierCode).filter(code -> code != null && !code.isBlank()).distinct().toList();
        List<SupplierApiVO> sources = BatchQueryUtils.query(codes, batch -> {
            SupplierQueryApiDTO query = new SupplierQueryApiDTO();
            query.setSupplierCodes(batch);
            return capacityService.selectSupplierSnapshots(query);
        });
        var byOrganization = context.getCache("supplier_organization", SupplierApiVO.class);
        var unambiguous = context.getCache("supplier_unique_code", SupplierApiVO.class);
        Map<String, List<SupplierApiVO>> grouped = sources.stream()
                .collect(Collectors.groupingBy(row -> codeKey(row.getSupplierCode())));
        sources.forEach(row -> byOrganization.put(supplierKey(row.getSupplierCode(), row.getOrgCode()), row));
        grouped.forEach((code, rows) -> {
            if (rows.size() == 1) {
                unambiguous.put(code, rows.get(0));
            }
        });
        var existing = context.getCache(EXISTING, String.class);
        List<Long> supplierIds = sources.stream().map(SupplierApiVO::getId).distinct().toList();
        BatchQueryUtils.query(supplierIds, batch -> capacityService.list(
                Wrappers.<OutsourcingCapacity>lambdaQuery().in(OutsourcingCapacity::getSupplierId, batch)))
                .forEach(row -> existing.put(row.getSupplierId().toString(), row.getId().toString()));
    }

    /**
     * 按数据库不区分大小写及重音的编码规则比较，不改变业务原值。
     *
     * @param code 原始编码，可空
     * @return 规范化比较键
     */
    private String codeKey(String code) {
        return code == null ? "" : Normalizer.normalize(code.stripTrailing(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }

    /**
     * 构造无分隔冲突的厂家编码与组织编码组合键。
     *
     * @param code 厂家编码
     * @param orgCode 厂家所属组织编码，可空
     * @return 来源组合索引键
     */
    private String supplierKey(String code, String orgCode) {
        String normalized = codeKey(code);
        return normalized.length() + ":" + normalized + codeKey(orgCode);
    }

    /**
     * 优先按编码及组织精确匹配；编码不重码时允许省略组织。
     * 空组织在重码时仅匹配确实未关联组织的供应商。
     *
     * @param item 导入实体
     * @param context 导入上下文
     * @return 唯一来源，无法明确定位时为空
     */
    private SupplierApiVO findSupplier(OutsourcingCapacity item, ImportValidationContext<OutsourcingCapacity> context) {
        if (item == null || item.getSupplierCode() == null || item.getSupplierCode().isBlank()) {
            return null;
        }
        if (item.getSupplierOrgCode() == null || item.getSupplierOrgCode().isBlank()) {
            SupplierApiVO unique = context.getCache("supplier_unique_code", SupplierApiVO.class).get(codeKey(item.getSupplierCode()));
            if (unique != null) {
                return unique;
            }
        }
        return context.getCache("supplier_organization", SupplierApiVO.class)
                .get(supplierKey(item.getSupplierCode(), item.getSupplierOrgCode()));
    }

    /**
     * 批内唯一性与数据库保持一致，仅按已定位的供应商主键比较。
     *
     * @param item 导入实体
     * @param context 批次上下文
     * @return 厂家标识，无法匹配来源时不参与唯一性比较
     */
    @Override
    protected Object getBatchUniqueValue(OutsourcingCapacity item, ImportValidationContext<OutsourcingCapacity> context) {
        SupplierApiVO source = findSupplier(item, context);
        return source == null ? null : source.getId().toString();
    }

    /**
     * 提供厂家重复提示名称。
     *
     * @return 厂家字段名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "厂家";
    }

    /**
     * 校验来源并保存厂家及组织快照，拒绝重码时缺少组织的模糊匹配。
     *
     * @param item 导入实体
     * @param context 导入上下文
     * @param errors 当前行错误集合
     */
    @Override
    protected void validateForeignKey(OutsourcingCapacity item, ImportValidationContext<OutsourcingCapacity> context, List<String> errors) {
        SupplierApiVO source = findSupplier(item, context);
        if (source == null) {
            errors.add("厂家编码不存在，或重码时未填写正确的厂家组织编码");
            return;
        }
        item.setSupplierId(source.getId());
        item.setSupplierCode(source.getSupplierCode());
        item.setSupplierName(source.getSupplierName());
        item.setSupplierOrgId(source.getOrgId());
        item.setSupplierOrgCode(source.getOrgCode());
        item.setSupplierOrgName(source.getOrgName());
    }

    /**
     * 统一空单位后执行公共字段及有限／无限产能组合校验。
     *
     * @param item 导入实体
     * @param context 导入上下文
     * @param errors 当前行错误集合
     */
    @Override
    protected void validateFieldLegal(OutsourcingCapacity item, ImportValidationContext<OutsourcingCapacity> context, List<String> errors) {
        if (item.getUnit() != null && item.getUnit().isBlank()) {
            item.setUnit(null);
        }
        super.validateFieldLegal(item, context, errors);
    }

    /**
     * 按页面数据权限读取导出持久化数据。
     *
     * @param query 导出条件
     * @return 产能实体集合
     */
    @Override
    protected List<OutsourcingCapacity> selectPersistenceData(OutsourcingCapacity query) {
        return convert.toEntityListFromVoList(capacityService.selectOutsourcingCapacityList(convert.toDto(query)));
    }

    /**
     * 将导入行转换为业务实体。
     *
     * @param source 导入模型
     * @return 业务实体
     */
    @Override
    protected OutsourcingCapacity convertToPersistence(OutsourcingCapacityExcel source) {
        return convert.fromExcel(source);
    }

    /**
     * 将业务实体转换为导出行。
     *
     * @param source 业务实体
     * @return 导出模型
     */
    @Override
    protected OutsourcingCapacityExcel convertToExcel(OutsourcingCapacity source) {
        return convert.toExcel(source);
    }

    /**
     * 提供完整查询 DTO 类型。
     *
     * @return 查询 DTO 类型
     */
    @Override
    public Class<?> getQueryClass() {
        return OutsourcingCapacityDTO.class;
    }

    /**
     * 按完整查询条件和数据权限导出。
     *
     * @param query 产能查询请求
     * @return 导出行集合
     */
    @Override
    public List<OutsourcingCapacityExcel> selectExportDataByQuery(Object query) {
        return capacityService.selectOutsourcingCapacityList((OutsourcingCapacityDTO) query).stream()
                .map(convert::toEntityFromVo).map(convert::toExcel).toList();
    }
}