package com.hk.system.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.model.LabelValue;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.api.convert.RoleConvert;
import com.hk.system.api.convert.SystemConvert;
import com.hk.system.api.convert.UserConvert;
import com.hk.system.api.domain.Dept;
import com.hk.system.api.domain.Role;
import com.hk.system.api.domain.System;
import com.hk.system.api.domain.User;
import com.hk.system.api.domain.dto.RoleDTO;
import com.hk.system.api.domain.dto.UserDTO;
import com.hk.system.api.domain.vo.UserVO;
import com.hk.system.domain.UserRole;
import com.hk.system.domain.dto.UserRoleDTO;
import com.hk.system.convert.UserRoleConvert;
import com.hk.system.domain.vo.RoleResourceTree;
import com.hk.system.service.IDeptService;
import com.hk.system.service.IRoleService;
import com.hk.system.service.ISystemService;
import com.hk.system.service.IUserService;
import com.hk.system.service.ITenantService;
import com.hk.system.service.excel.RoleExcelService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色信息
 *
 * @author hk
 */
@RestController
@RequestMapping("/role")
public class RoleController extends BaseController {

    @Resource
    private IRoleService roleService;
    @Resource
    private RoleExcelService excelService;

    @Resource
    private RoleConvert roleConvert;

    @Resource
    private UserConvert userConvert;

    @Resource
    private SystemConvert systemConvert;

    @Resource
    private UserRoleConvert userRoleConvert;

    @Resource
    private IUserService userService;

    @Resource
    private IDeptService deptService;

    @Resource
    private ISystemService systemService;

    /**
     * 租户管理服务。
     */
    @Resource
    private ITenantService tenantService;

    @GetMapping("/list")
    public TableDataInfo list(RoleDTO query) {
        Role role = roleConvert.toEntity(query);
        startPage();
        List<Role> list = roleService.selectRoleList(role);
        return getDataTable(list, roleConvert.toVoList(list));
    }

    @Log(title = "角色管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, RoleDTO query) {
        excelService.export(response, excelService.selectExportData(roleConvert.toEntity(query)));
    }

    @GetMapping(value = "/{roleId}")
    public AjaxResult getInfo(@PathVariable Long roleId) {
        roleService.checkRoleDataScope(roleId);
        return success(roleConvert.toVoFromDto(roleService.selectRoleDetailById(roleId)));
    }

    @GetMapping(value = {"/resourceTree", "/resourceTree/{roleId}"})
    public AjaxResult resourceTree(@PathVariable(required = false) Long roleId) {
        if (roleId != null) {
            roleService.checkRoleDataScope(roleId);
        }
        RoleResourceTree tree = roleService.selectRoleResourceTree(roleId);
        AjaxResult ajax = AjaxResult.success();
        ajax.put("resources", tree.getResources());
        ajax.put("checkedKeys", tree.getCheckedKeys());
        return ajax;
    }

    @Log(title = "角色管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody RoleDTO role) {
        Role entity = roleConvert.toEntity(role);
        if (!roleService.checkRoleNameUnique(entity)) {
            return error("新增角色'" + role.getRoleName() + "'失败，角色名称已存在");
        } else if (!roleService.checkRoleKeyUnique(entity)) {
            return error("新增角色'" + role.getRoleName() + "'失败，角色权限已存在");
        }
        role.setCreateBy(SecurityUtils.getUsername());
        return toAjax(roleService.insertRole(role));
    }

    @Log(title = "角色管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody RoleDTO role) {
        Role entity = roleConvert.toEntity(role);
        roleService.checkRoleAllowed(entity);
        roleService.checkRoleDataScope(role.getRoleId());
        if (!roleService.checkRoleNameUnique(entity)) {
            return error("修改角色'" + role.getRoleName() + "'失败，角色名称已存在");
        } else if (!roleService.checkRoleKeyUnique(entity)) {
            return error("修改角色'" + role.getRoleName() + "'失败，角色权限已存在");
        }
        role.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(roleService.updateRole(role));
    }

    @Log(title = "角色管理", businessType = BusinessType.UPDATE)
    @PutMapping("/dataScope")
    public AjaxResult dataScope(@RequestBody RoleDTO role) {
        roleService.checkRoleAllowed(roleConvert.toEntity(role));
        roleService.checkRoleDataScope(role.getRoleId());
        return toAjax(roleService.authDataScope(role));
    }

