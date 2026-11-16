package com.hk.system.resource.controller;

import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.web.domain.LabelValue;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.auth.utils.SecurityUtils;
import com.hk.system.resource.convert.MenuConvert;
import com.hk.system.resource.domain.Menu;
import com.hk.system.resource.domain.dto.MenuCopyDTO;
import com.hk.system.resource.domain.dto.MenuDTO;
import com.hk.system.permission.domain.vo.SystemResourceTree;
import com.hk.system.resource.service.IMenuService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Objects;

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
    private MenuConvert menuConvert;

    /**
     * 获取指定系统下的菜单列表。
     *
     * @param query 菜单查询条件
     * @return 菜单列表
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody MenuDTO query) {
        startPage();
        List<Menu> menus = menuService.selectMenuList(query);
        return getDataTable(menus, menuConvert.toVoList(menus));
    }

    /**
     * 根据菜单编号获取详细信息
     */
    @GetMapping(value = "/getInfo/{menuId}")
    public AjaxResult<?> getInfo(@PathVariable Long menuId) {
        return success(menuConvert.toVo(menuService.selectMenuById(menuId)));
    }

    /**
     * 获取指定系统下的菜单下拉树列表。
     *
     * @param query 菜单查询条件
     * @return 菜单下拉树
     */
    @PostMapping("/treeselect")
    public AjaxResult<?> treeselect(@RequestBody MenuDTO query) {
        List<Menu> menus = menuService.selectMenuList(query);
        return success(menuService.buildMenuTreeSelect(menus));
    }

    /**
     * 获取菜单可绑定的页面资源树。
     *
     * @param menuId 菜单标识，新增菜单时可为空
     * @return 页面资源树及已关联节点
     */
    @GetMapping("/pageTree")
    public AjaxResult<?> pageTree(@RequestParam(required = false) Long menuId) {
        SystemResourceTree tree = menuService.selectMenuPageResourceTree(menuId);
        AjaxResult<?> ajax = AjaxResult.success();
        ajax.put("checkedKeys", tree.getCheckedKeys());
        ajax.put("menus", tree.getMenus());
        return ajax;
    }

    /**
     * 分页查询菜单下拉选项。
     *
     * @param query   菜单查询条件
     * @param pageNum 页码
     * @return 菜单下拉分页数据
     */
    @PostMapping("/options")
    public AjaxResult<?> options(@RequestBody MenuDTO query,
                                 @RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<Menu> list = menuService.selectMenuList(query);
        return success(getLabelValuePage(list, currentPage,
                item -> new LabelValue<>(item.getMenuName(), item.getId())));
    }

    /**
     * 加载对应角色菜单列表树
     */
    @GetMapping(value = "/roleMenuTreeselect/{roleId}")
    public AjaxResult<?> roleMenuTreeselect(@PathVariable Long roleId) {
        List<Menu> menus = menuService.selectMenuList(new MenuDTO());
        AjaxResult<?> ajax = AjaxResult.success();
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
    @PostMapping("/add")
    public AjaxResult<?> add(@Validated @RequestBody MenuDTO menu) {
        Menu entity = menuConvert.toEntity(menu);
        if (!menuService.checkMenuNameUnique(entity.getMenuName(), entity.getParentId())) {
            return error("新增菜单'" + menu.getMenuName() + "'失败，菜单名称已存在");
        } else if (UserConstants.YES_FRAME.equals(menu.getIsFrame()) && !StringUtils.ishttp(menu.getPath())) {
            return error("新增菜单'" + menu.getMenuName() + "'失败，地址必须以 http(s):// 开头");
        } else if (!menuService.checkRoutePathUnique(entity.getPath(), entity.getParentId())) {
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
    @PutMapping("/edit")
    public AjaxResult<?> edit(@Validated @RequestBody MenuDTO menu) {
        Menu entity = menuConvert.toEntity(menu);
        Menu original = entity.getId() == null ? null
                : menuService.getById(entity.getId());
        if (original == null) {
            return error("待修改的数据不存在");
        }
        if ((!Objects.equals(original.getMenuName(), entity.getMenuName()) || !Objects.equals(original.getParentId(), entity.getParentId()))
                && !menuService.checkMenuNameUnique(entity.getMenuName(), entity.getParentId())) {
            return error("修改菜单'" + menu.getMenuName() + "'失败，菜单名称已存在");
        } else if (UserConstants.YES_FRAME.equals(menu.getIsFrame()) && !StringUtils.ishttp(menu.getPath())) {
            return error("修改菜单'" + menu.getMenuName() + "'失败，地址必须以 http(s):// 开头");
        } else if (menu.getId().equals(menu.getParentId())) {
            return error("修改菜单'" + menu.getMenuName() + "'失败，上级菜单不能选择自己");
        } else if ((!Objects.equals(original.getPath(), entity.getPath())
                || !Objects.equals(original.getParentId(), entity.getParentId()))
                && !menuService.checkRoutePathUnique(entity.getPath(), entity.getParentId(),
                original.getPath(), original.getParentId())) {
            return error("修改菜单'" + menu.getMenuName() + "'失败，路由地址已存在");
        }
        return toAjax(menuService.updateMenu(menu, SecurityUtils.getUsername()));
    }

    /**
     * 将菜单子树关联到目标系统。
     *
     * @param menuId  来源菜单标识
     * @param request 复制请求信息
     * @return 复制结果
     */
    @Log(title = "菜单关联复制", businessType = BusinessType.INSERT)
    @PostMapping("/copy/{menuId}")
    public AjaxResult<?> copy(@PathVariable Long menuId, @Validated @RequestBody MenuCopyDTO request) {
        menuService.copyMenuRelations(menuId, request.getSourceSystemId(), request.getTargetSystemId());
        return success("菜单关联复制成功");
    }

    /**
     * 保存菜单排序
     */
    @Log(title = "保存菜单排序", businessType = BusinessType.UPDATE)
    @PutMapping("/updateSort")
    public AjaxResult<?> updateSort(@RequestBody Map<String, String> params) {
        String[] menuIds = params.get("menuIds").split(",");
        String[] orderNums = params.get("orderNums").split(",");
        menuService.updateMenuSort(menuIds, orderNums);
        return success();
    }

    /**
     * 删除菜单
     */
    @Log(title = "菜单管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/remove/{menuId}")
    public AjaxResult<?> remove(@PathVariable Long menuId) {
        if (menuService.hasChildByMenuId(menuId)) {
            return warn("存在子菜单，不允许删除");
        }
        return toAjax(menuService.deleteMenuById(menuId));
    }

    /**
     * 获取路由信息
     *
     * @param systemId 系统标识
     * @return 路由信息
     */
    @GetMapping("/getRouters")
    public AjaxResult<?> getRouters(@RequestParam Long systemId) {
        Long userId = SecurityUtils.getUserId();
        return success(menuService.buildMenus(menuService.selectRouteTreeByUserId(userId, systemId)));
    }
}
