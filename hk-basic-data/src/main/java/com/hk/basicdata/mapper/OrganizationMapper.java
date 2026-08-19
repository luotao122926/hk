package com.hk.basicdata.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.basicdata.domain.Organization;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

/**
 * 组织信息数据访问接口。
 *
 * @author hk
 * @date 2026-08-18 16:26:00
 */
public interface OrganizationMapper extends BaseMapper<Organization> {

    /**
     * 根据条件查询组织列表。
     *
     * @param organization 查询条件
     * @return 组织信息列表
     */
    List<Organization> selectOrganizationList(Organization organization);

    /**
     * 查询全部可选组织。
     *
     * @return 组织信息列表
     */
    List<Organization> selectOrganizationOptions();

    /**
     * 根据组织代码查询组织。
     *
     * @param orgCode 组织代码
     * @return 组织信息，不存在时返回空
     */
    Organization selectByOrgCode(String orgCode);

    /**
     * 统计指定组织下的直接子组织数量。
     *
     * @param ids 组织标识集合
     * @return 子组织数量
     */
    int countChildrenByParentIds(@Param("ids") Collection<Long> ids);

    /**
     * 统计指定组织绑定的产线数量。
     *
     * @param ids 组织标识集合
     * @return 绑定产线数量
     */
    int countProductionLinesByOrganizationIds(@Param("ids") Collection<Long> ids);

    /**
     * 统计指定组织绑定的仓库数量。
     *
     * @param ids 组织标识集合
     * @return 绑定仓库数量
     */
    int countWarehousesByOrganizationIds(@Param("ids") Collection<Long> ids);
}