    /**
     * 修改角色可访问的租户范围。
     *
     * @param role 角色及租户授权信息
     * @return 操作结果
     */
    @Log(title = "角色租户权限", businessType = BusinessType.GRANT)
    @PutMapping("/tenantScope")
    public AjaxResult tenantScope(@RequestBody RoleDTO role) {
        roleService.checkRoleAllowed(roleConvert.toEntity(role));
        roleService.checkRoleDataScope(role.getRoleId());
        return toAjax(roleService.authTenantScope(role));
    }

    @Log(title = "角色管理", businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus")
    public AjaxResult changeStatus(@RequestBody RoleDTO request) {
        Role role = roleConvert.toEntity(request);
        roleService.checkRoleAllowed(role);
        roleService.checkRoleDataScope(role.getRoleId());
        role.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(roleService.updateRoleStatus(role));
    }

    @Log(title = "角色管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{roleIds}")
    public AjaxResult remove(@PathVariable Long[] roleIds) {
        return toAjax(roleService.deleteRoleByIds(roleIds));
    }

    @GetMapping("/optionselect")
    public AjaxResult optionselect() {
        return success(roleConvert.toVoList(roleService.selectRoleAll()));
    }

    /**
     * 分页查询角色下拉选项。
     *
     * @param query 角色查询条件
     * @param pageNum 页码
     * @return 角色下拉分页数据
     */
    @GetMapping("/options")
    public AjaxResult options(RoleDTO query, @RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<Role> list = roleService.selectRoleList(roleConvert.toEntity(query));
        return success(getLabelValuePage(list, currentPage, item ->
                new LabelValue<>(item.getRoleName() + "（" + item.getRoleKey() + "）", item.getRoleId())));
    }

    @GetMapping("/authUser/allocatedList")
    public TableDataInfo allocatedList(UserDTO user) {
        startPage();
        List<User> list = userService.selectAllocatedList(userConvert.toEntity(user), user.getRoleId());
        List<UserVO> views = userConvert.toVoList(list);
        views.forEach(view -> view.setPassword(null));
        return getDataTable(list, views);
    }

    @GetMapping("/authUser/unallocatedList")
    public TableDataInfo unallocatedList(UserDTO user) {
        startPage();
        List<User> list = userService.selectUnallocatedList(userConvert.toEntity(user), user.getRoleId());
        List<UserVO> views = userConvert.toVoList(list);
        views.forEach(view -> view.setPassword(null));
        return getDataTable(list, views);
    }

    @Log(title = "角色管理", businessType = BusinessType.GRANT)
    @PutMapping("/authUser/cancel")
    public AjaxResult cancelAuthUser(@RequestBody UserRoleDTO request) {
        UserRole userRole = userRoleConvert.toEntity(request);
        return toAjax(roleService.deleteAuthUser(userRole));
    }

    @Log(title = "角色管理", businessType = BusinessType.GRANT)
    @PutMapping("/authUser/cancelAll")
    public AjaxResult cancelAuthUserAll(Long roleId, Long[] userIds) {
        return toAjax(roleService.deleteAuthUsers(roleId, userIds));
    }

    @Log(title = "角色管理", businessType = BusinessType.GRANT)
    @PutMapping("/authUser/selectAll")
    public AjaxResult selectAuthUserAll(Long roleId, Long[] userIds) {
        roleService.checkRoleDataScope(roleId);
        return toAjax(roleService.insertAuthUsers(roleId, userIds));
    }

    @GetMapping(value = "/deptTree/{roleId}")
    public AjaxResult deptTree(@PathVariable Long roleId) {
        AjaxResult ajax = AjaxResult.success();
        ajax.put("checkedKeys", deptService.selectDeptListByRoleId(roleId));
        ajax.put("depts", deptService.selectDeptTreeList(new Dept()));
        return ajax;
    }

    @GetMapping(value = "/systemList/{roleId}")
    public AjaxResult systemList(@PathVariable Long roleId) {
        AjaxResult ajax = AjaxResult.success();
        List<System> systems = systemService.selectSystemAll();
        ajax.put("checkedKeys", systemService.selectSystemListByRoleId(roleId));
        ajax.put("systems", systemConvert.toVoList(systems));
        return ajax;
    }

    /**
     * 查询角色租户授权选项。
     *
     * @param roleId 角色标识
     * @return 全部租户及已授权租户标识
     */
    @GetMapping(value = "/tenantList/{roleId}")
    public AjaxResult tenantList(@PathVariable Long roleId) {
        roleService.checkRoleDataScope(roleId);
        RoleDTO role = roleService.selectRoleDetailById(roleId);
        AjaxResult ajax = AjaxResult.success();
        ajax.put("checkedKeys", role == null ? new Long[0] : role.getTenantIds());
        ajax.put("tenants", tenantService.selectTenantList(new com.hk.system.domain.Tenant()));
        return ajax;
    }
}
