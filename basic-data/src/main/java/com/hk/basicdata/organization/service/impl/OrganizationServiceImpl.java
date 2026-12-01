package com.hk.basicdata.organization.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.organization.convert.OrganizationConvert;
import com.hk.basicdata.organization.domain.Organization;
import com.hk.basicdata.organization.enums.OrganizationType;
import com.hk.basicdata.api.domain.dto.OrganizationQueryApiDTO;
import com.hk.basicdata.api.domain.vo.OrganizationApiVO;
import com.hk.basicdata.organization.domain.dto.OrganizationDTO;
import com.hk.basicdata.organization.domain.vo.OrganizationVO;
import com.hk.basicdata.organization.mapper.OrganizationMapper;
import com.hk.basicdata.organization.service.IOrganizationService;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.datasource.utils.BatchQueryUtils;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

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
        List<OrganizationVO> rows = queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectOrganizationList",
                () -> organizationMapper.selectOrganizationList(query));
        return invoke(rows, query == null || !query.isSkipDataPermission());
    }

    /**
     * 按合法类型返回组织全量列表，主查询及父组织关联均跳过数据权限过滤。
     *
     * @param orgType 组织类型枚举编码
     * @return 对应类型的组织列表
     * @throws ServiceException 类型为空或不合法时抛出
     */
    @Override
    public List<OrganizationVO> selectOrganizationListByType(String orgType) {
        if (orgType == null || Arrays.stream(OrganizationType.values()).noneMatch(type -> type.getCode().equals(orgType))) {
            throw new ServiceException("组织类型必须为GROUP、SUBSIDIARY或PRODUCTION_DEPARTMENT");
        }
        OrganizationDTO query = new OrganizationDTO();
        query.setOrgType(orgType);
        query.setSkipDataPermission(true);
        return selectOrganizationList(query);
    }

    /**
     * 一次查询权限范围内的组织，通过业务编码组装树，避免逐层查询。
     * 未返回的父节点不补查，循环层级直接拒绝，避免生成循环引用。
     *
     * @param query 查询条件
     * @return 组织层级树
     */
    @Override
    public List<OrganizationVO> selectOrganizationTree(OrganizationDTO query) {
        List<OrganizationVO> rows = queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectOrganizationList",
                () -> organizationMapper.selectOrganizationList(query));
        Map<String, OrganizationVO> byCode = new LinkedHashMap<>();
        for (OrganizationVO row : rows) {
            row.setParent(null);
            row.setChildren(new ArrayList<>());
            if (row.getOrgCode() == null || row.getOrgCode().isBlank()) {
                throw new ServiceException("组织编码为空，无法构建组织树");
            }
            if (byCode.putIfAbsent(row.getOrgCode().toLowerCase(Locale.ROOT), row) != null) {
                throw new ServiceException("组织编码重复，无法构建组织树");
            }
        }
        Map<String, String> visited = new HashMap<>();
        List<OrganizationVO> roots = new ArrayList<>();
        for (Map.Entry<String, OrganizationVO> entry : byCode.entrySet()) {
            OrganizationVO row = entry.getValue();
            String parentCode = row.getParentOrgCode();
            OrganizationVO parent = parentCode == null ? null : byCode.get(parentCode.toLowerCase(Locale.ROOT));
            if (parent == null) {
                roots.add(row);
            } else {
                parent.getChildren().add(row);
            }

            // 标记本次遍历的起点；再次遇到同一起点标记表示闭环，其他标记表示已检查路径。
            String current = entry.getKey();
            while (current != null && byCode.containsKey(current)) {
                String previous = visited.putIfAbsent(current, entry.getKey());
                if (previous != null) {
                    if (previous.equals(entry.getKey())) {
                        throw new ServiceException("组织存在循环层级，无法构建组织树");
                    }
                    break;
                }
                String ancestorCode = byCode.get(current).getParentOrgCode();
                current = ancestorCode == null || ancestorCode.isBlank()
                        ? null : ancestorCode.toLowerCase(Locale.ROOT);
            }
        }
        return roots;
    }

    /**
     * 批量组装直接上级组织，根据参数决定关联查询是否执行当前页面的数据权限过滤。
     * 只补全一层上级，不递归加载祖先，避免循环关联。
     * 无权限或不存在的关联对象返回空，保留原集合、顺序及分页信息。
     *
     * @param rows           已经过主查询权限过滤的列表数据
     * @param dataPermission 是否对关联查询启用数据权限过滤
     * @return 完成关联组装的原集合
     */
    @Override
    protected List<OrganizationVO> invoke(List<OrganizationVO> rows, boolean dataPermission) {
        if (rows == null || rows.isEmpty()) {
            return rows;
        }
        Set<String> ids = new LinkedHashSet<>();
        for (OrganizationVO row : rows) {
            if (row.getParentOrgCode() != null && !row.getParentOrgCode().isBlank()) {
                ids.add(row.getParentOrgCode());
            }
        }
        List<String> relatedIds = new ArrayList<>(ids);
        Map<String, OrganizationVO> relatedById = new HashMap<>();
        List<Organization> related = BatchQueryUtils.query(relatedIds, batch -> {
            if (dataPermission) {
                return queryWithDataPermission("selectList",
                        () -> organizationMapper.selectList(Wrappers.<Organization>lambdaQuery().in(Organization::getOrgCode, batch)));
            } else {
                return organizationMapper.selectList(Wrappers.<Organization>lambdaQuery().in(Organization::getOrgCode, batch));
            }
        });
        for (Organization record : related) {
            relatedById.put(record.getOrgCode(), organizationConvert.toVo(record));
        }
        for (OrganizationVO row : rows) {
            row.setParent(relatedById.get(row.getParentOrgCode()));
        }
        return rows;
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
     * 仅根据组织代码校验唯一性，不排除当前记录。
     *
     * @param orgCode 组织代码
     * @return 未存在相同唯一字段组合时返回 true
     */
    @Override
    public boolean checkOrgCodeUnique(String orgCode) {
        return organizationMapper.selectByOrgCode(orgCode) == null;
    }

    /**
     * 校验组织层级关系是否合法。
     *
     * @param organization 组织信息
     */
    @Override
    public void validateParent(Organization organization) {
        if (organization.getOrgType() != null && organization.getOrgType().isBlank()) {
            organization.setOrgType(null);
        }
        List<Organization> records = organizationMapper.selectList(Wrappers.emptyWrapper());
        Map<String, Organization> byCode = new HashMap<>();
        for (Organization record : records) {
            if (organization.getId() != null && organization.getId().equals(record.getId())) {
                if (!record.getOrgCode().equalsIgnoreCase(organization.getOrgCode())) {
                    boolean referenced = records.stream().anyMatch(row ->
                            record.getOrgCode().equalsIgnoreCase(row.getParentOrgCode()));
                    if (referenced) {
                        throw new ServiceException("组织已被子组织引用，不能修改组织编码");
                    }
                }
                continue;
            }
            byCode.put(record.getOrgCode().toLowerCase(Locale.ROOT), record);
        }
        byCode.put(organization.getOrgCode().toLowerCase(Locale.ROOT), organization);
        String parentCode = organization.getParentOrgCode();
        Set<String> visited = new HashSet<>();
        visited.add(organization.getOrgCode().toLowerCase(Locale.ROOT));
        while (parentCode != null && !parentCode.isBlank()) {
            String key = parentCode.toLowerCase(Locale.ROOT);
            if (!visited.add(key)) {
                throw new ServiceException("上级组织不能形成循环层级");
            }
            Organization parent = byCode.get(key);
            if (parent == null) {
                throw new ServiceException("上级组织不存在");
            }
            parentCode = parent.getParentOrgCode();
        }
    }

    /**
     * 批量删除组织信息。
     *
     * @param ids 组织标识数组
     * @return 删除的数据量
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteOrganizationByIds(Long[] ids) {
        List<Long> organizationIds = Arrays.asList(ids);
        if (organizationMapper.countChildrenByParentIds(organizationIds) > 0) {
            throw new ServiceException("所选组织下存在子组织，不能删除");
        }
        if (organizationMapper.countWarehousesByOrganizationIds(organizationIds) > 0) {
            throw new ServiceException("所选组织已绑定仓库，不能删除");
        }
        return removeBatchByIds(organizationIds) ? ids.length : 0;
    }


    /**
     * 批量读取当前租户内明确指定的组织，不将空条件扩展为全量。
     *
     * @param query 组织编码集合
     * @return 公司快照集合
     */
    @Override
    public List<OrganizationApiVO> selectCompanySnapshots(OrganizationQueryApiDTO query) {
        if (query == null || query.getOrgCodes() == null || query.getOrgCodes().isEmpty()) {
            return List.of();
        }
        return list(Wrappers.<Organization>lambdaQuery().in(Organization::getOrgCode, query.getOrgCodes()))
                .stream().map(organizationConvert::toApiVo).toList();
    }
}
