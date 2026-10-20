package com.hk.basicdata.service.impl;

import com.hk.basicdata.convert.OrganizationConvert;
import com.hk.basicdata.domain.Organization;
import com.hk.basicdata.domain.dto.OrganizationDTO;
import com.hk.basicdata.domain.vo.OrganizationVO;
import com.hk.basicdata.mapper.OrganizationMapper;
import com.hk.basicdata.service.IOrganizationService;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.core.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 组织信息服务实现。
 *
 * @author hk
 * @date 2026-08-18 16:26:00
 */
@Service
public class OrganizationServiceImpl extends BaseServiceImpl<OrganizationMapper, Organization, OrganizationVO>
        implements IOrganizationService {

    @Resource
    private OrganizationMapper organizationMapper;

    @Resource
    private OrganizationConvert organizationConvert;

    /**
     * 根据条件及当前页面数据权限查询组织列表。
     *
     * @param query 查询条件
     * @return 组织信息列表
     */
    @Override
    public List<OrganizationVO> selectOrganizationList(OrganizationDTO query) {
        return queryWithDataPermission(OrganizationMapper.class, "selectOrganizationList",
                () -> organizationMapper.selectOrganizationList(query));
    }

    /**
     * 查询全部可选组织。
     *
     * @return 组织信息列表
     */
    @Override
    public List<OrganizationVO> selectOrganizationOptions() {
        return organizationMapper.selectOrganizationOptions();
    }

    /**
     * 校验组织代码是否唯一。
     *
     * @param organization 组织信息
     * @return 唯一时返回 true
     */
    @Override
    public boolean checkOrgCodeUnique(OrganizationDTO dto) {
        Organization organization = organizationConvert.toEntity(dto);
        Long organizationId = StringUtils.isNull(organization.getId()) ? -1L : organization.getId();
        OrganizationVO source = organizationMapper.selectByOrgCode(organization.getOrgCode());
        Organization existingOrganization = source == null ? null : organizationConvert.toEntityFromVo(source);
        return StringUtils.isNull(existingOrganization)
                || existingOrganization.getId().longValue() == organizationId.longValue();
    }

    /**
     * 校验组织层级关系是否合法。
     *
     * @param organization 组织信息
     */
    @Override
    public void validateParent(Organization organization) {
        Long parentId = organization.getParentId();
        if (parentId == null || parentId == 0L) {
            return;
        }
        if (parentId.equals(organization.getId())) {
            throw new ServiceException("上级组织不能选择当前组织");
        }
        Map<Long, Organization> organizationMap = organizationMapper.selectOrganizationOptions().stream()
                .map(organizationConvert::toEntityFromVo)
                .collect(Collectors.toMap(Organization::getId, Function.identity()));
        Set<Long> visitedIds = new HashSet<>();
        while (parentId != null && parentId != 0L) {
            if (!visitedIds.add(parentId) || parentId.equals(organization.getId())) {
                throw new ServiceException("上级组织不能形成循环层级");
            }
            Organization parent = organizationMap.get(parentId);
            if (parent == null) {
                throw new ServiceException("上级组织不存在");
            }
            parentId = parent.getParentId();
        }
    }

    /**
     * 批量删除组织信息。
     *
     * @param ids 组织标识数组
     * @return 删除的数据量
     */
    @Override
    public int deleteOrganizationByIds(Long[] ids) {
        List<Long> organizationIds = Arrays.asList(ids);
        if (organizationMapper.countChildrenByParentIds(organizationIds) > 0) {
            throw new ServiceException("所选组织下存在子组织，不能删除");
        }
        if (organizationMapper.countProductionLinesByOrganizationIds(organizationIds) > 0) {
            throw new ServiceException("所选组织已绑定产线，不能删除");
        }
        if (organizationMapper.countWarehousesByOrganizationIds(organizationIds) > 0) {
            throw new ServiceException("所选组织已绑定仓库，不能删除");
        }
        return removeBatchByIds(organizationIds) ? ids.length : 0;
    }
}
