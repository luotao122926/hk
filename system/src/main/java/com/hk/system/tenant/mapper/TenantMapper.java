package com.hk.system.tenant.mapper;

import com.hk.system.tenant.domain.dto.TenantDTO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.system.tenant.domain.Tenant;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 租户数据访问层。
 *
 * @author hk
 * @date 2026-08-12 00:00:00
 */
public interface TenantMapper extends BatchMapper<Tenant> {

    /**
     * 按条件查询租户列表。
     *
     * @param tenant 查询条件
     * @return 租户列表
     */
    List<Tenant> selectTenantList(TenantDTO tenant);

    /**
     * 根据租户编码查询租户。
     *
     * @param tenantCode 租户编码
     * @return 租户信息
     */
    Tenant selectByTenantCode(String tenantCode);

    /**
     * 根据数据源键查询租户。
     *
     * @param dataSourceKey 数据源键
     * @return 租户信息
     */
    Tenant selectByDataSourceKey(String dataSourceKey);

    /**
     * 查询用户通过角色获得的启用租户。
     *
     * @param userId 用户标识
     * @return 租户列表
     */
    List<Tenant> selectEnabledByUserId(Long userId);

    /**
     * 查询全部启用租户。
     *
     * @return 租户列表
     */
    List<Tenant> selectAllEnabled();

    /**
     * 判断用户角色是否允许访问目标租户。
     *
     * @param userId   用户标识
     * @param tenantId 租户标识
     * @return 匹配关系数量
     */
    int countUserTenantAccess(@Param("userId") Long userId, @Param("tenantId") Long tenantId);

    /**
     * 按租户标识批量清理角色租户关系。
     *
     * @param tenantIds 租户标识数组
     * @return 删除行数
     */
    int deleteRoleTenantByTenantIds(Long[] tenantIds);
}
