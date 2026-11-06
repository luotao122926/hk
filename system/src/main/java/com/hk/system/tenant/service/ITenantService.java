package com.hk.system.tenant.service;

import com.hk.system.tenant.domain.dto.TenantDTO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.system.tenant.domain.Tenant;

import java.util.List;

/**
 * 租户管理服务。
 *
 * @author hk
 * @date 2026-08-12 00:00:00
 */
public interface ITenantService extends IService<Tenant> {

    /**
     * 按条件查询租户列表。
     *
     * @param tenant 查询条件
     * @return 租户列表
     */
    List<Tenant> selectTenantList(TenantDTO tenant);

    /**
     * 查询用户可访问的启用租户，系统管理账号返回全部租户。
     *
     * @param userId 用户标识
     * @return 可访问租户列表
     */
    List<Tenant> selectAccessibleTenants(Long userId);

    /**
     * 仅根据租户编码校验唯一性，不排除当前记录。
     *
     * @param tenantCode 租户编码
     * @return 未存在相同唯一字段组合时返回 true
     */
    boolean checkTenantCodeUnique(String tenantCode);

    /**
     * 仅根据数据源键校验唯一性，不排除当前记录。
     *
     * @param dataSourceKey 数据源键
     * @return 未存在相同唯一字段组合时返回 true
     */
    boolean checkDataSourceKeyUnique(String dataSourceKey);

    /**
     * 删除租户并清理角色授权。
     *
     * @param tenantIds 租户标识数组
     * @return 删除行数
     */
    int deleteTenantByIds(Long[] tenantIds);
}
