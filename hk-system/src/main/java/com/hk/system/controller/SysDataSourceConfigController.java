package com.hk.system.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.domain.SysDataSourceConfig;
import com.hk.system.service.ISysDataSourceConfigService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 动态数据源配置管理接口。
 *
 * @author hk
 * @date 2026-07-24 16:00:00
 */
@RestController
@RequestMapping("/dataSource")
public class SysDataSourceConfigController extends BaseController {
    /**
     * 动态数据源配置服务。
     */
    private final ISysDataSourceConfigService dataSourceConfigService;

    /**
     * 创建动态数据源配置管理接口。
     *
     * @param dataSourceConfigService 动态数据源配置服务
     */
    public SysDataSourceConfigController(ISysDataSourceConfigService dataSourceConfigService) {
        this.dataSourceConfigService = dataSourceConfigService;
    }

    /**
     * 查询动态数据源配置列表。
     *
     * @param query 查询条件
     * @return 分页后的动态数据源配置列表
     */
    @GetMapping("/list")
    public TableDataInfo list(SysDataSourceConfig query) {
        startPage();
        List<SysDataSourceConfig> list = dataSourceConfigService.selectDataSourceConfigList(query);
        return getDataTable(list);
    }

    /**
     * 获取动态数据源配置详情。
     *
     * @param id 配置主键
     * @return 动态数据源配置详情
     */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(dataSourceConfigService.getById(id));
    }

    /**
     * 新增动态数据源配置并按状态加载。
     *
     * @param config 动态数据源配置
     * @return 操作结果
     */
    @Log(title = "动态数据源管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody SysDataSourceConfig config) {
        config.setCreateBy(SecurityUtils.getUsername());
        return toAjax(dataSourceConfigService.insertDataSourceConfig(config));
    }

    /**
     * 修改动态数据源配置并刷新运行时数据源。
     *
     * @param config 动态数据源配置
     * @return 操作结果
     */
    @Log(title = "动态数据源管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody SysDataSourceConfig config) {
        config.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(dataSourceConfigService.updateDataSourceConfig(config));
    }

    /**
     * 删除并卸载动态数据源配置。
     *
     * @param ids 配置主键数组
     * @return 操作结果
     */
    @Log(title = "动态数据源管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(dataSourceConfigService.deleteDataSourceConfigByIds(ids));
    }

    /**
     * 测试已保存的数据源连接。
     *
     * @param id 配置主键
     * @return 操作结果
     */
    @Log(title = "动态数据源管理", businessType = BusinessType.OTHER)
    @PostMapping("/{id}/test")
    public AjaxResult test(@PathVariable Long id) {
        dataSourceConfigService.testDataSourceConfig(id);
        return success("数据库连接测试成功");
    }

    /**
     * 加载或刷新指定数据源。
     *
     * @param id 配置主键
     * @return 操作结果
     */
    @Log(title = "动态数据源管理", businessType = BusinessType.OTHER)
    @PostMapping("/{id}/load")
    public AjaxResult load(@PathVariable Long id) {
        dataSourceConfigService.loadDataSourceConfig(id);
        return success();
    }

    /**
     * 卸载指定数据源。
     *
     * @param id 配置主键
     * @return 操作结果
     */
    @Log(title = "动态数据源管理", businessType = BusinessType.OTHER)
    @DeleteMapping("/{id}/unload")
    public AjaxResult unload(@PathVariable Long id) {
        dataSourceConfigService.unloadDataSourceConfig(id);
        return success();
    }

    /**
     * 刷新全部启用的数据源。
     *
     * @return 批量刷新结果
     */
    @Log(title = "动态数据源管理", businessType = BusinessType.OTHER)
    @PostMapping("/refresh")
    public AjaxResult refresh() {
        return success(dataSourceConfigService.refreshEnabledDataSources());
    }

    /**
     * 获取当前已加载的数据源键。
     *
     * @return 当前已加载的数据源键
     */
    @GetMapping("/loadedKeys")
    public AjaxResult loadedKeys() {
        return success(dataSourceConfigService.getLoadedDataSourceKeys());
    }
}
