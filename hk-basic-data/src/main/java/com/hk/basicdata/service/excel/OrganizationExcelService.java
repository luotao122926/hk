package com.hk.basicdata.service.excel;

import com.hk.common.core.enums.CommonStatus;

import com.hk.basicdata.convert.OrganizationConvert;
import com.hk.basicdata.domain.Organization;
import com.hk.basicdata.domain.excel.OrganizationExcel;
import com.hk.basicdata.service.IOrganizationService;
import com.hk.common.core.excel.converter.ExcelModelMapper;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import jakarta.annotation.Resource;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 组织信息 Excel 服务。
 *
 * @author hk
 * @date 2026-09-09 11:00:00
 */
@Service
public class OrganizationExcelService extends AbstractExcelService<OrganizationExcel, Organization, IOrganizationService> {

    @Resource
    private IOrganizationService organizationService;

    @Resource
    private OrganizationConvert organizationConvert;

    @Resource
    private Validator fieldValidator;

    @Override
    protected IOrganizationService getService() {
        return organizationService;
    }

    @Override
    public String getBusinessType() {
        return "organization";
    }

    @Override
    public String getSheetName() {
        return "组织数据";
    }

    @Override
    public Class<OrganizationExcel> getEntityClass() {
        return OrganizationExcel.class;
    }

    @Override
    protected List<Organization> selectPersistenceData(Organization query) {
        return organizationConvert.toEntityListFromVoList(
                organizationService.selectOrganizationList(organizationConvert.toDto(query)));
    }

    @Override
    protected Organization convertToPersistence(OrganizationExcel source) {
        return ExcelModelMapper.map(source, Organization.class);
    }

    @Override
    protected OrganizationExcel convertToExcel(Organization source) {
        return ExcelModelMapper.map(source, OrganizationExcel.class);
    }

    @Override
    protected Class<Organization> getPersistenceClass() {
        return Organization.class;
    }

    @Override
    protected void prepareValidation(List<Organization> dataList, boolean updateSupport, String operName,
                                     Map<String, Object> attributes) {
        Map<String, Long> existing = new HashMap<>();
        Map<String, Organization> graph = new HashMap<>();
        for (Organization row : organizationService.list()) {
            existing.put(row.getOrgCode().toLowerCase(Locale.ROOT), row.getId());
            graph.put(row.getOrgCode().toLowerCase(Locale.ROOT), row);
        }
        for (Organization row : dataList) {
            if (row.getOrgCode() != null && !row.getOrgCode().isBlank()) {
                graph.put(row.getOrgCode().toLowerCase(Locale.ROOT), row);
            }
        }
        attributes.put("existingOrgCodes", existing);
        attributes.put("organizationGraph", graph);
    }

    @Override
    protected void validateBatchUnique(Organization item, ImportValidationContext<Organization> context, List<String> errors) {
        if (item != null) {
            validateBatchUnique("orgCode", item.getOrgCode() == null ? null : item.getOrgCode().toLowerCase(Locale.ROOT), "组织编码", context, errors);
        }
    }

    @Override
    protected void validateUniqueness(Organization item, ImportValidationContext<Organization> context, List<String> errors) {
        if (item == null) {
            return;
        }
        Map<String, Long> existing = (Map<String, Long>) context.getAttribute("existingOrgCodes");
        Long id = existing == null ? null : existing.get(item.getOrgCode() == null ? null : item.getOrgCode().toLowerCase(Locale.ROOT));
        if (id == null) {
            return;
        }
        if (context.isUpdateSupport()) {
            item.setId(id);
        } else {
            errors.add("组织编码已存在");
        }
    }

    /**
     * 校验字段约束，并基于预加载的组织图校验外键与循环关系，不逐行查询数据库。
     *
     * @param item    导入组织
     * @param context 导入上下文
     * @param errors  当前行错误
     */
    @Override
    protected void validateFieldLegal(Organization item, ImportValidationContext<Organization> context,
                                      List<String> errors) {
        if (item.getStatus() == null || item.getStatus().isBlank()) {
            item.setStatus(CommonStatus.ENABLED.getCode());
        }
        fieldValidator.validate(organizationConvert.toDto(item))
                .forEach(violation -> errors.add(violation.getMessage()));
        Map<String, Organization> graph = (Map<String, Organization>) context.getAttribute("organizationGraph");
        Set<String> visited = new HashSet<>();
        if (item.getOrgCode() != null) {
            visited.add(item.getOrgCode().toLowerCase(Locale.ROOT));
        }
        String parentCode = item.getParentOrgCode();
        while (parentCode != null && !parentCode.isBlank()) {
            String key = parentCode.toLowerCase(Locale.ROOT);
            if (!visited.add(key)) {
                errors.add("上级组织不能形成循环层级");
                break;
            }
            Organization parent = graph.get(key);
            if (parent == null) {
                errors.add("上级组织编码不存在");
                break;
            }
            parentCode = parent.getParentOrgCode();
        }
    }
}
