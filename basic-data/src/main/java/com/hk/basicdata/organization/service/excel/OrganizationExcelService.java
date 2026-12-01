package com.hk.basicdata.organization.service.excel;

import com.hk.basicdata.organization.convert.OrganizationConvert;
import com.hk.basicdata.organization.domain.Organization;
import com.hk.basicdata.organization.domain.excel.OrganizationExcel;
import com.hk.basicdata.organization.service.IOrganizationService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.SOURCES;

/**
 * 组织信息 Excel 服务。
 *
 * @author hk
 * @date 2026-10-30 10:30:00
 */
@Service
public class OrganizationExcelService extends AbstractExcelService<OrganizationExcel, Organization> {

    @Resource
    private IOrganizationService organizationService;

    @Resource
    private OrganizationConvert organizationConvert;

    /**
     * 依赖注入完成后注册组织数据导入导出策略。
     */
    @PostConstruct
    protected void initializeBusiness() {
        initialize("organization", "组织数据", organizationConvert::toDto);
    }

    /**
     * 按业务查询及数据权限获取待导出的数据。
     *
     * @param query 导出查询条件
     * @return 待导出的持久化数据集合
     */
    @Override
    protected List<Organization> selectPersistenceData(Organization query) {
        return organizationConvert.toEntityListFromVoList(
                organizationService.selectOrganizationList(organizationConvert.toDto(query)));
    }

    /**
     * 批量预加载当前导入所需的唯一性和关联数据，逐行校验仅读取本批次缓存。
     *
     * @param context 父类创建的当前导入批次上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<Organization> context) {
        List<Organization> dataList = context.dataList();
        Map<String, String> existing = context.getCache(EXISTING, String.class);
        Map<String, Organization> graph = context.getCache(SOURCES, Organization.class);
        for (Organization row : organizationService.list()) {
            context.getCache("originals", Organization.class).put(row.getOrgCode().toLowerCase(Locale.ROOT), row);
            existing.put(row.getOrgCode().toLowerCase(Locale.ROOT), String.valueOf(row.getId()));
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
    protected Object getBatchUniqueValue(Organization item, ImportValidationContext<Organization> context) {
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
        Organization original = item.getOrgCode() == null ? null : context.getCache("originals", Organization.class)
                .get(item.getOrgCode().toLowerCase(Locale.ROOT));
        if (item.getOrgType() != null && item.getOrgType().isBlank()) item.setOrgType(null);
        if (context.updateSupport() && original != null) {
            if (item.getOrgType() == null) item.setOrgType(original.getOrgType());
            item.setStatus(original.getStatus());
            item.setRemark(original.getRemark());
        }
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
            Organization parent = context.getCache(SOURCES, Organization.class).get(key);
            if (parent == null) {
                errors.add("上级组织编码不存在");
                break;
            }
            parentCode = parent.getParentOrgCode();
        }
        super.validateFieldLegal(item, context, errors);
    }

    /**
     * 转换组织导入行。
     *
     * @param source 导入行
     * @return 组织实体
     */
    @Override
    protected Organization convertToPersistence(OrganizationExcel source) {
        return organizationConvert.fromExcel(source);
    }

    /**
     * 转换组织导出行。
     *
     * @param source 组织实体
     * @return 导出行
     */
    @Override
    protected OrganizationExcel convertToExcel(Organization source) {
        return organizationConvert.toExcel(source);
    }
}
