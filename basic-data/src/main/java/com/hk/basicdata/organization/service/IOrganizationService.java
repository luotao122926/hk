package com.hk.basicdata.organization.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.organization.domain.Organization;
import com.hk.basicdata.api.domain.dto.OrganizationQueryApiDTO;
import com.hk.basicdata.api.domain.vo.OrganizationApiVO;
import com.hk.basicdata.organization.domain.dto.OrganizationDTO;
import com.hk.basicdata.organization.domain.vo.OrganizationVO;

import java.util.List;

/**
 * 组织信息服务。
 *
 * @author hk
 * @date 2026-08-18 16:26:00
 */
public interface IOrganizationService extends IService<Organization> {

    /**
     * 根据条件查询组织列表。
     *
     * @param query 查询条件
     * @return 组织信息列表
     */
    List<OrganizationVO> selectOrganizationList(OrganizationDTO query);

    /**
     * 按组织类型查询完整列表，不进行数据权限过滤或分页。
     *
     * @param orgType 组织类型枚举编码
     * @return 该类型的组织列表，无数据时返回空集合
     * @throws com.hk.common.core.exception.ServiceException 类型为空或不合法时抛出
     */
    List<OrganizationVO> selectOrganizationListByType(String orgType);

    /**
     * 按查询条件及当前页面权限返回组织层级树，不分页。
     *
     * @param query 查询条件
     * @return 组织树，未返回父节点的组织作为根节点
     */
    List<OrganizationVO> selectOrganizationTree(OrganizationDTO query);

    /**
     * 查询全部可选组织。
     *
     * @return 组织信息列表
     */
    List<OrganizationVO> selectOrganizationOptions();

    /**
     * 仅根据组织代码校验唯一性，不排除当前记录。
     *
     * @param orgCode 组织代码
     * @return 未存在相同唯一字段组合时返回 true
     */
    boolean checkOrgCodeUnique(String orgCode);

    /**
     * 校验组织层级关系是否合法。
     *
     * @param organization 组织信息
     * @throws com.hk.common.core.exception.ServiceException 上级组织不存在或形成循环层级时抛出
     */
    void validateParent(Organization organization);

    /**
     * 批量删除组织信息。
     *
     * @param ids 组织标识数组
     * @return 删除的数据量
     * @throws com.hk.common.core.exception.ServiceException 存在子组织或已绑定产线时抛出
     */
    int deleteOrganizationByIds(Long[] ids);
    /**
     * 按指定编码批量查询生产组织快照，用于跨服务关联校验。
     *
     * @param query 有限的组织编码集合
     * @return 组织编码与名称快照，空请求返回空集合
     */
    List<OrganizationApiVO> selectCompanySnapshots(OrganizationQueryApiDTO query);
}
