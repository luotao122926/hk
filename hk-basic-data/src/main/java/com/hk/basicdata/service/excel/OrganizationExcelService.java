package com.hk.basicdata.service.excel;

import com.hk.basicdata.convert.OrganizationConvert;
import com.hk.basicdata.domain.Organization;
import com.hk.basicdata.domain.excel.OrganizationExcel;
import com.hk.basicdata.service.IOrganizationService;
import com.hk.common.core.enums.CommonStatus;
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
public class OrganizationExcelService extends AbstractExcelService<OrganizationExcel, Organization, IOrganizationService, Organization, Long, Void, Void> {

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
                                     ValidationData<Organization, Long, Void, Void> validationData) {
        Map<Object, Long> existing = validationData.getExisting();
        Map<Object, Organization> graph = validationData.getSources();
        for (Organization row : organizationService.list()) {
            existing.put(row.getOrgCode().toLowerCase(Locale.ROOT), row.getId());
            graph.put(row.getOrgCode().toLowerCase(Locale.ROOT), row);
        }
        for (Organization row : dataList) {
            if (row.getOrgCode() != null && !row.getOrgCode().isBlank()) {
                graph.put(row.getOrgCode().toLowerCase(Locale.ROOT), row);
            }
        }

    }

    /**
     * 获取当前业务的批内唯一性校验值，组合键沿用业务编码规范。
     *
     * @param item    导入实体
     * @param context 当前批次上下文
     * @return 唯一性校验值，不参与校验时返回空
     */
    @Override
    protected Object getBatchUniqueValue(Organization item, ImportValidationContext<Organization, ValidationData<Organization, Long, Void, Void>> context) {
        if (item == null) {
            return null;
        }
        return item.getOrgCode() == null ? null : item.getOrgCode().toLowerCase(Locale.ROOT);
    }

    /**
     * 获取重复数据提示中的业务字段名称。
     *
     * @return 唯一性规则名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "组织编码";
    }

    @Override
    protected void validateUniqueness(Organization item, ImportValidationContext<Organization, ValidationData<Organization, Long, Void, Void>> context, List<String> errors) {
        if (item == null) {
            return;
        }
        Long id = context.validationData().getExisting().get(item.getOrgCode() == null ? null : item.getOrgCode().toLowerCase(Locale.ROOT));
        if (id == null) {
            return;
        }
        if (context.updateSupport()) {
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
    protected void validateFieldLegal(Organization item, ImportValidationContext<Organization, ValidationData<Organization, Long, Void, Void>> context,
                                      List<String> errors) {
        if (item.getStatus() == null || item.getStatus().isBlank()) {
            item.setStatus(CommonStatus.ENABLED.getCode());
        }
        fieldValidator.validate(organizationConvert.toDto(item))
                .forEach(violation -> errors.add(violation.getMessage()));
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
            Organization parent = context.validationData().getSources().get(key);
            if (parent == null) {
                errors.add("上级组织编码不存在");
                break;
            }
            parentCode = parent.getParentOrgCode();
        }
    }
}
