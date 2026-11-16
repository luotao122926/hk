package com.hk.system.datasource.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.system.datasource.domain.DataSourceConfig;

import java.util.List;

/**
 * 业务数据源配置服务。
 *
 * @author hk
 * @date 2026-08-13 12:00:00
 */
public interface IDataSourceConfigService extends IService<DataSourceConfig> {

    /**
     * 查询业务数据源配置列表。
     *
     * @param config 查询条件
     * @return 业务数据源配置列表
     */
    List<DataSourceConfig> selectDataSourceConfigList(DataSourceConfig config);

    /**
     * 查询可供租户绑定的数据源配置列表。
     *
     * @return 启用的数据源配置列表
     */
    List<DataSourceConfig> selectOptionList();

    /**
     * 查询业务数据源配置详情，不触发数据库连接校验。
     *
     * @param id 数据源配置标识
     * @return 数据源配置详情，不存在时返回空
     */
    DataSourceConfig selectDataSourceConfigById(Long id);

    /**
     * 强制实时测试指定业务数据源的数据库连通性。
     *
     * @param id 数据源配置标识
     * @throws com.hk.common.core.exception.ServiceException 配置不存在或连接校验失败时抛出
     */
    void testConnection(Long id);

    /**
     * 仅根据数据源键校验唯一性，不排除当前记录。
     *
     * @param dataSourceKey 数据源键
     * @return 未存在相同唯一字段组合时返回 true
     */
    boolean checkDataSourceKeyUnique(String dataSourceKey);

    /**
     * 新增业务数据源配置。
     *
     * @param config 数据源配置
     * @return 保存结果
     */
    boolean insertDataSourceConfig(DataSourceConfig config);

    /**
     * 修改业务数据源配置。
     *
     * @param config 数据源配置
     * @return 修改结果
     */
    boolean updateDataSourceConfig(DataSourceConfig config);

    /**
     * 删除业务数据源配置。
     *
     * @param ids 数据源配置标识数组
     * @return 删除行数
     */
    int deleteDataSourceConfigByIds(Long[] ids);
}
