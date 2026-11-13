package com.hk.system.resource.controller;

import com.hk.common.core.web.domain.LabelValue;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.auth.utils.SecurityUtils;
import com.hk.system.api.resource.domain.dto.SystemDTO;
import com.hk.system.resource.convert.SystemConvert;
import com.hk.system.resource.domain.System;
import com.hk.system.permission.domain.vo.SystemResourceTree;
import com.hk.system.resource.service.ISystemService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

/**
 * 系统信息
 *
 * @author hk
 */
@RestController
@RequestMapping("/system")
public class SystemController extends BaseController {

    @Resource
    private ISystemService systemService;

    @Resource
    private SystemConvert systemConvert;

    @PostMapping("/list")
    public TableDataInfo list(@RequestBody SystemDTO query) {
        startPage();
        List<System> list = systemService.selectSystemList(query);
        return getDataTable(list, systemConvert.toVoList(list));
    }

    @GetMapping("/getInfo/{systemId}")
    public AjaxResult<?> getInfo(@PathVariable Long systemId) {
        return success(systemConvert.toVoFromDto(systemService.selectSystemDetailById(systemId)));
    }

    @Log(title = "系统管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult<?> add(@Validated @RequestBody SystemDTO system) {
        System entity = systemConvert.toEntity(system);
        if (!systemService.checkSystemNameUnique(entity.getSystemName())) {
            return error("新增系统'" + system.getSystemName() + "'失败，系统名称已存在");
        } else if (!systemService.checkSystemCodeUnique(entity.getSystemCode())) {
            return error("新增系统'" + system.getSystemName() + "'失败，系统编码已存在");
        }
        system.setCreateBy(SecurityUtils.getUsername());
        return toAjax(systemService.insertSystem(system));
    }

    @Log(title = "系统管理", businessType = BusinessType.UPDATE)
    @PutMapping("/edit")
    public AjaxResult<?> edit(@Validated @RequestBody SystemDTO system) {
        System entity = systemConvert.toEntity(system);
        System original = entity.getId() == null ? null
                : systemService.getById(entity.getId());
        if (original == null) {
            return error("待修改的数据不存在");
        }
        if (!Objects.equals(original.getSystemName(), entity.getSystemName())
                && !systemService.checkSystemNameUnique(entity.getSystemName())) {
            return error("修改系统'" + system.getSystemName() + "'失败，系统名称已存在");
        } else if (!Objects.equals(original.getSystemCode(), entity.getSystemCode())
                && !systemService.checkSystemCodeUnique(entity.getSystemCode())) {
            return error("修改系统'" + system.getSystemName() + "'失败，系统编码已存在");
        }
        system.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(systemService.updateSystem(system));
    }

    @Log(title = "系统管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/remove/{systemIds}")
    public AjaxResult<?> remove(@PathVariable Long[] systemIds) {
        return toAjax(systemService.deleteSystemByIds(systemIds));
    }

    @GetMapping("/optionSelect")
    public AjaxResult<?> optionSelect() {
        return success(systemConvert.toVoList(systemService.selectSystemAll()));
    }

    /**
     * 分页查询系统下拉选项。
     *
     * @param pageNum 页码
     * @return 系统下拉分页数据
     */
    @GetMapping("/options")
    public AjaxResult<?> options(@RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<System> list = systemService.selectSystemList(new SystemDTO());
        return success(getLabelValuePage(list, currentPage, item ->
                new LabelValue<>(item.getSystemName() + "（" + item.getSystemCode() + "）", item.getId())));
    }

    @GetMapping("/menuList/{systemId}")
    public AjaxResult<?> menuList(@PathVariable Long systemId) {
        SystemResourceTree tree = systemService.selectSystemResourceTree(systemId);
        AjaxResult<?> ajax = AjaxResult.success();
        ajax.put("checkedKeys", tree.getCheckedKeys());
        ajax.put("menus", tree.getMenus());
        return ajax;
    }
}
