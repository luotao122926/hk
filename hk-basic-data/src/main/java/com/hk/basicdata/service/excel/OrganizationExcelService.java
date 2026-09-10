package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.domain.Organization;
import com.hk.basicdata.domain.excel.OrganizationExcel;
import com.hk.basicdata.service.IOrganizationService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 组织信息 Excel 服务。
 *
 * @author hk
 * @date 2026-09-09 11:00:00
 */
@Service
public class OrganizationExcelService extends AbstractExcelService<Organization, IOrganizationService> {

    @Resource
    private IOrganizationService organizationService;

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
    @SuppressWarnings("unchecked")
    public Class<Organization> getEntityClass() {
        return (Class<Organization>) (Class<?>) OrganizationExcel.class;
    }

    @Override
    public List<Organization> selectExportData(Organization query) {
        return organizationService.selectOrganizationList(query);
    }

    @Override
    protected void prepareValidation(List<Organization> dataList, boolean updateSupport, String operName,
                                     Map<String, Object> attributes) {
        Map<String, Long> existing = new HashMap<>();
        List<String> codes = dataList.stream().map(Organization::getOrgCode)
                .filter(v -> v != null && !v.isBlank()).distinct().toList();
        if (!codes.isEmpty()) {
            organizationService.list(Wrappers.<Organization>lambdaQuery().in(Organization::getOrgCode, codes))
                    .forEach(row -> existing.put(row.getOrgCode(), row.getId()));
        }
        attributes.put("existingOrgCodes", existing);
    }

    @Override
    protected void validateBatchUnique(Organization item, ImportValidationContext<Organization> context, List<String> errors) {
        if (item != null) {
            validateBatchUnique("orgCode", item.getOrgCode(), "组织编码", context, errors);
        }
    }

    @Override
    protected void validateUniqueness(Organization item, ImportValidationContext<Organization> context, List<String> errors) {
        if (item == null) {
            return;
        }
        @SuppressWarnings("unchecked")
        Map<String, Long> existing = (Map<String, Long>) context.getAttribute("existingOrgCodes");
        Long id = existing == null ? null : existing.get(item.getOrgCode());
        if (id == null) {
            return;
        }
        if (context.isUpdateSupport()) {
            item.setId(id);
        } else if (!id.equals(item.getId())) {
            errors.add("组织编码已存在");
        }
    }
}
