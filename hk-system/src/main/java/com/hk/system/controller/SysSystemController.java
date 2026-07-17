package com.hk.system.controller;

import java.util.List;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.hk.common.core.utils.poi.ExcelUtil;
import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.annotation.RequiresPermissions;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.api.domain.SysSystem;
import com.hk.system.domain.SysMenu;
import com.hk.system.service.ISysMenuService;
import com.hk.system.service.ISysSystemService;

/**
 * 系统信息
 *
 * @author hk
 */
@RestController
@RequestMapping("/system")
public class SysSystemController extends BaseController {
    @Resource
    private ISysSystemService systemService;

    @Resource
    private ISysMenuService menuService;

    @RequiresPermissions("system:system:list")
    @GetMapping("/list")
    public TableDataInfo list(SysSystem system) {
        startPage();
        List<SysSystem> list = systemService.selectSystemList(system);
        return getDataTable(list);
    }

    @Log(title = "系统管理", businessType = BusinessType.EXPORT)
    @RequiresPermissions("system:system:export")
    @PostMapping("/export")
    public void export(HttpServletResponse response, SysSystem system) {
        List<SysSystem> list = systemService.selectSystemList(system);
        ExcelUtil<SysSystem> util = new ExcelUtil<SysSystem>(SysSystem.class);
        util.exportExcel(response, list, "系统数据");
    }

    @RequiresPermissions("system:system:query")
    @GetMapping("/{systemId}")
    public AjaxResult getInfo(@PathVariable Long systemId) {
        return success(systemService.selectSystemById(systemId));
    }

    @RequiresPermissions("system:system:add")
    @Log(title = "系统管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody SysSystem system) {
        if (!systemService.checkSystemNameUnique(system)) {
            return error("新增系统'" + system.getSystemName() + "'失败，系统名称已存在");
        } else if (!systemService.checkSystemCodeUnique(system)) {
            return error("新增系统'" + system.getSystemName() + "'失败，系统编码已存在");
        }
        system.setCreateBy(SecurityUtils.getUsername());
        return toAjax(systemService.insertSystem(system));
    }

    @RequiresPermissions("system:system:edit")
    @Log(title = "系统管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody SysSystem system) {
        if (!systemService.checkSystemNameUnique(system)) {
            return error("修改系统'" + system.getSystemName() + "'失败，系统名称已存在");
        } else if (!systemService.checkSystemCodeUnique(system)) {
            return error("修改系统'" + system.getSystemName() + "'失败，系统编码已存在");
        }
        system.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(systemService.updateSystem(system));
    }

    @RequiresPermissions("system:system:remove")
    @Log(title = "系统管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{systemIds}")
    public AjaxResult remove(@PathVariable Long[] systemIds) {
        return toAjax(systemService.deleteSystemByIds(systemIds));
    }

    @RequiresPermissions("system:system:query")
    @GetMapping("/optionselect")
    public AjaxResult optionselect() {
        return success(systemService.selectSystemAll());
    }

    @RequiresPermissions("system:system:query")
    @GetMapping("/menuList/{systemId}")
    public AjaxResult menuList(@PathVariable("systemId") Long systemId) {
        List<SysMenu> menus = menuService.selectMenuList(SecurityUtils.getUserId()).stream()
                .filter(menu -> !UserConstants.TYPE_BUTTON.equals(menu.getMenuType()))
                .toList();
        AjaxResult ajax = AjaxResult.success();
        ajax.put("checkedKeys", systemService.selectMenuListBySystemId(systemId));
        ajax.put("menus", menuService.buildMenuTreeSelect(menus));
        return ajax;
    }
}
