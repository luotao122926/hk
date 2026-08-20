package com.hk.system.controller;

import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.model.LabelValue;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.domain.Menu;
import com.hk.system.domain.dto.MenuCopyDTO;
import com.hk.system.domain.dto.MenuDTO;
import com.hk.system.service.IMenuService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 菜单信息
 *
 * @author hk
 * @date 2026-08-18 14:57:19
 */
@RestController
@RequestMapping("/menu")
public class MenuController extends BaseController {
    @Resource
    private IMenuService menuService;

    @Resource
    private com.hk.system.convert.MenuConvert menuConvert;

    /**
     * 获取指定系统下的菜单列表。
     *
     * @param query 菜单查询条件
     * @param systemId 系统标识
     * @return 菜单列表
     */
    @GetMapping("/list")
    public AjaxResult list(MenuDTO query,
                           @RequestParam(value = "systemId", required = false) Long systemId) {
        Menu menu = menuConvert.toEntity(query);
        menu.getParams().put("systemId", systemId);
        Long userId = SecurityUtils.getUserId();
        List<Menu> menus = menuService.selectMenuList(menu, userId);
        return success(menuConvert.toVoList(menus));
    }

    /**
     * 根据菜单编号获取详细信息
     */
    @GetMapping(value = "/{menuId}")
    public AjaxResult getInfo(@PathVariable Long menuId) {
        return success(menuConvert.toVo(menuService.selectMenuById(menuId)));
    }

    /**
     * 获取指定系统下的菜单下拉树列表。
     *
     * @param query 菜单查询条件
     * @param systemId 系统标识
     * @return 菜单下拉树
     */
    @GetMapping("/treeselect")
    public AjaxResult treeselect(MenuDTO query,
                                 @RequestParam(value = "systemId", required = false) Long systemId) {
        Menu menu = menuConvert.toEntity(query);
        menu.getParams().put("systemId", systemId);
        Long userId = SecurityUtils.getUserId();
        List<Menu> menus = menuService.selectMenuList(menu, userId);
        return success(menuService.buildMenuTreeSelect(menus));
    }

    /**
     * 分页查询菜单下拉选项。
     *
     * @param query 菜单查询条件
     * @param systemId 系统标识
     * @param pageNum 页码
     * @return 菜单下拉分页数据
     */
    @GetMapping("/options")
    public AjaxResult options(MenuDTO query,
                          @RequestParam(value = "systemId", required = false) Long systemId,
                          @RequestParam(defaultValue = "1") Integer pageNum) {
        Menu menu = menuConvert.toEntity(query);
        menu.getParams().put("systemId", systemId);
        int currentPage = startOptionPage(pageNum);
        List<Menu> list = menuService.selectMenuList(menu, SecurityUtils.getUserId());
        return success(getLabelValuePage(list, currentPage,
                item -> new LabelValue<>(item.getMenuName(), item.getMenuId())));
    }

    /**
     * 加载对应角色菜单列表树
     */
    @GetMapping(value = "/roleMenuTreeselect/{roleId}")
    public AjaxResult roleMenuTreeselect(@PathVariable Long roleId) {
        Long userId = SecurityUtils.getUserId();
        List<Menu> menus = menuService.selectMenuList(userId);
        AjaxResult ajax = AjaxResult.success();
        ajax.put("checkedKeys", menuService.selectMenuListByRoleId(roleId));
        ajax.put("menus", menuService.buildMenuTreeSelect(menus));
        return ajax;
    }

    /**
     * 新增菜单。
     *
     * @param menu 菜单请求信息
     * @return 新增结果
     */
    @Log(title = "菜单管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody MenuDTO menu) {
        Menu entity = menuConvert.toEntity(menu);
        if (!menuService.checkMenuNameUnique(entity)) {
            return error("新增菜单'" + menu.getMenuName() + "'失败，菜单名称已存在");
        } else if (UserConstants.YES_FRAME.equals(menu.getIsFrame()) && !StringUtils.ishttp(menu.getPath())) {
            return error("新增菜单'" + menu.getMenuName() + "'失败，地址必须以 http(s):// 开头");
        } else if (!menuService.checkRoutePathUnique(entity)) {
            return error("新增菜单'" + menu.getMenuName() + "'失败，路由地址已存在");
        }
        return toAjax(menuService.insertMenu(menu, SecurityUtils.getUsername()));
    }

    /**
     * 修改菜单。
     *
     * @param menu 菜单请求信息
     * @return 修改结果
     */
    @Log(title = "菜单管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody MenuDTO menu) {
        Menu entity = menuConvert.toEntity(menu);
        if (!menuService.checkMenuNameUnique(entity)) {
            return error("修改菜单'" + menu.getMenuName() + "'失败，菜单名称已存在");
        } else if (UserConstants.YES_FRAME.equals(menu.getIsFrame()) && !StringUtils.ishttp(menu.getPath())) {
            return error("修改菜单'" + menu.getMenuName() + "'失败，地址必须以 http(s):// 开头");
        } else if (menu.getMenuId().equals(menu.getParentId())) {
            return error("修改菜单'" + menu.getMenuName() + "'失败，上级菜单不能选择自己");
        } else if (!menuService.checkRoutePathUnique(entity)) {
            return error("修改菜单'" + menu.getMenuName() + "'失败，路由地址已存在");
        }
        return toAjax(menuService.updateMenu(menu, SecurityUtils.getUsername()));
    }

    /**
     * 将菜单子树关联到目标系统。
     *
     * @param menuId 来源菜单标识
     * @param request 复制请求信息
     * @return 复制结果
     */
    @Log(title = "菜单关联复制", businessType = BusinessType.INSERT)
    @PostMapping("/{menuId}/copy")
    public AjaxResult copy(@PathVariable Long menuId, @Validated @RequestBody MenuCopyDTO request) {
        menuService.copyMenuRelations(menuId, request.getSourceSystemId(), request.getTargetSystemId());
        return success("菜单关联复制成功");
    }

    /**
     * 保存菜单排序
     */
    @Log(title = "保存菜单排序", businessType = BusinessType.UPDATE)
    @PutMapping("/updateSort")
    public AjaxResult updateSort(@RequestBody Map<String, String> params) {
        String[] menuIds = params.get("menuIds").split(",");
        String[] orderNums = params.get("orderNums").split(",");
        menuService.updateMenuSort(menuIds, orderNums);
        return success();
    }

    /**
     * 删除菜单
     */
    @Log(title = "菜单管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{menuId}")
    public AjaxResult remove(@PathVariable Long menuId) {
        if (menuService.hasChildByMenuId(menuId)) {
            return warn("存在子菜单，不允许删除");
        }
        if (menuService.checkMenuExistRole(menuId)) {
            return warn("菜单已分配，不允许删除");
        }
        if (menuService.checkMenuExistSystem(menuId)) {
            return warn("菜单已分配系统，不允许删除");
        }
        return toAjax(menuService.deleteMenuById(menuId));
    }

    /**
     * 获取路由信息
     *
     * @param systemId 系统标识
     * @return 路由信息
     */
    @GetMapping("getRouters")
    public AjaxResult getRouters(@RequestParam Long systemId) {
        Long userId = SecurityUtils.getUserId();
        return success(menuService.buildMenus(menuService.selectRouteTreeByUserId(userId, systemId)));
    }
}
