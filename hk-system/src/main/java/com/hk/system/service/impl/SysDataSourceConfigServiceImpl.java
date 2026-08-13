package com.hk.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.datasource.service.TenantRuntimeDataSourceManager;
import com.hk.system.domain.SysDataSourceConfig;
import com.hk.system.mapper.SysDataSourceConfigMapper;
import com.hk.system.service.ISysDataSourceConfigService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

/**
 * 业务数据源配置服务实现。
 *
 * @author hk
 * @date 2026-08-13 12:00:00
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
        wrapper.eq(StringUtils.isNotBlank(config.getDatabaseType()), SysDataSourceConfig::getDatabaseType,
                config.getDatabaseType());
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
     * 校验数据源键唯一性。
     *
     * @param config 数据源配置
     * @return 唯一时返回 true
     */
    @Override
    public boolean checkDataSourceKeyUnique(SysDataSourceConfig config) {
        SysDataSourceConfig existing = getOne(new LambdaQueryWrapper<SysDataSourceConfig>()
                .eq(SysDataSourceConfig::getDataSourceKey, config.getDataSourceKey()), false);
        Long id = config.getId() == null ? -1L : config.getId();
        return existing == null || existing.getId().longValue() == id.longValue();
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
        boolean result = save(config);
        refreshRuntimeDataSources();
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
        if (StringUtils.isBlank(config.getPassword())) {
            SysDataSourceConfig existing = getById(config.getId());
            config.setPassword(existing == null ? null : existing.getPassword());
        }
        boolean result = updateById(config);
        refreshRuntimeDataSources();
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
        boolean result = removeBatchByIds(Arrays.asList(ids));
        refreshRuntimeDataSources();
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
     * 刷新运行时业务数据源。
     */
    private void refreshRuntimeDataSources() {
        TenantRuntimeDataSourceManager manager = dataSourceManagerProvider.getIfAvailable();
        if (manager != null) {
            manager.refreshAll();
        }
    }
}
