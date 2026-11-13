package com.hk.system.user.controller;

import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.web.domain.LabelValue;
import com.hk.common.security.permission.model.DataScopePermission;
import com.hk.common.core.utils.text.Convert;
import com.hk.common.core.utils.DateUtils;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.web.annotation.ApiWhitelist;
import com.hk.common.security.auth.service.TokenService;
import com.hk.common.security.auth.utils.SecurityUtils;
import com.hk.system.api.organization.domain.dto.DeptDTO;
import com.hk.system.api.permission.domain.dto.RoleDTO;
import com.hk.system.api.user.domain.dto.UserDTO;
import com.hk.system.api.organization.domain.dto.WorkflowOrganizationQuery;
import com.hk.system.api.user.domain.vo.UserVO;
import com.hk.system.api.user.enums.UserStatus;
import com.hk.system.api.organization.domain.vo.WorkflowOrganizationUserVO;
import com.hk.system.api.model.LoginUser;
import com.hk.common.security.permission.model.PermissionResource;
import com.hk.system.organization.convert.DeptConvert;
import com.hk.system.organization.convert.PostConvert;
import com.hk.system.permission.convert.RoleConvert;
import com.hk.system.user.convert.UserConvert;
import com.hk.system.permission.domain.Role;
import com.hk.system.tenant.domain.Tenant;
import com.hk.system.user.domain.User;
import com.hk.system.user.domain.vo.CurrentUserVO;
import com.hk.system.configuration.service.IConfigService;
import com.hk.system.organization.service.IDeptService;
import com.hk.system.permission.service.IPermissionService;
import com.hk.system.organization.service.IPostService;
import com.hk.system.permission.service.IRoleService;
import com.hk.system.tenant.service.ITenantService;
import com.hk.system.user.service.IUserService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 用户信息
 *
 * @author hk
 * @date 2026-11-06 10:46:19
 */
@Slf4j
@RestController
@RequestMapping("/user")
public class UserController extends BaseController {

    @Resource
    private IUserService userService;

    @Resource
    private UserConvert userConvert;

    @Resource
    private RoleConvert roleConvert;

    @Resource
    private PostConvert postConvert;

    @Resource
    private IRoleService roleService;

    @Resource
    private IDeptService deptService;

    @Resource
    private IPostService postService;

    @Resource
    private IPermissionService permissionService;

    @Resource
    private TokenService tokenService;

    @Resource
    private IConfigService configService;

    @Resource
    private ITenantService tenantService;

    /**
     * 解析工作流核心审批规则需要的有效用户。
     *
     * @param query 工作流组织目录查询条件
     * @return 有效用户列表
     */
    @PostMapping("/workflow-organization/resolve")
    public AjaxResult<List<WorkflowOrganizationUserVO>> resolveWorkflowOrganization(
            @RequestBody WorkflowOrganizationQuery query) {
        return AjaxResult.ok(userService.resolveWorkflowOrganization(query));
    }

    /**
     * 获取用户列表
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody UserDTO query) {
        startPage();
        List<UserVO> list = userService.selectUserList(query);
        for (UserVO view : list) {
            view.setPassword(null);
        }
        return getDataTable(list);
    }

    /**
     * 分页查询用户下拉选项。
     *
     * @param query   用户查询条件
     * @param pageNum 页码
     * @return 用户下拉分页数据
     */
    @PostMapping("/options")
    public AjaxResult<?> options(@RequestBody UserDTO query, @RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<UserVO> list = userService.selectUserList(query);
        return success(getLabelValuePage(list, currentPage, item ->
                new LabelValue<>(item.getNickName() + "（" + item.getUserName() + "）", item.getId())));
    }

