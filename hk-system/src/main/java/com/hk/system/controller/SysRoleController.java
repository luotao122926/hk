package com.hk.system.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.api.convert.SysRoleConvert;
import com.hk.system.api.convert.SysSystemConvert;
import com.hk.system.api.convert.SysUserConvert;
import com.hk.system.api.domain.SysDept;
import com.hk.system.api.domain.SysRole;
import com.hk.system.api.domain.SysSystem;
import com.hk.system.api.domain.SysUser;
import com.hk.system.api.domain.dto.SysRoleDTO;
import com.hk.system.api.domain.dto.SysUserDTO;
import com.hk.system.api.domain.vo.SysUserVO;
import com.hk.system.domain.SysUserRole;
import com.hk.system.domain.dto.SysUserRoleDTO;
import com.hk.system.convert.SysUserRoleConvert;
import com.hk.system.domain.vo.SysRoleResourceTree;
import com.hk.system.service.ISysDeptService;
import com.hk.system.service.ISysRoleService;
import com.hk.system.service.ISysSystemService;
import com.hk.system.service.ISysUserService;
import com.hk.system.service.ISysTenantService;
import com.hk.system.service.excel.SysRoleExcelService;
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
public class SysRoleController extends BaseController {

    @Resource
    private ISysRoleService roleService;
    @Resource
    private SysRoleExcelService excelService;

    @Resource
    private SysRoleConvert roleConvert;

    @Resource
    private SysUserConvert userConvert;

    @Resource
    private SysSystemConvert systemConvert;

    @Resource
    private SysUserRoleConvert userRoleConvert;

    @Resource
    private ISysUserService userService;

    @Resource
    private ISysDeptService deptService;

    @Resource
    private ISysSystemService systemService;

    /**
     * 租户管理服务。
     */
    @Resource
    private ISysTenantService tenantService;

    @GetMapping("/list")
    public TableDataInfo list(SysRoleDTO query) {
        SysRole role = roleConvert.toEntity(query);
        startPage();
        List<SysRole> list = roleService.selectRoleList(role);
        return getDataTable(list, roleConvert.toVoList(list));
    }

    @Log(title = "角色管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, SysRoleDTO query) {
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
        SysRoleResourceTree tree = roleService.selectRoleResourceTree(roleId);
        AjaxResult ajax = AjaxResult.success();
        ajax.put("resources", tree.getResources());
        ajax.put("checkedKeys", tree.getCheckedKeys());
        return ajax;
    }

    @Log(title = "角色管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody SysRoleDTO role) {
        SysRole entity = roleConvert.toEntity(role);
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
    public AjaxResult edit(@Validated @RequestBody SysRoleDTO role) {
        SysRole entity = roleConvert.toEntity(role);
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
    public AjaxResult dataScope(@RequestBody SysRoleDTO role) {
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
    public AjaxResult tenantScope(@RequestBody SysRoleDTO role) {
        roleService.checkRoleAllowed(roleConvert.toEntity(role));
        roleService.checkRoleDataScope(role.getRoleId());
        return toAjax(roleService.authTenantScope(role));
    }

    @Log(title = "角色管理", businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus")
    public AjaxResult changeStatus(@RequestBody SysRoleDTO request) {
        SysRole role = roleConvert.toEntity(request);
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

    @GetMapping("/authUser/allocatedList")
    public TableDataInfo allocatedList(SysUserDTO user) {
        startPage();
        List<SysUser> list = userService.selectAllocatedList(userConvert.toEntity(user), user.getRoleId());
        List<SysUserVO> views = userConvert.toVoList(list);
        views.forEach(view -> view.setPassword(null));
        return getDataTable(list, views);
    }

    @GetMapping("/authUser/unallocatedList")
    public TableDataInfo unallocatedList(SysUserDTO user) {
        startPage();
        List<SysUser> list = userService.selectUnallocatedList(userConvert.toEntity(user), user.getRoleId());
        List<SysUserVO> views = userConvert.toVoList(list);
        views.forEach(view -> view.setPassword(null));
        return getDataTable(list, views);
    }

    @Log(title = "角色管理", businessType = BusinessType.GRANT)
    @PutMapping("/authUser/cancel")
    public AjaxResult cancelAuthUser(@RequestBody SysUserRoleDTO request) {
        SysUserRole userRole = userRoleConvert.toEntity(request);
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
        ajax.put("depts", deptService.selectDeptTreeList(new SysDept()));
        return ajax;
    }

    @GetMapping(value = "/systemList/{roleId}")
    public AjaxResult systemList(@PathVariable Long roleId) {
        AjaxResult ajax = AjaxResult.success();
        List<SysSystem> systems = systemService.selectSystemAll();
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
        SysRoleDTO role = roleService.selectRoleDetailById(roleId);
        AjaxResult ajax = AjaxResult.success();
        ajax.put("checkedKeys", role == null ? new Long[0] : role.getTenantIds());
        ajax.put("tenants", tenantService.selectTenantList(new com.hk.system.domain.SysTenant()));
        return ajax;
    }
}
