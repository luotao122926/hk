package com.hk.system.permission.controller;

import com.hk.system.api.organization.domain.dto.DeptDTO;
import com.hk.system.tenant.domain.dto.TenantDTO;
import com.hk.common.core.web.domain.LabelValue;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.auth.utils.SecurityUtils;
import com.hk.system.api.permission.domain.dto.RoleDTO;
import com.hk.system.api.user.domain.dto.UserDTO;
import com.hk.system.api.user.domain.vo.UserVO;
import com.hk.system.permission.convert.RoleConvert;
import com.hk.system.resource.convert.SystemConvert;
import com.hk.system.user.convert.UserConvert;
import com.hk.system.user.convert.UserRoleConvert;
import com.hk.system.permission.domain.Role;
import com.hk.system.user.domain.User;
import com.hk.system.user.domain.UserRole;
import com.hk.system.resource.domain.System;
import com.hk.system.permission.domain.dto.DataScopeDTO;
import com.hk.system.user.domain.dto.UserRoleDTO;
import com.hk.system.permission.domain.vo.DataScopeVO;
import com.hk.system.permission.domain.vo.RoleResourceTree;
import com.hk.system.permission.service.IDataScopeService;
import com.hk.system.organization.service.IDeptService;
import com.hk.system.permission.service.IRoleService;
import com.hk.system.resource.service.ISystemService;
import com.hk.system.tenant.service.ITenantService;
import com.hk.system.user.service.IUserService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Objects;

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

    @Resource
    private ITenantService tenantService;

    @Resource
    private IDataScopeService dataScopeService;

    @PostMapping("/list")
    public TableDataInfo list(@RequestBody RoleDTO query) {
        startPage();
        List<Role> list = roleService.selectRoleList(query);
        return getDataTable(list, roleConvert.toVoList(list));
    }

    @GetMapping(value = "/getInfo/{roleId}")
    public AjaxResult<?> getInfo(@PathVariable Long roleId) {
        roleService.checkRoleDataScope(roleId);
        return success(roleConvert.toVoFromDto(roleService.selectRoleDetailById(roleId)));
    }

    @GetMapping(value = {"/resourceTree", "/resourceTree/{roleId}"})
    public AjaxResult<?> resourceTree(@PathVariable(required = false) Long roleId) {
        if (roleId != null) {
            roleService.checkRoleDataScope(roleId);
        }
        RoleResourceTree tree = roleService.selectRoleResourceTree(roleId);
        AjaxResult<?> ajax = AjaxResult.success();
        ajax.put("resources", tree.getResources());
        ajax.put("checkedKeys", tree.getCheckedKeys());
        return ajax;
    }

    @Log(title = "角色管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult<?> add(@Validated @RequestBody RoleDTO role) {
        Role entity = roleConvert.toEntity(role);
        if (!roleService.checkRoleNameUnique(entity.getRoleName())) {
            return error("新增角色'" + role.getRoleName() + "'失败，角色名称已存在");
        } else if (!roleService.checkRoleKeyUnique(entity.getRoleKey())) {
            return error("新增角色'" + role.getRoleName() + "'失败，角色权限已存在");
        }
        role.setCreateBy(SecurityUtils.getUsername());
        return toAjax(roleService.insertRole(role));
    }

    @Log(title = "角色管理", businessType = BusinessType.UPDATE)
    @PutMapping("/edit")
    public AjaxResult<?> edit(@Validated @RequestBody RoleDTO role) {
        Role entity = roleConvert.toEntity(role);
        roleService.checkRoleAllowed(entity);
        roleService.checkRoleDataScope(role.getId());
        Role original = entity.getId() == null ? null
                : roleService.getById(entity.getId());
        if (original == null) {
            return error("待修改的数据不存在");
        }
        if (!Objects.equals(original.getRoleName(), entity.getRoleName())
                && !roleService.checkRoleNameUnique(entity.getRoleName())) {
            return error("修改角色'" + role.getRoleName() + "'失败，角色名称已存在");
        } else if (!Objects.equals(original.getRoleKey(), entity.getRoleKey())
                && !roleService.checkRoleKeyUnique(entity.getRoleKey())) {
            return error("修改角色'" + role.getRoleName() + "'失败，角色权限已存在");
        }
        role.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(roleService.updateRole(role));
    }

    /**
     * 整体保存角色的所有数据权限分支。
     *
     * @param roleId   角色标识
     * @param requests 完整规则集合
     * @return 保存结果
     */
    @Log(title = "角色数据权限", businessType = BusinessType.GRANT)
    @PutMapping("/dataScope/{roleId}")
    public AjaxResult<?> dataScope(@PathVariable Long roleId, @RequestBody List<DataScopeDTO> requests) {
        roleService.checkRoleAllowed(new Role(roleId));
        roleService.checkRoleDataScope(roleId);
        return toAjax(dataScopeService.replaceRoleDataScope(roleId, requests));
    }

    /**
     * 查询角色的数据权限配置。
     *
     * @param roleId 角色标识
     * @return 数据权限配置
     */
    @GetMapping("/dataScope/{roleId}")
    public AjaxResult<List<DataScopeVO>> dataScope(@PathVariable Long roleId) {
        roleService.checkRoleDataScope(roleId);
        return AjaxResult.ok(dataScopeService.selectByRoleId(roleId));
    }

    /**
     * 查询指定角色已授权的数据权限页面和列元数据。
     *
     * @param roleId 被配置角色标识
     * @return 页面和列元数据
     */
    @GetMapping("/dataScope/metadata")
    public AjaxResult<Map<String, Object>> dataScopeMetadata(@RequestParam Long roleId) {
        roleService.checkRoleDataScope(roleId);
        return AjaxResult.ok(dataScopeService.selectMetadataByRoleId(roleId));
    }

    /**
     * 修改角色可访问的租户范围。
     *
     * @param role 角色及租户授权信息
     * @return 操作结果
     */
    @Log(title = "角色租户权限", businessType = BusinessType.GRANT)
    @PutMapping("/tenantScope")
    public AjaxResult<?> tenantScope(@RequestBody RoleDTO role) {
        roleService.checkRoleAllowed(roleConvert.toEntity(role));
        roleService.checkRoleDataScope(role.getId());
        return toAjax(roleService.authTenantScope(role));
    }

    @Log(title = "角色管理", businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus")
    public AjaxResult<?> changeStatus(@RequestBody RoleDTO request) {
        Role role = roleConvert.toEntity(request);
        roleService.checkRoleAllowed(role);
        roleService.checkRoleDataScope(role.getId());
        role.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(roleService.updateRoleStatus(role));
    }

    @Log(title = "角色管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/remove/{roleIds}")
    public AjaxResult<?> remove(@PathVariable Long[] roleIds) {
        return toAjax(roleService.deleteRoleByIds(roleIds));
    }

    @GetMapping("/optionSelect")
    public AjaxResult<?> optionSelect() {
        return success(roleConvert.toVoList(roleService.selectRoleAll()));
    }

    /**
     * 分页查询角色下拉选项。
     *
     * @param query   角色查询条件
     * @param pageNum 页码
     * @return 角色下拉分页数据
     */
    @PostMapping("/options")
    public AjaxResult<?> options(@RequestBody RoleDTO query, @RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<Role> list = roleService.selectRoleList(query);
        return success(getLabelValuePage(list, currentPage, item ->
                new LabelValue<>(item.getRoleName() + "（" + item.getRoleKey() + "）", item.getId())));
    }

    @PostMapping("/allocatedList")
    public TableDataInfo allocatedList(@RequestBody UserDTO user) {
        startPage();
        List<User> list = userService.selectAllocatedList(user, user.getRoleId());
        List<UserVO> views = userConvert.toVoList(list);
        views.forEach(view -> view.setPassword(null));
        return getDataTable(list, views);
    }

    @PostMapping("/unallocatedList")
    public TableDataInfo unallocatedList(@RequestBody UserDTO user) {
        startPage();
        List<User> list = userService.selectUnallocatedList(user, user.getRoleId());
        List<UserVO> views = userConvert.toVoList(list);
        views.forEach(view -> view.setPassword(null));
        return getDataTable(list, views);
    }

    @Log(title = "角色管理", businessType = BusinessType.GRANT)
    @PutMapping("/cancelAuthUser")
    public AjaxResult<?> cancelAuthUser(@RequestBody UserRoleDTO request) {
        UserRole userRole = userRoleConvert.toEntity(request);
        return toAjax(roleService.deleteAuthUser(userRole));
    }

    @Log(title = "角色管理", businessType = BusinessType.GRANT)
    @PutMapping("/cancelAuthUserAll")
    public AjaxResult<?> cancelAuthUserAll(Long roleId, Long[] userIds) {
        return toAjax(roleService.deleteAuthUsers(roleId, userIds));
    }

    @Log(title = "角色管理", businessType = BusinessType.GRANT)
    @PutMapping("/selectAuthUserAll")
    public AjaxResult<?> selectAuthUserAll(Long roleId, Long[] userIds) {
        roleService.checkRoleDataScope(roleId);
        return toAjax(roleService.insertAuthUsers(roleId, userIds));
    }

    @GetMapping(value = "/deptTree/{roleId}")
    public AjaxResult<?> deptTree(@PathVariable Long roleId) {
        AjaxResult<?> ajax = AjaxResult.success();
        ajax.put("checkedKeys", deptService.selectDeptListByRoleId(roleId));
        ajax.put("depts", deptService.selectDeptTreeList(new DeptDTO()));
        return ajax;
    }

    @GetMapping(value = "/systemList/{roleId}")
    public AjaxResult<?> systemList(@PathVariable Long roleId) {
        AjaxResult<?> ajax = AjaxResult.success();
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
    public AjaxResult<?> tenantList(@PathVariable Long roleId) {
        roleService.checkRoleDataScope(roleId);
        RoleDTO role = roleService.selectRoleDetailById(roleId);
        AjaxResult<?> ajax = AjaxResult.success();
        ajax.put("checkedKeys", role == null ? new Long[0] : role.getTenantIds());
        ajax.put("tenants", tenantService.selectTenantList(new TenantDTO()));
        return ajax;
    }
}