    /**
     * 仅供内部认证流程查询基础账号，不触发权限及租户加载。
     *
     * @param username 用户名
     * @param source 内部请求来源
     * @return 账号校验所需的基础用户信息
     */
    @GetMapping("/login-account/{username}")
    public AjaxResult<UserVO> loginAccount(@PathVariable String username,
            @RequestHeader(value = SecurityConstants.FROM_SOURCE, required = false) String source) {
        if (!SecurityConstants.INNER.equals(source)) {
            return AjaxResult.fail("仅允许内部服务查询认证账号");
        }
        long startNanos = System.nanoTime();
        User user = userService.selectUserByUserName(username);
        log.info("认证账号加载耗时，username={}，accountMs={}，found={}", username,
                TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos), user != null);
        if (user == null) {
            return AjaxResult.fail("用户名或密码错误");
        }
        return AjaxResult.ok(userConvert.toVo(user));
    }

    /**
     * 密码校验成功后，由内部认证流程加载登录用户及其完整权限上下文。
     *
     * @param username 用户名
     * @param source 内部请求来源
     * @return 登录用户及其角色、资源、租户和数据权限
     */
    @GetMapping("/info/{username}")
    public AjaxResult<LoginUser> info(@PathVariable String username,
            @RequestHeader(value = SecurityConstants.FROM_SOURCE, required = false) String source) {
        if (!SecurityConstants.INNER.equals(source)) {
            return AjaxResult.fail("仅允许内部服务加载登录上下文");
        }
        long totalStartNanos = System.nanoTime();
        User sysUser = userService.selectUserByUserName(username);
        long userQueryMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - totalStartNanos);
        if (StringUtils.isNull(sysUser)) {
            log.info("登录用户信息加载耗时，username={}，userQueryMs={}，result=notFound",
                    username, userQueryMillis);
            return AjaxResult.fail("用户名或密码错误");
        }
        if (UserStatus.DELETED.getCode().equals(sysUser.getDelFlag())
                || CommonStatus.DISABLED.getCode().equals(sysUser.getStatus())) {
            return AjaxResult.fail("账号已停用或删除，请重新登录");
        }
        LoginUser sysUserVo = new LoginUser();
        sysUserVo.setSysUser(userConvert.toVo(sysUser));

        long permissionStartNanos = System.nanoTime();
        permissionService.loadPermissions(sysUserVo);
        long permissionMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - permissionStartNanos);

        long tenantStartNanos = System.nanoTime();
        List<Tenant> tenants = tenantService.selectAccessibleTenants(sysUser.getId());
        List<Long> tenantIds = tenants.stream().map(Tenant::getId).toList();
        sysUserVo.setDefaultTenantId(tenantIds.isEmpty() ? null : tenantIds.get(0));
        sysUserVo.setTenantDataSourceKeys(buildTenantDataSourceKeys(tenants));
        long tenantMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - tenantStartNanos);

        long totalMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - totalStartNanos);
        log.info("登录用户信息加载耗时，username={}，userQueryMs={}，permissionMs={}，tenantMs={}，totalMs={}",
                username, userQueryMillis, permissionMillis, tenantMillis, totalMillis);
        return AjaxResult.ok(sysUserVo);
    }

    /**
     * 注册用户信息
     */
    @ApiWhitelist
    @PostMapping("/register")
    public AjaxResult<Boolean> register(@RequestBody UserDTO request) {
        User sysUser = userConvert.toEntity(request);
        String username = sysUser.getUserName();
        if (!("true".equals(configService.selectConfigByKey("sys.account.registerUser")))) {
            return AjaxResult.fail("当前系统没有开启注册功能！");
        }
        if (!userService.checkUserNameUnique(sysUser.getUserName())) {
            return AjaxResult.fail("保存用户'" + username + "'失败，注册账号已存在");
        }
        return AjaxResult.ok(userService.registerUser(sysUser));
    }

    /**
     * 记录用户登录IP地址和登录时间
     */
    @ApiWhitelist
    @PutMapping("/recordlogin")
    public AjaxResult<Boolean> recordlogin(@RequestBody UserDTO request) {
        return AjaxResult.ok(userService.updateLoginInfo(userConvert.toEntity(request)));
    }

    /**
     * 获取用户信息并复用完整登录权限快照；缺失或旧格式快照仅补载一次。
     *
     * @return 用户信息
     */
    @GetMapping("/getInfo")
    public AjaxResult<?> getInfo() {
        LoginUser loginUser = SecurityUtils.getLoginUser(LoginUser.class);
        UserVO user = loginUser.getSysUser();
        User databaseUser = userService.getById(loginUser.getUserid());
        if (StringUtils.isNull(databaseUser)) {
            return AjaxResult.error("当前登录用户不存在，请重新登录");
        }
        loginUser.setSysUser(userConvert.toVo(databaseUser));
        DataScopePermission dataPermission = loginUser.getDataPermission();
        if (loginUser.getPermissionResource() == null || loginUser.getRoles() == null
                || dataPermission == null
                || !Objects.equals(dataPermission.getUserId(), databaseUser.getId())
                || !Objects.equals(dataPermission.getFormatVersion(), DataScopePermission.CURRENT_FORMAT_VERSION)) {
            permissionService.loadPermissions(loginUser);
        }
        Set<String> roles = loginUser.getRoles();
        AjaxResult<?> ajax = AjaxResult.success();
        List<Tenant> tenants = tenantService.selectAccessibleTenants(databaseUser.getId());
        List<Long> tenantIds = tenants.stream().map(Tenant::getId).toList();
        loginUser.setDefaultTenantId(tenantIds.isEmpty() ? null : tenantIds.get(0));
        loginUser.setTenantDataSourceKeys(buildTenantDataSourceKeys(tenants));
        tokenService.setLoginUser(loginUser);
        ajax.put("user", CurrentUserVO.from(databaseUser));
        ajax.put("roles", roles);
        ajax.put("tenantIds", tenantIds);
        ajax.put("defaultTenantId", tenantIds.isEmpty() ? null : tenantIds.get(0));
        ajax.put("permissionResource", loginUser.getPermissionResource());
        ajax.put("pwdChrtype", getSysAccountChrtype());
        ajax.put("isDefaultModifyPwd", initPasswordIsModify(user.getPwdUpdateDate()));
        ajax.put("isPasswordExpired", passwordIsExpiration(user.getPwdUpdateDate()));
        return ajax;
    }

    /**
     * 获取用户密码自定义配置规则。
     *
     * @return 密码字符类型
     */
    public String getSysAccountChrtype() {
        return Convert.toStr(configService.selectConfigByKey("sys.account.chrtype"), "0");
    }

    /**
     * 检查初始密码是否提醒修改。
     *
     * @param pwdUpdateDate 密码更新时间
     * @return 需要提醒时返回 true
     */
    public boolean initPasswordIsModify(Date pwdUpdateDate) {
        Integer initPasswordModify = Convert.toInt(configService.selectConfigByKey("sys.account.initPasswordModify"));
        return initPasswordModify != null && initPasswordModify == 1 && pwdUpdateDate == null;
    }

    /**
     * 检查密码是否过期。
     *
     * @param pwdUpdateDate 密码更新时间
     * @return 已过期时返回 true
     */
    public boolean passwordIsExpiration(Date pwdUpdateDate) {
        Integer passwordValidateDays = Convert.toInt(configService.selectConfigByKey("sys.account.passwordValidateDays"));
        if (passwordValidateDays != null && passwordValidateDays > 0) {
            if (StringUtils.isNull(pwdUpdateDate)) {
                return true;
            }
            Date nowDate = DateUtils.getNowDate();
            return DateUtils.differentDaysByMillisecond(nowDate, pwdUpdateDate) > passwordValidateDays;
        }
        return false;
    }

    /**
     * 构建登录态租户与数据源键映射。
     *
     * @param tenants 可访问租户列表
     * @return 租户标识字符串与数据源键映射
     */
    private Map<String, String> buildTenantDataSourceKeys(List<Tenant> tenants) {
        return tenants.stream().collect(Collectors.toMap(
                tenant -> String.valueOf(tenant.getId()), Tenant::getDataSourceKey));
    }

    /**
     * 根据用户编号获取详细信息
     */
    @GetMapping(value = {"/", "/{userId}"})
    public AjaxResult<UserVO> getInfo(@PathVariable(required = false) Long userId) {
        AjaxResult<UserVO> ajax = AjaxResult.success();
        if (StringUtils.isNotNull(userId)) {
            userService.checkUserDataScope(userId);
            UserVO view = userService.selectUserDetailById(userId);
            if (view == null) {
                return AjaxResult.fail("用户不存在");
            }
            view.setPassword(null);
            ajax.setData(view);
            ajax.put("postIds", postService.selectPostListByUserId(userId));
            ajax.put("roleIds", roleService.selectRoleListByUserId(userId));
        }
        List<Role> roles = roleService.selectRoleAll();
        List<Role> selectableRoles = SecurityUtils.isAdmin(userId) ? roles : roles.stream().filter(r -> !r.isAdmin()).collect(Collectors.toList());
        ajax.put("roles", roleConvert.toVoList(selectableRoles));
        ajax.put("posts", postConvert.toVoList(postService.selectPostAll()));
        return ajax;
    }

    /**
     * 新增用户
     */
    @Log(title = "用户管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult<?> add(@Validated @RequestBody UserDTO user) {
        User entity = userConvert.toEntity(user);
        deptService.checkDeptDataScope(user.getDeptId());
        roleService.checkRoleDataScope(user.getRoleIds());
        if (!StringUtils.equalsAny(user.getUserType(), "00", "01")) {
            return error("新增用户失败，用户类型只能为系统平台或业务平台");
        } else if (!userService.checkUserNameUnique(entity.getUserName())) {
            return error("新增用户'" + user.getUserName() + "'失败，登录账号已存在");
        } else if (StringUtils.isNotEmpty(user.getPhonenumber()) && !userService.checkPhoneUnique(entity.getPhonenumber())) {
            return error("新增用户'" + user.getUserName() + "'失败，手机号码已存在");
        } else if (StringUtils.isNotEmpty(user.getEmail()) && !userService.checkEmailUnique(entity.getEmail())) {
            return error("新增用户'" + user.getUserName() + "'失败，邮箱账号已存在");
        }
        user.setCreateBy(SecurityUtils.getUsername());
        user.setPassword(SecurityUtils.encryptPassword(user.getPassword()));
        return toAjax(userService.insertUser(user));
    }

    /**
     * 修改用户
     */
    @Log(title = "用户管理", businessType = BusinessType.UPDATE)
    @PutMapping("/edit")
    public AjaxResult<?> edit(@Validated @RequestBody UserDTO user) {
        User entity = userConvert.toEntity(user);
        userService.checkUserAllowed(entity);
        userService.checkUserDataScope(user.getId());
        deptService.checkDeptDataScope(user.getDeptId());
        roleService.checkRoleDataScope(user.getRoleIds());
        User original = entity.getId() == null ? null
                : userService.getById(entity.getId());
        if (original == null) {
            return error("待修改的数据不存在");
        }
        if (!Objects.equals(original.getUserName(), entity.getUserName())
                && !userService.checkUserNameUnique(entity.getUserName())) {
            return error("修改用户'" + user.getUserName() + "'失败，登录账号已存在");
        } else if (StringUtils.isNotEmpty(user.getPhonenumber()) && !Objects.equals(original.getPhonenumber(), entity.getPhonenumber())
                && !userService.checkPhoneUnique(entity.getPhonenumber())) {
            return error("修改用户'" + user.getUserName() + "'失败，手机号码已存在");
        } else if (StringUtils.isNotEmpty(user.getEmail()) && !Objects.equals(original.getEmail(), entity.getEmail())
                && !userService.checkEmailUnique(entity.getEmail())) {
            return error("修改用户'" + user.getUserName() + "'失败，邮箱账号已存在");
        }
        user.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(userService.updateUser(user));
    }

    /**
     * 删除用户
     */
    @Log(title = "用户管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/remove/{userIds}")
    public AjaxResult<?> remove(@PathVariable Long[] userIds) {
        if (ArrayUtils.contains(userIds, SecurityUtils.getUserId())) {
            return error("当前用户不能删除");
        }
        return toAjax(userService.deleteUserByIds(userIds));
    }

    /**
     * 重置密码
     */
    @Log(title = "用户管理", businessType = BusinessType.UPDATE)
    @PutMapping("/resetPwd")
    public AjaxResult<?> resetPwd(@RequestBody UserDTO request) {
        User user = userConvert.toEntity(request);
        userService.checkUserAllowed(user);
        userService.checkUserDataScope(user.getId());
        user.setPassword(SecurityUtils.encryptPassword(user.getPassword()));
        user.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(userService.resetPwd(user));
    }

    /**
     * 状态修改
     */
    @Log(title = "用户管理", businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus")
    public AjaxResult<?> changeStatus(@RequestBody UserDTO request) {
        User user = userConvert.toEntity(request);
        userService.checkUserAllowed(user);
        userService.checkUserDataScope(user.getId());
        user.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(userService.updateUserStatus(user));
    }

    /**
     * 根据用户编号获取授权角色
     */
    @GetMapping("/authRole/{userId}")
    public AjaxResult<?> authRole(@PathVariable Long userId) {
        AjaxResult<?> ajax = AjaxResult.success();
        User user = userService.selectUserById(userId);
        List<RoleDTO> roles = roleService.selectRolesByUserId(userId);
        UserVO view = userConvert.toVo(user);
        view.setPassword(null);
        ajax.put("user", view);
        List<RoleDTO> selectableRoles = SecurityUtils.isAdmin(userId) ? roles : roles.stream()
                .filter(r -> !Role.isAdmin(r.getId())).collect(Collectors.toList());
        ajax.put("roles", roleConvert.toVoListFromDtoList(selectableRoles));
        return ajax;
    }

    /**
     * 用户授权角色
     */
    @Log(title = "用户管理", businessType = BusinessType.GRANT)
    @PutMapping("/insertAuthRole")
    public AjaxResult<?> insertAuthRole(Long userId, Long[] roleIds) {
        userService.checkUserDataScope(userId);
        roleService.checkRoleDataScope(roleIds);
        userService.insertUserAuth(userId, roleIds);
        return success();
    }

    /**
     * 获取部门树列表
     */
    @PostMapping("/deptTree")
    public AjaxResult<?> deptTree(@RequestBody DeptDTO query) {
        return success(deptService.selectDeptTreeList(query));
    }
}
