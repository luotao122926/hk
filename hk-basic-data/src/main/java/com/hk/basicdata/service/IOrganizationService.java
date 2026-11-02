package com.hk.basicdata.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.domain.Organization;
import com.hk.basicdata.domain.dto.OrganizationDTO;
import com.hk.basicdata.domain.vo.OrganizationVO;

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
     * 查询全部可选组织。
     *
     * @return 组织信息列表
     */
    List<OrganizationVO> selectOrganizationOptions();

    /**
     * 校验组织代码是否唯一。
     *
     * @param dto 组织信息
     * @return 唯一时返回 true
     */
    boolean checkOrgCodeUnique(OrganizationDTO dto);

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
}
