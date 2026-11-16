package com.hk.basicdata.planning.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.planning.convert.PlanLocationConvert;
import com.hk.basicdata.organization.domain.Organization;
import com.hk.basicdata.planning.domain.PlanLocation;
import com.hk.basicdata.planning.domain.dto.PlanLocationDTO;
import com.hk.basicdata.planning.domain.vo.PlanLocationVO;
import com.hk.basicdata.organization.mapper.OrganizationMapper;
import com.hk.basicdata.planning.mapper.PlanLocationMapper;
import com.hk.basicdata.planning.service.IPlanLocationService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.security.auth.utils.SecurityUtils;
import jakarta.annotation.Resource;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 计划地点业务实现。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
@Service
public class PlanLocationServiceImpl extends BaseServiceImpl<PlanLocationMapper, PlanLocation, PlanLocationVO>
        implements IPlanLocationService {

    @Resource
    private PlanLocationConvert planLocationConvert;

    @Resource
    private OrganizationMapper organizationMapper;

    /**
     * 对计划地点主查询应用当前页面数据权限。
     *
     * @param query 查询条件
     * @return 计划地点列表
     */
    @Override
    public List<PlanLocationVO> selectPlanLocationList(PlanLocationDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectPlanLocationList",
                () -> getBaseMapper().selectPlanLocationList(query));
    }

    /**
     * 校验并新增计划地点。
     *
     * @param dto 业务数据
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertPlanLocation(PlanLocationDTO dto) {
        PlanLocation entity = planLocationConvert.toEntity(dto);
        entity.setId(null);
        validateAndFill(entity, null);
        entity.setCreateBy(SecurityUtils.getUsername());
        entity.setCreateTime(new Date());
        entity.setUpdateBy(SecurityUtils.getUsername());
        entity.setUpdateTime(new Date());
        return save(entity);
    }

    /**
     * 校验并更新计划地点。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updatePlanLocation(PlanLocationDTO dto) {
        PlanLocation original = dto.getId() == null ? null : getById(dto.getId());
        if (original == null) {
            throw new ServiceException("待修改的计划地点不存在");
        }
        PlanLocation entity = planLocationConvert.toEntity(dto);
        validateAndFill(entity, original);
        entity.setCreateBy(original.getCreateBy());
        entity.setCreateTime(original.getCreateTime());
        entity.setUpdateBy(SecurityUtils.getUsername());
        entity.setUpdateTime(new Date());
        return updateById(entity);
    }

    /**
     * 统一校验关联、填充数据并检查字段和唯一性约束。
     *
     * @param entity   待新增或更新的数据
     * @param original 原记录，新增时为空
     */
    private void validateAndFill(PlanLocation entity, PlanLocation original) {
        var violations = validator.validate(planLocationConvert.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        if ((original == null || !entity.getPlanLocationCode().equals(original.getPlanLocationCode()))
                && count(Wrappers.<PlanLocation>lambdaQuery()
                .eq(PlanLocation::getPlanLocationCode, entity.getPlanLocationCode())
                .ne(original != null, PlanLocation::getId, entity.getId())) > 0) {
            throw new ServiceException("计划地点代码已存在");
        }
        String orgCode = entity.getOrgCode();
        entity.setOrgId(null);
        entity.setOrgCode(null);
        entity.setOrgName(null);
        if (orgCode != null && !orgCode.isBlank()) {
            List<Organization> organizations = organizationMapper.selectList(Wrappers.<Organization>lambdaQuery()
                    .eq(Organization::getOrgCode, orgCode));
            if (organizations.size() != 1) {
                throw new ServiceException("所属组织编码不存在或不唯一");
            }
            Organization organization = organizations.get(0);
            entity.setOrgId(organization.getId());
            entity.setOrgCode(organization.getOrgCode());
            entity.setOrgName(organization.getOrgName());
        }
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(original != null ? original.getStatus() : CommonStatus.ENABLED.getCode());
        }
        var statusViolations = validator.validateProperty(entity, "status");
        if (!statusViolations.isEmpty()) {
            throw new ServiceException(statusViolations.iterator().next().getMessage());
        }
    }
}
