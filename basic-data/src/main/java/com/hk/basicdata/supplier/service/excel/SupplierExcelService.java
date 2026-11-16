package com.hk.basicdata.supplier.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.datasource.utils.BatchQueryUtils;
import com.hk.basicdata.supplier.convert.SupplierConvert;
import com.hk.basicdata.supplier.domain.Supplier;
import com.hk.basicdata.supplier.domain.excel.SupplierExcel;
import com.hk.basicdata.supplier.service.ISupplierService;
import jakarta.annotation.Resource;
import com.hk.basicdata.organization.mapper.OrganizationMapper;
import com.hk.basicdata.organization.domain.Organization;
import com.hk.basicdata.supplier.domain.dto.SupplierDTO;
import org.springframework.stereotype.Service;

import java.util.*;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;

/**
 * 供应商导入导出服务。
 *
 * @author hk
 * @date 2026-11-13 17:00:00
 */
@Service
public class SupplierExcelService extends AbstractExcelService<SupplierExcel, Supplier> {

    private final ISupplierService supplierService;

    private final SupplierConvert supplierConvert;

    @Resource
    private OrganizationMapper organizationMapper;

    /**
     * 注册供应商导入导出业务。
     *
     * @param supplierService 业务持久化服务
     * @param supplierConvert 业务对象转换器
     */
    public SupplierExcelService(ISupplierService supplierService, SupplierConvert supplierConvert) {
        super(supplierService, "supplier", "供应商", supplierConvert::toDto);
        this.supplierService = supplierService;
        this.supplierConvert = supplierConvert;
    }

    /**
     * 按页面数据权限查询导出数据。
     *
     * @param query 查询条件
     * @return 导出数据
     */
    @Override
    protected List<Supplier> selectPersistenceData(Supplier query) {
        return supplierConvert.toEntityListFromVoList(
                supplierService.selectSupplierList(supplierConvert.toDto(query)));
    }

    /**
     * 批量预加载当前导入所需的唯一性和关联数据，逐行校验仅读取本批次缓存。
     *
     * @param context 父类创建的当前导入批次上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<Supplier> context) {
        List<Supplier> dataList = context.dataList();
        Set<String> codeSet = new LinkedHashSet<>();
        for (Supplier row : dataList) {
            if (row != null) {
                if (row.getSupplierCode() != null && !row.getSupplierCode().isBlank()) {
                    codeSet.add(row.getSupplierCode());
                }
            }
        }
        Map<String, Supplier> existing = context.getCache(EXISTING, Supplier.class);
        List<String> codes = new ArrayList<>(codeSet);
        BatchQueryUtils.query(codes, batch -> supplierService.list(
                Wrappers.<Supplier>lambdaQuery().in(Supplier::getSupplierCode, batch)))
                .forEach(row -> existing.put(supplierKey(row), row));
        List<String> orgCodes = dataList.stream().filter(Objects::nonNull).map(Supplier::getOrgCode)
                .filter(code -> code != null && !code.isBlank()).distinct().toList();
        Map<String, Organization> organizations = context.getCache("organizations", Organization.class);
        BatchQueryUtils.query(orgCodes, batch -> organizationMapper.selectList(
                Wrappers.<Organization>lambdaQuery().in(Organization::getOrgCode, batch)))
                .forEach(row -> organizations.put(normalize(row.getOrgCode()), row));
        for (Supplier row : dataList) {
            if (row == null) {
                continue;
            }
            Organization organization = organizations.get(normalize(row.getOrgCode()));
            row.setOrgId(organization == null ? null : organization.getId());
            row.setOrgName(organization == null ? null : organization.getOrgName());
            row.setOrgCode(organization == null ? row.getOrgCode() : organization.getOrgCode());
            if (row.getOrgCode() == null || row.getOrgCode().isBlank()) {
                row.setOrgCode(null);
            }
        }
    }

    /**
     * 获取供应商编码与组织编码的批内唯一性校验值，空组织视为同一组。
     *
     * @param item    导入实体
     * @param context 当前批次上下文
     * @return 唯一性校验值，不参与校验时返回空
     */
    @Override
    protected Object getBatchUniqueValue(Supplier item, ImportValidationContext<Supplier> context) {
        if (item == null || item.getSupplierCode() == null || item.getSupplierCode().isBlank()) {
            return null;
        }
        return supplierKey(item);
    }

    /**
     * 获取重复数据提示中的业务字段名称。
     *
     * @return 唯一性规则名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "供应商编码和组织编码组合";
    }

    /**
     * 按供应商编码与组织编码组合校验数据库唯一性，支持更新时回填匹配记录的主键。
     *
     * @param item    导入实体
     * @param context 校验上下文
     * @param errors  当前行错误
     */
    @Override
    protected void validateUniqueness(Supplier item, ImportValidationContext<Supplier> context, List<String> errors) {
        Supplier original = context.getCache(EXISTING, Supplier.class).get(supplierKey(item));
        if (original != null) {
            if (context.updateSupport()) {
                item.setId(original.getId());
            } else {
                errors.add("同一组织下供应商编码已存在");
            }
        }
    }

    /**
     * 构造规范化组合键，长度前缀避免两个编码包含分隔符时产生拼接冲突。
     *
     * @param item 供应商实体
     * @return 供应商编码与组织编码组合键，空组织统一为空字符串
     */
    private String supplierKey(Supplier item) {
        String supplierCode = normalize(item.getSupplierCode());
        return supplierCode.length() + ":" + supplierCode + normalize(item.getOrgCode());
    }

    /**
     * 校验可空的组织关联，名称和标识采用数据库快照。
     *
     * @param item 导入行
     * @param context 当前批次
     * @param errors 当前行错误
     */
    @Override
    protected void validateForeignKey(Supplier item, ImportValidationContext<Supplier> context, List<String> errors) {
        if (item.getOrgCode() != null && !item.getOrgCode().isBlank()
                && !context.getCache("organizations", Organization.class).containsKey(normalize(item.getOrgCode()))) {
            errors.add("所属组织编码不存在");
        }
    }

    /**
     * 显式转换导入行。
     *
     * @param source 导入模型
     * @return 供应商实体
     */
    @Override
    protected Supplier convertToPersistence(SupplierExcel source) {
        return supplierConvert.fromExcel(source);
    }

    /**
     * 显式转换导出行。
     *
     * @param source 供应商实体
     * @return 导出模型
     */
    @Override
    protected SupplierExcel convertToExcel(Supplier source) {
        return supplierConvert.toExcel(source);
    }

    /**
     * 使用查询对象保留审计时间范围与主键集合。
     *
     * @return 查询对象类型
     */
    @Override
    public Class<?> getQueryClass() {
        return SupplierDTO.class;
    }

    /**
     * 按完整查询条件和数据权限导出。
     *
     * @param query 查询对象
     * @return 导出行
     */
    @Override
    public List<SupplierExcel> selectExportDataByQuery(Object query) {
        return supplierService.selectSupplierList((SupplierDTO) query).stream()
                .map(supplierConvert::toEntityFromVo).map(supplierConvert::toExcel).toList();
    }
}
