package com.hk.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.StringUtils;
import com.hk.system.api.domain.SysUser;
import com.hk.system.domain.SysDataSourceConfig;
import com.hk.system.domain.SysTenant;
import com.hk.system.mapper.SysDataSourceConfigMapper;
import com.hk.system.mapper.SysTenantMapper;
import com.hk.system.service.ISysTenantService;
import com.hk.system.service.ISysUserService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

/**
 * 租户管理服务实现。
 *
 * @author hk
 * @date 2026-08-13 00:00:00
 */
@Service
public class SysTenantServiceImpl extends ServiceImpl<SysTenantMapper, SysTenant> implements ISysTenantService {

    /**
     * 租户数据访问层。
     */
    @Resource
    private SysTenantMapper tenantMapper;

    /**
     * 数据源配置数据访问层。
     */
    @Resource
    private SysDataSourceConfigMapper dataSourceConfigMapper;

    /**
     * 用户管理服务。
     */
    @Resource
    private ISysUserService userService;

    /**
     * 查询租户列表。
     *
     * @param tenant 查询条件
     * @return 租户列表
     */
    @Override
    public List<SysTenant> selectTenantList(SysTenant tenant) {
        return tenantMapper.selectTenantList(tenant);
    }

    /**
     * 查询用户可访问租户。
     *
     * @param userId 用户标识
     * @return 可访问租户列表
     */
    @Override
    public List<SysTenant> selectAccessibleTenants(Long userId) {
        SysUser user = userService.selectUserById(userId);
        if (user == null) {
            throw new ServiceException("当前用户不存在");
        }
        return UserConstants.SYSTEM_PLATFORM_USER.equals(user.getUserType())
                ? tenantMapper.selectAllEnabled()
                : tenantMapper.selectEnabledByUserId(userId);
    }

    /**
     * 校验租户编码唯一性。
     *
     * @param tenant 租户信息
     * @return 唯一时返回 true
     */
    @Override
    public boolean checkTenantCodeUnique(SysTenant tenant) {
        SysTenant existing = tenantMapper.selectByTenantCode(tenant.getTenantCode());
        Long tenantId = tenant.getTenantId() == null ? -1L : tenant.getTenantId();
        return existing == null || existing.getTenantId().longValue() == tenantId.longValue();
    }

    /**
     * 校验数据源键唯一性。
     *
     * @param tenant 租户信息
     * @return 唯一时返回 true
     */
    @Override
    public boolean checkDataSourceKeyUnique(SysTenant tenant) {
        SysTenant existing = tenantMapper.selectByDataSourceKey(tenant.getDataSourceKey());
        Long tenantId = tenant.getTenantId() == null ? -1L : tenant.getTenantId();
        return existing == null || existing.getTenantId().longValue() == tenantId.longValue();
    }

    /**
     * 保存租户前校验数据源键。
     *
     * @param entity 租户信息
     * @return 保存结果
     */
    @Override
    public boolean save(SysTenant entity) {
        validateDataSource(entity.getDataSourceKey());
        return super.save(entity);
    }

    /**
     * 修改租户前校验数据源键。
     *
     * @param entity 租户信息
     * @return 修改结果
     */
    @Override
    public boolean updateById(SysTenant entity) {
        validateDataSource(entity.getDataSourceKey());
        return super.updateById(entity);
    }

    /**
     * 删除租户及关联授权。
     *
     * @param tenantIds 租户标识数组
     * @return 删除行数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteTenantByIds(Long[] tenantIds) {
        if (tenantIds == null || tenantIds.length == 0) {
            return 0;
        }
        baseMapper.deleteRoleTenantByTenantIds(tenantIds);
        return removeBatchByIds(Arrays.asList(tenantIds)) ? tenantIds.length : 0;
    }

    /**
     * 校验关联数据源键存在且启用。
     *
     * @param dataSourceKey 数据源键
     */
    private void validateDataSource(String dataSourceKey) {
        SysDataSourceConfig config = dataSourceConfigMapper.selectOne(
                new LambdaQueryWrapper<SysDataSourceConfig>()
                        .eq(SysDataSourceConfig::getDataSourceKey, dataSourceKey));
        if (config == null) {
            throw new ServiceException("关联的数据源键不存在");
        }
        if (!StringUtils.equals(UserConstants.NORMAL, config.getStatus())) {
            throw new ServiceException("关联的数据源键已停用");
        }
    }
}
