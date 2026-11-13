package com.hk.system.configuration.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.auth.utils.SecurityUtils;
import com.hk.system.configuration.convert.ConfigConvert;
import com.hk.system.configuration.domain.Config;
import com.hk.system.configuration.domain.dto.ConfigDTO;
import com.hk.system.configuration.service.IConfigService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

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
    private ConfigConvert configConvert;

    /**
     * 获取参数配置列表
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody ConfigDTO query) {
        startPage();
        List<Config> list = configService.selectConfigList(query);
        return getDataTable(list, configConvert.toVoList(list));
    }

    /**
     * 根据参数编号获取详细信息
     */
    @GetMapping(value = "/getInfo/{configId}")
    public AjaxResult<?> getInfo(@PathVariable Long configId) {
        return success(configConvert.toVo(configService.getById(configId)));
    }

    /**
     * 根据参数键名查询参数值
     */
    @GetMapping(value = "/getConfigKey/{configKey}")
    public AjaxResult<?> getConfigKey(@PathVariable String configKey) {
        return success(configService.selectConfigByKey(configKey));
    }

    /**
     * 新增参数配置
     */
    @Log(title = "参数管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult<?> add(@Validated @RequestBody ConfigDTO request) {
        Config config = configConvert.toEntity(request);
        if (!configService.checkConfigKeyUnique(config.getConfigKey())) {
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
    public AjaxResult<?> edit(@Validated @RequestBody ConfigDTO request) {
        Config config = configConvert.toEntity(request);
        Config original = config.getId() == null ? null
                : configService.getById(config.getId());
        if (original == null) {
            return error("待修改的数据不存在");
        }
        if (!Objects.equals(original.getConfigKey(), config.getConfigKey())
                && !configService.checkConfigKeyUnique(config.getConfigKey())) {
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
    public AjaxResult<?> remove(@PathVariable Long[] configIds) {
        configService.deleteConfigByIds(configIds);
        return success();
    }

    /**
     * 刷新参数缓存
     */
    @Log(title = "参数管理", businessType = BusinessType.CLEAN)
    @DeleteMapping("/refreshCache")
    public AjaxResult<?> refreshCache() {
        configService.resetConfigCache();
        return success();
    }
}
