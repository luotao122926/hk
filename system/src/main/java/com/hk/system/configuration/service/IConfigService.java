package com.hk.system.configuration.service;

import com.hk.system.configuration.domain.dto.ConfigDTO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.system.configuration.domain.Config;

import java.util.List;

/**
 * 参数配置 服务层
 *
 * @author hk
 */
public interface IConfigService extends IService<Config> {
    /**
     * 根据键名查询参数配置信息
     *
     * @param configKey 参数键名
     * @return 参数键值
     */
    String selectConfigByKey(String configKey);

    /**
     * 查询参数配置列表
     *
     * @param config 参数配置信息
     * @return 参数配置集合
     */
    List<Config> selectConfigList(ConfigDTO config);

    /**
     * 批量删除参数信息
     *
     * @param configIds 需要删除的参数ID
     */
    void deleteConfigByIds(Long[] configIds);

    /**
     * 加载参数缓存数据
     */
    void loadingConfigCache();

    /**
     * 清空参数缓存数据
     */
    void clearConfigCache();

    /**
     * 重置参数缓存数据
     */
    void resetConfigCache();

    /**
     * 仅根据配置键校验唯一性，不排除当前记录。
     *
     * @param configKey 配置键
     * @return 未存在相同唯一字段组合时返回 true
     */
    boolean checkConfigKeyUnique(String configKey);
}
