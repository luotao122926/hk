package com.hk.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.system.domain.SysDataSourceConfig;

import java.util.List;

/**
 * 业务数据源配置服务。
 *
 * @author hk
 * @date 2026-08-13 12:00:00
 */
public interface ISysDataSourceConfigService extends IService<SysDataSourceConfig> {

    /**
     * 查询业务数据源配置列表。
     *
     * @param config 查询条件
     * @return 业务数据源配置列表
     */
    List<SysDataSourceConfig> selectDataSourceConfigList(SysDataSourceConfig config);

    /**
     * 查询可供租户绑定的数据源配置列表。
     *
     * @return 启用的数据源配置列表
     */
    List<SysDataSourceConfig> selectOptionList();

    /**
     * 校验数据源键唯一性。
     *
     * @param config 数据源配置
     * @return 唯一时返回 true
     */
    boolean checkDataSourceKeyUnique(SysDataSourceConfig config);

    /**
     * 新增业务数据源配置。
     *
     * @param config 数据源配置
     * @return 保存结果
     */
    boolean insertDataSourceConfig(SysDataSourceConfig config);

    /**
     * 修改业务数据源配置。
     *
     * @param config 数据源配置
     * @return 修改结果
     */
    boolean updateDataSourceConfig(SysDataSourceConfig config);

    /**
     * 删除业务数据源配置。
     *
     * @param ids 数据源配置标识数组
     * @return 删除行数
     */
    int deleteDataSourceConfigByIds(Long[] ids);
}
