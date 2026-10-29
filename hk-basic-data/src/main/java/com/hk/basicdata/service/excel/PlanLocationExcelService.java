package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.PlanLocationConvert;
import com.hk.basicdata.domain.Organization;
import com.hk.basicdata.domain.PlanLocation;
import com.hk.basicdata.domain.excel.PlanLocationExcel;
import com.hk.basicdata.mapper.OrganizationMapper;
import com.hk.basicdata.service.IPlanLocationService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.excel.converter.ExcelModelMapper;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 计划地点导入导出服务。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
@Service
public class PlanLocationExcelService extends AbstractExcelService<PlanLocationExcel, PlanLocation, IPlanLocationService, Organization, Long, Void, Void> {

    @Resource
    private IPlanLocationService planLocationService;

    @Resource
    private PlanLocationConvert planLocationConvert;

    @Resource
    private OrganizationMapper organizationMapper;

    /**
     * 获取持久化业务服务。
     *
     * @return 计划地点业务服务
     */
    @Override
    protected IPlanLocationService getService() {
        return planLocationService;
    }

    /**
     * 获取导入导出业务编码。
     *
     * @return 业务编码
     */
    @Override
    public String getBusinessType() {
        return "planLocation";
    }

    /**
     * 获取工作表名称。
     *
     * @return 工作表名称
     */
    @Override
    public String getSheetName() {
        return "计划地点";
    }

    /**
     * 获取独立导入导出模型。
     *
     * @return 模型类型
     */
    @Override
    public Class<PlanLocationExcel> getEntityClass() {
        return PlanLocationExcel.class;
    }

    /**
     * 获取持久化实体类型。
     *
     * @return 实体类型
     */
    @Override
    protected Class<PlanLocation> getPersistenceClass() {
        return PlanLocation.class;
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
     * 转换独立导入模型。
     *
     * @param source 导入模型
     * @return 数据库实体
     */
    @Override
    protected PlanLocation convertToPersistence(PlanLocationExcel source) {
        return ExcelModelMapper.map(source, PlanLocation.class);
    }

    /**
     * 转换独立导出模型。
     *
     * @param source 数据库实体
     * @return 导出模型
     */
    @Override
    protected PlanLocationExcel convertToExcel(PlanLocation source) {
        return ExcelModelMapper.map(source, PlanLocationExcel.class);
    }

    /**
     * 分批预加载已有地点及组织，逐行校验不访问数据库。
     *
     * @param dataList       导入数据
     * @param updateSupport  是否支持更新
     * @param operName       操作人员
     * @param validationData 本次导入独享的强类型校验数据
     */
    @Override
    protected void prepareValidation(List<PlanLocation> dataList, boolean updateSupport, String operName,
                                     ValidationData<Organization, Long, Void, Void> validationData) {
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
        Map<Object, Long> existing = validationData.getExisting();
        List<String> codes = new ArrayList<>(locationCodes);
        for (int offset = 0; offset < codes.size(); offset += BatchMapper.DEFAULT_BATCH_SIZE) {
            List<String> batch = codes.subList(offset, Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, codes.size()));
            for (PlanLocation row : planLocationService.list(Wrappers.<PlanLocation>lambdaQuery()
                    .in(PlanLocation::getPlanLocationCode, batch))) {
                existing.put(normalize(row.getPlanLocationCode()), row.getId());
            }
        }
        Map<Object, Organization> organizations = validationData.getSources();
        codes = new ArrayList<>(orgCodes);
        for (int offset = 0; offset < codes.size(); offset += BatchMapper.DEFAULT_BATCH_SIZE) {
            List<String> batch = codes.subList(offset, Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, codes.size()));
            for (Organization row : organizationMapper.selectList(Wrappers.<Organization>lambdaQuery()
                    .in(Organization::getOrgCode, batch))) {
                organizations.put(normalize(row.getOrgCode()), row);
            }
        }

    }

    /**
     * 校验必填、长度和枚举值，填充默认启用状态。
     *
     * @param item    导入实体
     * @param context 校验上下文
     * @param errors  当前行错误
     */
    @Override
    protected void validateFieldLegal(PlanLocation item, ImportValidationContext<PlanLocation, ValidationData<Organization, Long, Void, Void>> context,
                                      List<String> errors) {
        if (item.getStatus() == null || item.getStatus().isBlank()) {
            item.setStatus(CommonStatus.ENABLED.getCode());
        }
        validator.validate(planLocationConvert.toDto(item)).forEach(error -> errors.add(error.getMessage()));
    }

    /**
     * 获取当前业务的批内唯一性校验值，组合键沿用业务编码规范。
     *
     * @param item    导入实体
     * @param context 当前批次上下文
     * @return 唯一性校验值，不参与校验时返回空
     */
    @Override
    protected Object getBatchUniqueValue(PlanLocation item, ImportValidationContext<PlanLocation, ValidationData<Organization, Long, Void, Void>> context) {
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
    protected void validateForeignKey(PlanLocation item, ImportValidationContext<PlanLocation, ValidationData<Organization, Long, Void, Void>> context,
                                      List<String> errors) {
        item.setOrgId(null);
        item.setOrgName(null);
        if (item.getOrgCode() == null || item.getOrgCode().isBlank()) {
            item.setOrgCode(null);
            return;
        }
        Organization organization = context.validationData().getSources().get(normalize(item.getOrgCode()));
        if (organization != null) {
            item.setOrgId(organization.getId());
            item.setOrgCode(organization.getOrgCode());
            item.setOrgName(organization.getOrgName());
        } else {
            errors.add("所属组织编码不存在");
        }
    }

    /**
     * 独立校验数据库唯一性，允许更新时回填已有主键。
     *
     * @param item    导入实体
     * @param context 校验上下文
     * @param errors  当前行错误
     */
    @Override
    protected void validateUniqueness(PlanLocation item, ImportValidationContext<PlanLocation, ValidationData<Organization, Long, Void, Void>> context,
                                      List<String> errors) {
        Long existingId = context.validationData().getExisting().get(normalize(item.getPlanLocationCode()));
        if (existingId != null) {
            if (context.updateSupport()) {
                item.setId(existingId);
            } else {
                errors.add("计划地点代码已存在");
            }
        }
    }

    /**
     * 统一业务编码的大小写与尾部空格比较。
     *
     * @param value 原始编码
     * @return 规范化编码
     */
    private String normalize(String value) {
        return value == null ? "" : value.stripTrailing().toLowerCase(Locale.ROOT);
    }
}
