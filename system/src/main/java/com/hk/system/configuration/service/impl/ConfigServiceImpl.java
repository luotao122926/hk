package com.hk.system.configuration.service.impl;

import com.hk.system.configuration.domain.dto.ConfigDTO;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.common.core.constant.CacheConstants;
import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.core.utils.text.Convert;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.datasource.utils.BatchQueryUtils;
import com.hk.common.redis.service.RedisService;
import com.hk.system.configuration.domain.Config;
import com.hk.system.configuration.domain.vo.ConfigVO;
import com.hk.system.configuration.mapper.ConfigMapper;
import com.hk.system.configuration.service.IConfigService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Arrays;
import java.util.List;

/**
 * 参数配置 服务层实现
 *
 * @author hk
 */
@Service
public class ConfigServiceImpl extends BaseServiceImpl<ConfigMapper, Config, ConfigVO> implements IConfigService {
    @Resource
    private ConfigMapper configMapper;

    @Resource
    private RedisService redisService;

    /**
     * 项目启动时，初始化参数到缓存
     */
    @PostConstruct
    public void init() {
        loadingConfigCache();
    }

    /**
     * 根据键名查询参数配置信息
     *
     * @param configKey 参数key
     * @return 参数键值
     */
    @Override
    public String selectConfigByKey(String configKey) {
        String configValue = Convert.toStr(redisService.getCacheObject(getCacheKey(configKey)));
        if (StringUtils.isNotEmpty(configValue)) {
            return configValue;
        }
        Config config = new Config();
        config.setConfigKey(configKey);
        Config retConfig = configMapper.selectConfig(config);
        if (StringUtils.isNotNull(retConfig)) {
            redisService.setCacheObject(getCacheKey(configKey), retConfig.getConfigValue());
            return retConfig.getConfigValue();
        }
        return StringUtils.EMPTY;
    }

    /**
     * 查询参数配置列表
     *
     * @param config 参数配置信息
     * @return 参数配置集合
     */
    @Override
    public List<Config> selectConfigList(ConfigDTO config) {
        return queryWithDataPermission(config != null && config.isSkipDataPermission(), "selectConfigList",
                () -> configMapper.selectConfigList(config));
    }

    @Override
    public boolean save(Config config) {
        boolean result = super.save(config);
        if (result) {
            redisService.setCacheObject(getCacheKey(config.getConfigKey()), config.getConfigValue());
        }
        return result;
    }

    @Override
    public boolean updateById(Config config) {
        Config temp = getById(config.getId());
        if (temp != null && !StringUtils.equals(temp.getConfigKey(), config.getConfigKey())) {
            redisService.deleteObject(getCacheKey(temp.getConfigKey()));
        }

        boolean result = super.updateById(config);
        if (result) {
            redisService.setCacheObject(getCacheKey(config.getConfigKey()), config.getConfigValue());
        }
        return result;
    }

    /**
     * 批量删除参数信息
     *
     * @param configIds 需要删除的参数ID
     */
    @Override
    public void deleteConfigByIds(Long[] configIds) {
        List<Config> configs = BatchQueryUtils.query(Arrays.asList(configIds), batch -> configMapper.selectList(
                Wrappers.<Config>lambdaQuery().in(Config::getId, batch)));
        for (Config config : configs) {
            if (StringUtils.equals(UserConstants.YES, config.getConfigType())) {
                throw new ServiceException(String.format("内置参数【%s】不能删除 ", config.getConfigKey()));
            }
        }
        if (removeBatchByIds(Arrays.asList(configIds))) {
            redisService.deleteObject(configs.stream().map(config -> getCacheKey(config.getConfigKey())).toList());
        }
    }

    /**
     * 加载参数缓存数据
     */
    @Override
    public void loadingConfigCache() {
        List<Config> configsList = configMapper.selectConfigList(new ConfigDTO());
        for (Config config : configsList) {
            redisService.setCacheObject(getCacheKey(config.getConfigKey()), config.getConfigValue());
        }
    }

    /**
     * 清空参数缓存数据
     */
    @Override
    public void clearConfigCache() {
        Collection<String> keys = redisService.keys(CacheConstants.SYS_CONFIG_KEY + "*");
        redisService.deleteObject(keys);
    }

    /**
     * 重置参数缓存数据
     */
    @Override
    public void resetConfigCache() {
        clearConfigCache();
        loadingConfigCache();
    }

    /**
     * 仅根据配置键校验唯一性，不排除当前记录。
     *
     * @param configKey 配置键
     * @return 未存在相同唯一字段组合时返回 true
     */
    @Override
    public boolean checkConfigKeyUnique(String configKey) {
        return configMapper.checkConfigKeyUnique(configKey) == null;
    }

    /**
     * 设置cache key
     *
     * @param configKey 参数键
     * @return 缓存键key
     */
    private String getCacheKey(String configKey) {
        return CacheConstants.SYS_CONFIG_KEY + configKey;
    }
}
