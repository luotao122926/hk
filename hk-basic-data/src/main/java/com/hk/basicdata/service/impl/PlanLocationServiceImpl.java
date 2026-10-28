package com.hk.basicdata.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.PlanLocationConvert;
import com.hk.basicdata.domain.Organization;
import com.hk.basicdata.domain.PlanLocation;
import com.hk.basicdata.domain.dto.PlanLocationDTO;
import com.hk.basicdata.domain.vo.PlanLocationVO;
import com.hk.basicdata.mapper.OrganizationMapper;
import com.hk.basicdata.mapper.PlanLocationMapper;
import com.hk.basicdata.service.IPlanLocationService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.security.utils.SecurityUtils;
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

    @Resource
    private Validator validator;

    /**
     * 对计划地点主查询应用当前页面数据权限。
     *
     * @param query 查询条件
     * @return 计划地点列表
     */
    @Override
    public List<PlanLocationVO> selectPlanLocationList(PlanLocationDTO query) {
        return queryWithDataPermission(PlanLocationMapper.class, "selectPlanLocationList",
                () -> getBaseMapper().selectPlanLocationList(query));
    }

    /**
     * 校验唯一编码及可选组织，保存来源信息快照。
     *
     * @param dto 计划地点数据
     * @param update 是否更新
     * @return 是否保存成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean savePlanLocation(PlanLocationDTO dto, boolean update) {
        var violations = validator.validate(dto);
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        PlanLocation original = update && dto.getId() != null ? getById(dto.getId()) : null;
        if (update && original == null) {
            throw new ServiceException("待修改的计划地点不存在");
        }
        if ((!update || !dto.getPlanLocationCode().equals(original.getPlanLocationCode()))
                && count(Wrappers.<PlanLocation>lambdaQuery()
                .eq(PlanLocation::getPlanLocationCode, dto.getPlanLocationCode())
                .ne(update, PlanLocation::getId, update ? original.getId() : null)) > 0) {
            throw new ServiceException("计划地点代码已存在");
        }
        PlanLocation entity = planLocationConvert.toEntity(dto);
        entity.setOrgId(null);
        entity.setOrgCode(null);
        entity.setOrgName(null);
        if (dto.getOrgCode() != null && !dto.getOrgCode().isBlank()) {
            List<Organization> organizations = organizationMapper.selectList(Wrappers.<Organization>lambdaQuery()
                    .eq(Organization::getOrgCode, dto.getOrgCode()));
            if (organizations.size() != 1) {
                throw new ServiceException("所属组织编码不存在或不唯一");
            }
            Organization organization = organizations.get(0);
            entity.setOrgId(organization.getId());
            entity.setOrgCode(organization.getOrgCode());
            entity.setOrgName(organization.getOrgName());
        }
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(update ? original.getStatus() : CommonStatus.ENABLED.getCode());
        }
        var statusViolations = validator.validateProperty(entity, "status");
        if (!statusViolations.isEmpty()) {
            throw new ServiceException(statusViolations.iterator().next().getMessage());
        }
        if (update) {
            entity.setCreateBy(original.getCreateBy());
            entity.setCreateTime(original.getCreateTime());
            entity.setUpdateBy(SecurityUtils.getUsername());
            entity.setUpdateTime(new Date());
            return updateById(entity);
        }
        entity.setId(null);
        entity.setCreateBy(SecurityUtils.getUsername());
        entity.setCreateTime(new Date());
        entity.setUpdateBy(SecurityUtils.getUsername());
        entity.setUpdateTime(new Date());
        return save(entity);
    }
}
