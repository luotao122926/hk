package com.hk.system.configuration.mapper;

import com.hk.system.configuration.domain.dto.ConfigDTO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.system.configuration.domain.Config;

import java.util.List;

/**
 * 参数配置 数据层
 *
 * @author hk
 */
public interface ConfigMapper extends BatchMapper<Config> {
    /**
     * 查询参数配置信息
     *
     * @param config 参数配置信息
     * @return 参数配置信息
     */
    Config selectConfig(Config config);

    /**
     * 查询参数配置列表
     *
     * @param config 参数配置信息
     * @return 参数配置集合
     */
    List<Config> selectConfigList(ConfigDTO config);

    /**
     * 根据键名查询参数配置信息
     *
     * @param configKey 参数键名
     * @return 参数配置信息
     */
    Config checkConfigKeyUnique(String configKey);
}
