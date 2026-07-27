package com.hk.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.datasource.domain.DynamicDataSourceRefreshResult;
import com.hk.common.datasource.enums.DataSourceDatabaseType;
import com.hk.common.datasource.service.DynamicDataSourceManager;
import com.hk.system.domain.SysDataSourceConfig;
import com.hk.system.mapper.SysDataSourceConfigMapper;
import com.hk.system.service.ISysDataSourceConfigService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 动态数据源配置服务实现。
 *
 * @author hk
 * @date 2026-07-24 16:00:00
 */
@Service
public class SysDataSourceConfigServiceImpl
        extends ServiceImpl<SysDataSourceConfigMapper, SysDataSourceConfig>
        implements ISysDataSourceConfigService {
    /**
     * 动态数据源运行时管理器。
     */
    private final DynamicDataSourceManager dataSourceManager;

    /**
     * 创建动态数据源配置服务。
     *
     * @param dataSourceManager 动态数据源运行时管理器
     */
    public SysDataSourceConfigServiceImpl(DynamicDataSourceManager dataSourceManager) {
        this.dataSourceManager = dataSourceManager;
    }

    /**
     * 查询动态数据源配置列表。
     *
     * @param query 查询条件
     * @return 动态数据源配置列表
     */
    @Override
    public List<SysDataSourceConfig> selectDataSourceConfigList(SysDataSourceConfig query) {
        return lambdaQuery()
                .like(hasText(query.getDataSourceKey()), SysDataSourceConfig::getDataSourceKey, query.getDataSourceKey())
                .eq(hasText(query.getDatabaseType()), SysDataSourceConfig::getDatabaseType, query.getDatabaseType())
                .eq(hasText(query.getSystem()), SysDataSourceConfig::getSystem, query.getSystem())
                .eq(hasText(query.getStatus()), SysDataSourceConfig::getStatus, query.getStatus())
                .orderByAsc(SysDataSourceConfig::getDataSourceKey)
                .list();
    }

    /**
     * 新增并按状态加载动态数据源配置。
     *
     * @param config 动态数据源配置
     * @return 新增成功时返回 true
     */
    @Override
    public boolean insertDataSourceConfig(SysDataSourceConfig config) {
        normalizeConfig(config, false);
        checkDataSourceKeyUnique(config);
        boolean saved = save(config);
        if (saved && isEnabled(config)) {
            dataSourceManager.load(config);
        }
        return saved;
    }

    /**
     * 修改并刷新动态数据源配置。
     *
     * @param config 动态数据源配置
     * @return 修改成功时返回 true
     */
    @Override
    public boolean updateDataSourceConfig(SysDataSourceConfig config) {
        SysDataSourceConfig existingConfig = requireConfig(config.getId());
        if (!hasText(config.getPassword())) {
            config.setPassword(existingConfig.getPassword());
        }
        normalizeConfig(config, true);
        checkDataSourceKeyUnique(config);
        boolean updated = updateById(config);
        if (!updated) {
            return false;
        }
        if (!existingConfig.getDataSourceKey().equals(config.getDataSourceKey())) {
            dataSourceManager.unload(existingConfig.getDataSourceKey());
        }
        if (isEnabled(config)) {
            dataSourceManager.load(config);
        } else {
            dataSourceManager.unload(config.getDataSourceKey());
        }
        return true;
    }

    /**
     * 删除并卸载动态数据源配置。
     *
     * @param ids 配置主键数组
     * @return 删除成功时返回 true
     */
    @Override
    public boolean deleteDataSourceConfigByIds(Long[] ids) {
        List<SysDataSourceConfig> configs = listByIds(Arrays.asList(ids));
        boolean removed = removeByIds(Arrays.asList(ids));
        if (removed) {
            configs.forEach(config -> dataSourceManager.unload(config.getDataSourceKey()));
        }
        return removed;
    }

    /**
     * 测试已保存的动态数据源配置。
     *
     * @param id 配置主键
     */
    @Override
    public void testDataSourceConfig(Long id) {
        SysDataSourceConfig config = requireConfig(id);
        normalizeConfig(config, true);
        dataSourceManager.test(config);
    }

    /**
     * 加载已保存的动态数据源配置。
     *
     * @param id 配置主键
     */
    @Override
    public void loadDataSourceConfig(Long id) {
        SysDataSourceConfig config = requireConfig(id);
        normalizeConfig(config, true);
        dataSourceManager.load(config);
    }

    /**
     * 卸载已保存的动态数据源配置。
     *
     * @param id 配置主键
     */
    @Override
    public void unloadDataSourceConfig(Long id) {
        dataSourceManager.unload(requireConfig(id).getDataSourceKey());
    }

    /**
     * 刷新全部启用的动态数据源配置。
     *
     * @return 批量刷新结果
     */
    @Override
    public DynamicDataSourceRefreshResult refreshEnabledDataSources() {
        List<SysDataSourceConfig> configs = lambdaQuery()
                .eq(SysDataSourceConfig::getStatus, UserConstants.NORMAL)
                .orderByAsc(SysDataSourceConfig::getDataSourceKey)
                .list();
        List<SysDataSourceConfig> validConfigs = new ArrayList<>();
        List<String> failureMessages = new ArrayList<>();
        for (SysDataSourceConfig config : configs) {
            try {
                normalizeConfig(config, true);
                validConfigs.add(config);
            } catch (RuntimeException exception) {
                failureMessages.add(config.getDataSourceKey() + "：" + exception.getMessage());
            }
        }
        DynamicDataSourceRefreshResult runtimeResult = dataSourceManager.refresh(validConfigs);
        failureMessages.addAll(runtimeResult.getFailureMessages());
        return new DynamicDataSourceRefreshResult(
                configs.size(), runtimeResult.getSuccessCount(), failureMessages.size(),
                runtimeResult.getLoadedKeys(), failureMessages);
    }

    /**
     * 获取当前成功加载的数据源键。
     *
     * @return 当前成功加载的数据源键
     */
    @Override
    public List<String> getLoadedDataSourceKeys() {
        return dataSourceManager.getLoadedKeys();
    }

    /**
     * 标准化数据库类型、驱动、校验 SQL 和连接池参数。
     *
     * @param config 动态数据源配置
     * @param allowExistingPassword 是否允许使用数据库中已有密码
     */
    private void normalizeConfig(SysDataSourceConfig config, boolean allowExistingPassword) {
        if (config == null) {
            throw new ServiceException("动态数据源配置不能为空");
        }
        config.setDataSourceKey(trim(config.getDataSourceKey()));
        config.setUrl(trim(config.getUrl()));
        config.setUsername(trim(config.getUsername()));
        if (!allowExistingPassword && !hasText(config.getPassword())) {
            throw new ServiceException("数据库密码不能为空");
        }
        DataSourceDatabaseType databaseType = DataSourceDatabaseType.resolve(config.getDatabaseType(), config.getUrl());
        config.setDatabaseType(databaseType.getCode());
        if (!hasText(config.getDriverClassName())) {
            config.setDriverClassName(databaseType.getDriverClassName());
        }
        if (!hasText(config.getValidationQuery())) {
            config.setValidationQuery(databaseType.getValidationQuery());
        }
        if (!hasText(config.getStatus())) {
            config.setStatus(UserConstants.NORMAL);
        }
        config.setInitialSize(defaultValue(config.getInitialSize(), 1));
        config.setMinIdle(defaultValue(config.getMinIdle(), 1));
        config.setMaxActive(defaultValue(config.getMaxActive(), 20));
        config.setMaxWait(defaultValue(config.getMaxWait(), 60000));
        config.setConnectTimeout(defaultValue(config.getConnectTimeout(), 30000));
        config.setSocketTimeout(defaultValue(config.getSocketTimeout(), 60000));
        config.setTestWhileIdle(defaultValue(config.getTestWhileIdle(), "1"));
        config.setTestOnBorrow(defaultValue(config.getTestOnBorrow(), "0"));
        config.setTestOnReturn(defaultValue(config.getTestOnReturn(), "0"));
        config.setKeepAlive(defaultValue(config.getKeepAlive(), "1"));
        config.setTimeBetweenEvictionRunsMillis(defaultValue(config.getTimeBetweenEvictionRunsMillis(), 60000L));
        config.setMinEvictableIdleTimeMillis(defaultValue(config.getMinEvictableIdleTimeMillis(), 300000L));
        config.setMaxEvictableIdleTimeMillis(defaultValue(config.getMaxEvictableIdleTimeMillis(), 900000L));
    }

    /**
     * 校验数据源键唯一性。
     *
     * @param config 动态数据源配置
     */
    private void checkDataSourceKeyUnique(SysDataSourceConfig config) {
        long count = lambdaQuery()
                .eq(SysDataSourceConfig::getDataSourceKey, config.getDataSourceKey())
                .ne(config.getId() != null, SysDataSourceConfig::getId, config.getId())
                .count();
        if (count > 0) {
            throw new ServiceException("数据源键已经存在：" + config.getDataSourceKey());
        }
    }

    /**
     * 获取必定存在的数据源配置。
     *
     * @param id 配置主键
     * @return 动态数据源配置
     */
    private SysDataSourceConfig requireConfig(Long id) {
        if (id == null) {
            throw new ServiceException("数据源配置主键不能为空");
        }
        SysDataSourceConfig config = getById(id);
        if (config == null) {
            throw new ServiceException("动态数据源配置不存在");
        }
        return config;
    }

    /**
     * 判断配置是否启用。
     *
     * @param config 动态数据源配置
     * @return 启用时返回 true
     */
    private boolean isEnabled(SysDataSourceConfig config) {
        return UserConstants.NORMAL.equals(config.getStatus());
    }

    /**
     * 获取整数配置或默认值。
     *
     * @param value 配置值
     * @param defaultValue 默认值
     * @return 最终配置值
     */
    private Integer defaultValue(Integer value, Integer defaultValue) {
        return value == null ? defaultValue : value;
    }

    /**
     * 获取长整数配置或默认值。
     *
     * @param value 配置值
     * @param defaultValue 默认值
     * @return 最终配置值
     */
    private Long defaultValue(Long value, Long defaultValue) {
        return value == null ? defaultValue : value;
    }

    /**
     * 获取字符串配置或默认值。
     *
     * @param value 配置值
     * @param defaultValue 默认值
     * @return 最终配置值
     */
    private String defaultValue(String value, String defaultValue) {
        return hasText(value) ? value : defaultValue;
    }

    /**
     * 去除字符串首尾空白。
     *
     * @param value 原始字符串
     * @return 去除首尾空白后的字符串
     */
    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    /**
     * 判断字符串是否包含有效内容。
     *
     * @param value 待判断字符串
     * @return 包含有效内容时返回 true
     */
    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
