package com.hk.system.controller;

import com.hk.common.core.model.LabelValue;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.convert.DataSourceConfigConvert;
import com.hk.system.domain.DataSourceConfig;
import com.hk.system.domain.dto.DataSourceConfigDTO;
import com.hk.system.service.IDataSourceConfigService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

/**
 * 业务数据源配置接口。
 *
 * @author hk
 * @date 2026-08-13 12:00:00
 */
@RestController
@RequestMapping("/dataSourceConfig")
public class DataSourceConfigController extends BaseController {

    /**
     * 业务数据源配置服务。
     */
    @Resource
    private IDataSourceConfigService dataSourceConfigService;

    /**
     * 业务数据源配置模型转换器。
     */
    @Resource
    private DataSourceConfigConvert dataSourceConfigConvert;

    /**
     * 查询业务数据源配置列表。
     *
     * @param query 查询条件
     * @return 分页数据源配置列表
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody DataSourceConfigDTO query) {
        startPage();
        DataSourceConfig config = dataSourceConfigConvert.toEntity(query);
        List<DataSourceConfig> list = dataSourceConfigService.selectDataSourceConfigList(config);
        return getDataTable(list, dataSourceConfigConvert.toVoList(list));
    }

    /**
     * 查询可选业务数据源配置。
     *
     * @return 可选数据源配置列表
     */
    @GetMapping("/optionSelect")
    public AjaxResult<?> optionSelect() {
        return success(dataSourceConfigConvert.toVoList(dataSourceConfigService.selectOptionList()));
    }

    /**
     * 分页查询可供租户绑定的数据源下拉选项。
     *
     * @param pageNum 页码
     * @return 数据源下拉分页数据
     */
    @GetMapping("/options")
    public AjaxResult<?> options(@RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<DataSourceConfig> list = dataSourceConfigService.selectOptionList();
        return success(getLabelValuePage(list, currentPage,
                item -> new LabelValue<>(item.getDataSourceKey(), item.getDataSourceKey())));
    }

    /**
     * 查询业务数据源配置详情。
     *
     * @param id 数据源配置标识
     * @return 数据源配置详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<?> getInfo(@PathVariable Long id) {
        return success(dataSourceConfigConvert.toVo(dataSourceConfigService.selectDataSourceConfigById(id)));
    }

    /**
     * 强制实时测试业务数据源连接。
     *
     * @param id 数据源配置标识
     * @return 测试成功结果
     */
    @PostMapping("/testConnection/{id}")
    public AjaxResult<?> testConnection(@PathVariable Long id) {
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
    @PostMapping("/add")
    public AjaxResult<?> add(@Validated @RequestBody DataSourceConfigDTO dto) {
        DataSourceConfig config = dataSourceConfigConvert.toEntity(dto);
        if (!dataSourceConfigService.checkDataSourceKeyUnique(config.getDataSourceKey())) {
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
    @PutMapping("/edit")
    public AjaxResult<?> edit(@Validated @RequestBody DataSourceConfigDTO dto) {
        DataSourceConfig config = dataSourceConfigConvert.toEntity(dto);
        DataSourceConfig original = config.getId() == null ? null
                : dataSourceConfigService.getById(config.getId());
        if (original == null) {
            return error("待修改的数据不存在");
        }
        if (!Objects.equals(original.getDataSourceKey(), config.getDataSourceKey())
                && !dataSourceConfigService.checkDataSourceKeyUnique(config.getDataSourceKey())) {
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
    @DeleteMapping("/remove/{ids}")
    public AjaxResult<?> remove(@PathVariable Long[] ids) {
        return toAjax(dataSourceConfigService.deleteDataSourceConfigByIds(ids));
    }
}
