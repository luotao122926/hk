package com.hk.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.common.datasource.domain.DynamicDataSourceRefreshResult;
import com.hk.system.domain.SysDataSourceConfig;

import java.util.List;

/**
 * 动态数据源配置服务接口。
 *
 * @author hk
 * @date 2026-07-24 16:00:00
 */
public interface ISysDataSourceConfigService extends IService<SysDataSourceConfig> {
    /**
     * 查询动态数据源配置列表。
     *
     * @param query 查询条件
     * @return 动态数据源配置列表
     */
    List<SysDataSourceConfig> selectDataSourceConfigList(SysDataSourceConfig query);

    /**
     * 新增并按状态加载动态数据源配置。
     *
     * @param config 动态数据源配置
     * @return 新增成功时返回 true
     */
    boolean insertDataSourceConfig(SysDataSourceConfig config);

    /**
     * 修改并刷新动态数据源配置。
     *
     * @param config 动态数据源配置
     * @return 修改成功时返回 true
     */
    boolean updateDataSourceConfig(SysDataSourceConfig config);

    /**
     * 删除并卸载动态数据源配置。
     *
     * @param ids 配置主键数组
     * @return 删除成功时返回 true
     */
    boolean deleteDataSourceConfigByIds(Long[] ids);

    /**
     * 测试已保存的动态数据源配置。
     *
     * @param id 配置主键
     */
    void testDataSourceConfig(Long id);

    /**
     * 加载已保存的动态数据源配置。
     *
     * @param id 配置主键
     */
    void loadDataSourceConfig(Long id);

    /**
     * 卸载已保存的动态数据源配置。
     *
     * @param id 配置主键
     */
    void unloadDataSourceConfig(Long id);

    /**
     * 刷新全部启用的动态数据源配置。
     *
     * @return 批量刷新结果
     */
    DynamicDataSourceRefreshResult refreshEnabledDataSources();

    /**
     * 获取当前成功加载的数据源键。
     *
     * @return 当前成功加载的数据源键
     */
    List<String> getLoadedDataSourceKeys();
}
