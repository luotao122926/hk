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
     * 查询业务数据源配置详情，不触发数据库连接校验。
     *
     * @param id 数据源配置标识
     * @return 数据源配置详情，不存在时返回空
     */
    SysDataSourceConfig selectDataSourceConfigById(Long id);

    /**
     * 强制实时测试指定业务数据源的数据库连通性。
     *
     * @param id 数据源配置标识
     * @throws com.hk.common.core.exception.ServiceException 配置不存在或连接校验失败时抛出
     */
    void testConnection(Long id);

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
