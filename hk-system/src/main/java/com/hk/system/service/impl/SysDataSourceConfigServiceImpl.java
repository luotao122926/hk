package com.hk.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.datasource.model.TenantDataSourceConfig;
import com.hk.common.datasource.service.TenantRuntimeDataSourceManager;
import com.hk.system.domain.SysDataSourceConfig;
import com.hk.system.mapper.SysDataSourceConfigMapper;
import com.hk.system.service.ISysDataSourceConfigService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * 业务数据源配置服务实现。
 *
 * @author hk
 * @date 2026-08-14 13:00:58
 */
@Service
public class SysDataSourceConfigServiceImpl
        extends ServiceImpl<SysDataSourceConfigMapper, SysDataSourceConfig>
        implements ISysDataSourceConfigService {

    /**
     * 租户运行时数据源管理器提供者。
     */
    private final ObjectProvider<TenantRuntimeDataSourceManager> dataSourceManagerProvider;

    /**
     * 创建业务数据源配置服务。
     *
     * @param dataSourceManagerProvider 租户运行时数据源管理器提供者
     */
    public SysDataSourceConfigServiceImpl(ObjectProvider<TenantRuntimeDataSourceManager> dataSourceManagerProvider) {
        this.dataSourceManagerProvider = dataSourceManagerProvider;
    }

    /**
     * 查询业务数据源配置列表。
     *
     * @param config 查询条件
     * @return 业务数据源配置列表
     */
    @Override
    public List<SysDataSourceConfig> selectDataSourceConfigList(SysDataSourceConfig config) {
        LambdaQueryWrapper<SysDataSourceConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(config.getDataSourceKey()), SysDataSourceConfig::getDataSourceKey,
                config.getDataSourceKey());
        wrapper.eq(StringUtils.isNotBlank(config.getStatus()), SysDataSourceConfig::getStatus, config.getStatus());
        wrapper.orderByAsc(SysDataSourceConfig::getDataSourceKey);
        return list(wrapper);
    }

    /**
     * 查询可供租户绑定的数据源配置列表。
     *
     * @return 启用的数据源配置列表
     */
    @Override
    public List<SysDataSourceConfig> selectOptionList() {
        return list(new LambdaQueryWrapper<SysDataSourceConfig>()
                .eq(SysDataSourceConfig::getStatus, UserConstants.NORMAL)
                .orderByAsc(SysDataSourceConfig::getDataSourceKey));
    }

    /**
     * 查询业务数据源配置详情，不触发数据库连接校验。
     *
     * @param id 数据源配置标识
     * @return 数据源配置详情，不存在时返回空
     */
    @Override
    public SysDataSourceConfig selectDataSourceConfigById(Long id) {
        return getById(id);
    }

    /**
     * 强制实时测试指定业务数据源的数据库连通性。
     *
     * @param id 数据源配置标识
     */
    @Override
    public void testConnection(Long id) {
        SysDataSourceConfig config = getById(id);
        if (config == null) {
            throw new ServiceException("数据源配置不存在");
        }
        TenantRuntimeDataSourceManager manager = dataSourceManagerProvider.getIfAvailable();
        if (manager == null) {
            throw new ServiceException("运行时数据源管理器未启用，无法校验数据库连接");
        }
        manager.validateConnection(toRuntimeConfig(config));
    }

    /**
     * 校验数据源键唯一性。
     *
     * @param config 数据源配置
     * @return 唯一时返回 true
     */
    @Override
    public boolean checkDataSourceKeyUnique(SysDataSourceConfig config) {
        SysDataSourceConfig existing = getOne(new LambdaQueryWrapper<SysDataSourceConfig>()
                .eq(SysDataSourceConfig::getDataSourceKey, config.getDataSourceKey()), false);
        long id = config.getId() == null ? -1L : config.getId();
        return existing == null || existing.getId() == id;
    }

    /**
     * 新增业务数据源配置。
     *
     * @param config 数据源配置
     * @return 保存结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertDataSourceConfig(SysDataSourceConfig config) {
        validateRequired(config, true);
        validateConnection(config);
        boolean result = save(config);
        if (result) {
            afterCommit(() -> synchronizeRuntimeDataSource(config, null));
        }
        return result;
    }

    /**
     * 修改业务数据源配置。
     *
     * @param config 数据源配置
     * @return 修改结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateDataSourceConfig(SysDataSourceConfig config) {
        validateRequired(config, false);
        SysDataSourceConfig existing = getById(config.getId());
        if (existing == null) {
            throw new ServiceException("数据源配置不存在");
        }
        if (StringUtils.isBlank(config.getPassword())) {
            config.setPassword(existing.getPassword());
        }
        if (requiresConnectionValidation(existing, config)) {
            validateConnection(config);
        }
        boolean result = updateById(config);
        if (result) {
            afterCommit(() -> synchronizeRuntimeDataSource(config, existing.getDataSourceKey()));
        }
        return result;
    }

    /**
     * 删除业务数据源配置。
     *
     * @param ids 数据源配置标识数组
     * @return 删除行数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteDataSourceConfigByIds(Long[] ids) {
        if (ids == null || ids.length == 0) {
            return 0;
        }
        List<SysDataSourceConfig> existingConfigs = listByIds(Arrays.asList(ids));
        boolean result = removeBatchByIds(Arrays.asList(ids));
        if (result) {
            afterCommit(() -> removeRuntimeDataSources(existingConfigs));
        }
        return result ? ids.length : 0;
    }

    /**
     * 校验必填连接配置。
     *
     * @param config 数据源配置
     * @param requirePassword 是否要求密码
     */
    private void validateRequired(SysDataSourceConfig config, boolean requirePassword) {
        if (StringUtils.isBlank(config.getDataSourceKey())) {
            throw new ServiceException("数据源键不能为空");
        }
        if (StringUtils.isBlank(config.getUrl())) {
            throw new ServiceException("JDBC连接地址不能为空");
        }
        if (StringUtils.isBlank(config.getUsername())) {
            throw new ServiceException("数据库用户名不能为空");
        }
        if (StringUtils.isBlank(config.getDriverClassName())) {
            throw new ServiceException("驱动类名不能为空");
        }
        if (requirePassword && StringUtils.isBlank(config.getPassword())) {
            throw new ServiceException("数据库密码不能为空");
        }
    }

    /**
     * 根据当前配置增量更新单个运行时业务数据源。
     *
     * @param config 当前数据源配置
     * @param previousDataSourceKey 修改前的数据源键，新增时为空
     */
    private void synchronizeRuntimeDataSource(SysDataSourceConfig config, String previousDataSourceKey) {
        TenantRuntimeDataSourceManager manager = dataSourceManagerProvider.getIfAvailable();
        if (manager == null) {
            return;
        }
        if (UserConstants.NORMAL.equals(config.getStatus())) {
            manager.registerDataSource(toRuntimeConfig(config));
        } else {
            manager.removeDataSource(config.getDataSourceKey());
        }
        if (StringUtils.isNotBlank(previousDataSourceKey)
                && !Objects.equals(previousDataSourceKey, config.getDataSourceKey())) {
            manager.removeDataSource(previousDataSourceKey);
        }
    }

    /**
     * 移除指定配置对应的运行时业务数据源。
     *
     * @param configs 待移除的数据源配置集合
     */
    private void removeRuntimeDataSources(List<SysDataSourceConfig> configs) {
        TenantRuntimeDataSourceManager manager = dataSourceManagerProvider.getIfAvailable();
        if (manager == null || configs == null) {
            return;
        }
        configs.stream()
                .map(SysDataSourceConfig::getDataSourceKey)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .forEach(manager::removeDataSource);
    }

    /**
     * 将数据库实体转换为运行时数据源配置。
     *
     * @param config 数据库数据源配置
     * @return 运行时数据源配置
     */
    private TenantDataSourceConfig toRuntimeConfig(SysDataSourceConfig config) {
        TenantDataSourceConfig runtimeConfig = new TenantDataSourceConfig();
        runtimeConfig.setDataSourceKey(config.getDataSourceKey());
        runtimeConfig.setUrl(config.getUrl());
        runtimeConfig.setUsername(config.getUsername());
        runtimeConfig.setPassword(config.getPassword());
        runtimeConfig.setDriverClassName(config.getDriverClassName());
        runtimeConfig.setMinIdle(config.getMinIdle());
        runtimeConfig.setMaxActive(config.getMaxActive());
        runtimeConfig.setMaxWait(config.getMaxWait());
        return runtimeConfig;
    }

    /**
     * 新增、编辑保存前校验单个业务数据源配置的数据库连通性。
     *
     * @param config 数据源配置
     */
    private void validateConnection(SysDataSourceConfig config) {
        TenantRuntimeDataSourceManager manager = dataSourceManagerProvider.getIfAvailable();
        if (manager == null) {
            throw new ServiceException("运行时数据源管理器未启用，无法校验数据库连接");
        }
        manager.validateConnection(toRuntimeConfig(config));
    }

    /**
     * 判断修改内容是否影响数据库连接，或是否需要在启用前验证连接。
     *
     * @param existing 修改前的数据源配置
     * @param current 修改后的数据源配置
     * @return 需要实时连接校验时返回 true
     */
    private boolean requiresConnectionValidation(SysDataSourceConfig existing, SysDataSourceConfig current) {
        boolean enabledNow = UserConstants.NORMAL.equals(current.getStatus());
        boolean enabledBefore = UserConstants.NORMAL.equals(existing.getStatus());
        return enabledNow && (!enabledBefore
                || !Objects.equals(existing.getDataSourceKey(), current.getDataSourceKey())
                || !Objects.equals(existing.getUrl(), current.getUrl())
                || !Objects.equals(existing.getUsername(), current.getUsername())
                || !Objects.equals(existing.getPassword(), current.getPassword())
                || !Objects.equals(existing.getDriverClassName(), current.getDriverClassName())
                || !Objects.equals(existing.getMinIdle(), current.getMinIdle())
                || !Objects.equals(existing.getMaxActive(), current.getMaxActive())
                || !Objects.equals(existing.getMaxWait(), current.getMaxWait()));
    }

    /**
     * 在当前数据库事务提交后执行运行时数据源变更。
     *
     * @param action 提交后执行的变更操作
     */
    private void afterCommit(Runnable action) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            action.run();
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            /**
             * 数据库事务提交后执行运行时数据源变更。
             */
            @Override
            public void afterCommit() {
                action.run();
            }
        });
    }
}
