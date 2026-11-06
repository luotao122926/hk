package com.hk.basicdata.planning.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.planning.convert.PlanLocationConvert;
import com.hk.basicdata.organization.domain.Organization;
import com.hk.basicdata.planning.domain.PlanLocation;
import com.hk.basicdata.planning.domain.excel.PlanLocationExcel;
import com.hk.basicdata.organization.mapper.OrganizationMapper;
import com.hk.basicdata.planning.service.IPlanLocationService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.datasource.utils.BatchQueryUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.SOURCES;

/**
 * 计划地点导入导出服务。
 *
 * @author hk
 * @date 2026-10-30 10:30:00
 */
@Service
public class PlanLocationExcelService extends AbstractExcelService<PlanLocationExcel, PlanLocation> {

    @Resource
    private IPlanLocationService planLocationService;

    private final PlanLocationConvert planLocationConvert;

    @Resource
    private OrganizationMapper organizationMapper;

    /**
     * 注册计划地点导入导出业务。
     *
     * @param planLocationService 业务持久化服务
     * @param planLocationConvert 业务对象转换器
     */
    public PlanLocationExcelService(IPlanLocationService planLocationService, PlanLocationConvert planLocationConvert) {
        super(planLocationService, "planLocation", "计划地点", planLocationConvert::toDto);
        this.planLocationService = planLocationService;
        this.planLocationConvert = planLocationConvert;
    }

    /**
     * 按页面数据权限查询导出数据。
     *
     * @param query 查询条件
     * @return 导出数据
     */
    @Override
    protected List<PlanLocation> selectPersistenceData(PlanLocation query) {
        return planLocationConvert.toEntityListFromVoList(
                planLocationService.selectPlanLocationList(planLocationConvert.toDto(query)));
    }

    /**
     * 批量预加载当前导入所需的唯一性和关联数据，逐行校验仅读取本批次缓存。
     *
     * @param context 父类创建的当前导入批次上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<PlanLocation> context) {
        List<PlanLocation> dataList = context.dataList();
        Set<String> locationCodes = new LinkedHashSet<>();
        Set<String> orgCodes = new LinkedHashSet<>();
        for (PlanLocation row : dataList) {
            if (row != null) {
                if (row.getPlanLocationCode() != null && !row.getPlanLocationCode().isBlank()) {
                    locationCodes.add(row.getPlanLocationCode());
                }
                if (row.getOrgCode() != null && !row.getOrgCode().isBlank()) {
                    orgCodes.add(row.getOrgCode());
                }
            }
        }
        Map<String, String> existing = context.getCache(EXISTING, String.class);
        List<String> codes = new ArrayList<>(locationCodes);
        BatchQueryUtils.query(codes, batch -> planLocationService.list(
                Wrappers.<PlanLocation>lambdaQuery().in(PlanLocation::getPlanLocationCode, batch)))
                .forEach(row -> existing.put(normalize(row.getPlanLocationCode()), String.valueOf(row.getId())));
        Map<String, Organization> organizations = context.getCache(SOURCES, Organization.class);
        codes = new ArrayList<>(orgCodes);
        BatchQueryUtils.query(codes, batch -> organizationMapper.selectList(
                Wrappers.<Organization>lambdaQuery().in(Organization::getOrgCode, batch)))
                .forEach(row -> organizations.put(normalize(row.getOrgCode()), row));
    }

    /**
     * 获取当前业务的批内唯一性校验值，组合键沿用业务编码规范。
     *
     * @param item    导入实体
     * @param context 当前批次上下文
     * @return 唯一性校验值，不参与校验时返回空
     */
    @Override
    protected Object getBatchUniqueValue(PlanLocation item, ImportValidationContext<PlanLocation> context) {
        if (item == null) {
            return null;
        }
        return normalize(item.getPlanLocationCode());
    }

    /**
     * 获取重复数据提示中的业务字段名称。
     *
     * @return 唯一性规则名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "计划地点代码";
    }

    /**
     * 校验可选组织并填充来源快照，空编码清空关联。
     *
     * @param item    导入实体
     * @param context 校验上下文
     * @param errors  当前行错误
     */
    @Override
    protected void validateForeignKey(PlanLocation item, ImportValidationContext<PlanLocation> context,
                                      List<String> errors) {
        item.setOrgId(null);
        item.setOrgName(null);
        if (item.getOrgCode() == null || item.getOrgCode().isBlank()) {
            item.setOrgCode(null);
            return;
        }
        Organization organization = context.getCache(SOURCES, Organization.class).get(normalize(item.getOrgCode()));
        if (organization != null) {
            item.setOrgId(organization.getId());
            item.setOrgCode(organization.getOrgCode());
            item.setOrgName(organization.getOrgName());
        } else {
            errors.add("所属组织编码不存在");
        }
    }

}
