package com.hk.system.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.convert.SysDataSourceConfigConvert;
import com.hk.system.domain.SysDataSourceConfig;
import com.hk.system.domain.dto.SysDataSourceConfigDTO;
import com.hk.system.service.ISysDataSourceConfigService;
import jakarta.annotation.Resource;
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
 * 业务数据源配置接口。
 *
 * @author hk
 * @date 2026-08-13 12:00:00
 */
@RestController
@RequestMapping("/dataSourceConfig")
public class SysDataSourceConfigController extends BaseController {

    /**
     * 业务数据源配置服务。
     */
    @Resource
    private ISysDataSourceConfigService dataSourceConfigService;

    /**
     * 业务数据源配置模型转换器。
     */
    @Resource
    private SysDataSourceConfigConvert dataSourceConfigConvert;

    /**
     * 查询业务数据源配置列表。
     *
     * @param query 查询条件
     * @return 分页数据源配置列表
     */
    @GetMapping("/list")
    public TableDataInfo list(SysDataSourceConfigDTO query) {
        startPage();
        SysDataSourceConfig config = dataSourceConfigConvert.toEntity(query);
        List<SysDataSourceConfig> list = dataSourceConfigService.selectDataSourceConfigList(config);
        return getDataTable(list, dataSourceConfigConvert.toVoList(list));
    }

    /**
     * 查询可选业务数据源配置。
     *
     * @return 可选数据源配置列表
     */
    @GetMapping("/optionselect")
    public AjaxResult optionselect() {
        return success(dataSourceConfigConvert.toVoList(dataSourceConfigService.selectOptionList()));
    }

    /**
     * 查询业务数据源配置详情。
     *
     * @param id 数据源配置标识
     * @return 数据源配置详情
     */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(dataSourceConfigConvert.toVo(dataSourceConfigService.selectDataSourceConfigById(id)));
    }

    /**
     * 强制实时测试业务数据源连接。
     *
     * @param id 数据源配置标识
     * @return 测试成功结果
     */
    @PostMapping("/{id}/test")
    public AjaxResult testConnection(@PathVariable Long id) {
        dataSourceConfigService.testConnection(id);
        return success("数据源连接测试成功");
    }

    /**
     * 新增业务数据源配置。
     *
     * @param dto 数据源配置
     * @return 操作结果
     */
    @Log(title = "数据源配置", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody SysDataSourceConfigDTO dto) {
        SysDataSourceConfig config = dataSourceConfigConvert.toEntity(dto);
        if (!dataSourceConfigService.checkDataSourceKeyUnique(config)) {
            return error("新增数据源失败，数据源键已存在");
        }
        config.setCreateBy(SecurityUtils.getUsername());
        return toAjax(dataSourceConfigService.insertDataSourceConfig(config));
    }

    /**
     * 修改业务数据源配置。
     *
     * @param dto 数据源配置
     * @return 操作结果
     */
    @Log(title = "数据源配置", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody SysDataSourceConfigDTO dto) {
        SysDataSourceConfig config = dataSourceConfigConvert.toEntity(dto);
        if (!dataSourceConfigService.checkDataSourceKeyUnique(config)) {
            return error("修改数据源失败，数据源键已存在");
        }
        config.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(dataSourceConfigService.updateDataSourceConfig(config));
    }

    /**
     * 删除业务数据源配置。
     *
     * @param ids 数据源配置标识数组
     * @return 操作结果
     */
    @Log(title = "数据源配置", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(dataSourceConfigService.deleteDataSourceConfigByIds(ids));
    }
}
