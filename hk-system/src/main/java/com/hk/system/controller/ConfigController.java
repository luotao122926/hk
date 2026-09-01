package com.hk.system.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.convert.ConfigConvert;
import com.hk.system.domain.Config;
import com.hk.system.domain.dto.ConfigDTO;
import com.hk.system.service.IConfigService;
import com.hk.system.service.excel.ConfigExcelService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 参数配置 信息操作处理
 *
 * @author hk
 */
@RestController
@RequestMapping("/config")
public class ConfigController extends BaseController {

    @Resource
    private IConfigService configService;
    @Resource
    private ConfigExcelService excelService;

    @Resource
    private ConfigConvert configConvert;

    /**
     * 获取参数配置列表
     */
    @GetMapping("/list")
    public TableDataInfo list(ConfigDTO query) {
        Config config = configConvert.toEntity(query);
        startPage();
        List<Config> list = configService.selectConfigList(config);
        return getDataTable(list, configConvert.toVoList(list));
    }

    @Log(title = "参数管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ConfigDTO query) {
        excelService.export(response, excelService.selectExportData(configConvert.toEntity(query)));
    }

    /**
     * 根据参数编号获取详细信息
     */
    @GetMapping(value = "/getInfo/{configId}")
    public AjaxResult getInfo(@PathVariable Long configId) {
        return success(configConvert.toVo(configService.getById(configId)));
    }

    /**
     * 根据参数键名查询参数值
     */
    @GetMapping(value = "/getConfigKey/{configKey}")
    public AjaxResult getConfigKey(@PathVariable String configKey) {
        return success(configService.selectConfigByKey(configKey));
    }

    /**
     * 新增参数配置
     */
    @Log(title = "参数管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult add(@Validated @RequestBody ConfigDTO request) {
        Config config = configConvert.toEntity(request);
        if (!configService.checkConfigKeyUnique(config)) {
            return error("新增参数'" + config.getConfigName() + "'失败，参数键名已存在");
        }
        config.setCreateBy(SecurityUtils.getUsername());
        return toAjax(configService.save(config));
    }

    /**
     * 修改参数配置
     */
    @Log(title = "参数管理", businessType = BusinessType.UPDATE)
    @PutMapping("/edit")
    public AjaxResult edit(@Validated @RequestBody ConfigDTO request) {
        Config config = configConvert.toEntity(request);
        if (!configService.checkConfigKeyUnique(config)) {
            return error("修改参数'" + config.getConfigName() + "'失败，参数键名已存在");
        }
        config.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(configService.updateById(config));
    }

    /**
     * 删除参数配置
     */
    @Log(title = "参数管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/remove/{configIds}")
    public AjaxResult remove(@PathVariable Long[] configIds) {
        configService.deleteConfigByIds(configIds);
        return success();
    }

    /**
     * 刷新参数缓存
     */
    @Log(title = "参数管理", businessType = BusinessType.CLEAN)
    @DeleteMapping("/refreshCache")
    public AjaxResult refreshCache() {
        configService.resetConfigCache();
        return success();
    }
}
