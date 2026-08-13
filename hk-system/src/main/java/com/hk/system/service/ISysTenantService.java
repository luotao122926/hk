package com.hk.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.system.domain.SysTenant;

import java.util.List;

/**
 * 租户管理服务。
 *
 * @author hk
 * @date 2026-08-12 00:00:00
 */
public interface ISysTenantService extends IService<SysTenant> {

    /**
     * 按条件查询租户列表。
     *
     * @param tenant 查询条件
     * @return 租户列表
     */
    List<SysTenant> selectTenantList(SysTenant tenant);

    /**
     * 查询用户可访问的启用租户，系统管理账号返回全部租户。
     *
     * @param userId 用户标识
     * @return 可访问租户列表
     */
    List<SysTenant> selectAccessibleTenants(Long userId);

    /**
     * 校验租户编码是否唯一。
     *
     * @param tenant 租户信息
     * @return 唯一时返回 true
     */
    boolean checkTenantCodeUnique(SysTenant tenant);

    /**
     * 校验数据源键是否只绑定一个租户。
     *
     * @param tenant 租户信息
     * @return 唯一时返回 true
     */
    boolean checkDataSourceKeyUnique(SysTenant tenant);

    /**
     * 删除租户并清理角色授权。
     *
     * @param tenantIds 租户标识数组
     * @return 删除行数
     */
    int deleteTenantByIds(Long[] tenantIds);
}
