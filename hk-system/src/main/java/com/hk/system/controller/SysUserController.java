package com.hk.system.controller;

import com.hk.common.core.domain.R;
import com.hk.common.core.text.Convert;
import com.hk.common.core.utils.DateUtils;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.utils.poi.ExcelUtil;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.annotation.ApiWhitelist;
import com.hk.common.security.service.TokenService;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.api.convert.SysRoleConvert;
import com.hk.system.api.convert.SysDeptConvert;
import com.hk.system.api.convert.SysSystemConvert;
import com.hk.system.api.convert.SysUserConvert;
import com.hk.system.api.domain.SysDept;
import com.hk.system.api.domain.SysRole;
import com.hk.system.api.domain.SysUser;
import com.hk.system.api.domain.dto.SysRoleDTO;
import com.hk.system.api.domain.dto.SysDeptDTO;
import com.hk.system.api.domain.dto.SysUserDTO;
import com.hk.system.api.domain.vo.SysUserVO;
import com.hk.system.api.model.LoginUser;
import com.hk.system.api.model.PermissionResource;
import com.hk.system.convert.SysPostConvert;
import com.hk.system.domain.SysTenant;
import com.hk.system.domain.vo.SysCurrentUserVO;
import com.hk.system.service.*;
import com.hk.system.service.excel.SysUserExcelService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 用户信息
 *
 * @author hk
 * @date 2026-08-14 16:39:55
 */
@Slf4j
@RestController
@RequestMapping("/user")
public class SysUserController extends BaseController {

    @Resource
    private ISysUserService userService;

    @Resource
    private SysUserExcelService excelService;

    @Resource
    private SysUserConvert userConvert;

    @Resource
    private SysDeptConvert deptConvert;

    @Resource
    private SysRoleConvert roleConvert;

    @Resource
    private SysPostConvert postConvert;

    @Resource
    private ISysRoleService roleService;

    @Resource
    private ISysDeptService deptService;

    @Resource
    private ISysPostService postService;

    @Resource
    private ISysPermissionService permissionService;

    @Resource
    private TokenService tokenService;

    @Resource
    private IPermissionResourceService permissionResourceService;

    @Resource
    private ISysConfigService configService;

    @Resource
    private ISysTenantService tenantService;

    /**
     * 获取用户列表
     */
    @GetMapping("/list")
    public TableDataInfo list(SysUserDTO query) {
        SysUser user = userConvert.toEntity(query);
        startPage();
        List<SysUser> list = userService.selectUserList(user);
        List<SysUserVO> views = userConvert.toVoList(list);
        views.forEach(view -> view.setPassword(null));
        return getDataTable(list, views);
    }

    @Log(title = "用户管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, SysUserDTO query) {
        excelService.export(response, excelService.selectExportData(userConvert.toEntity(query)));
    }

    @Log(title = "用户管理", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<SysUser> util = new ExcelUtil<SysUser>(SysUser.class);
        List<SysUser> userList = util.importExcel(file.getInputStream());
        String operName = SecurityUtils.getUsername();
        String message = userService.importUser(userList, updateSupport, operName);
        return success(message);
    }

    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException {
        ExcelUtil<SysUser> util = new ExcelUtil<SysUser>(SysUser.class);
        util.importTemplateExcel(response, "用户数据");
    }

    /**
     * 加载登录用户及其完整权限上下文。
     *
     * @param username 用户名
     * @return 登录用户及其角色、资源、租户和数据权限
     */
    @ApiWhitelist
    @GetMapping("/info/{username}")
    public R<LoginUser> info(@PathVariable String username) {
        long totalStartNanos = System.nanoTime();
        SysUser sysUser = userService.selectUserByUserName(username);
        long userQueryMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - totalStartNanos);
        if (StringUtils.isNull(sysUser)) {
            log.info("登录用户信息加载耗时，username={}，userQueryMs={}，result=notFound",
                    username, userQueryMillis);
            return R.fail("用户名或密码错误");
        }
        LoginUser sysUserVo = new LoginUser();
        sysUserVo.setSysUser(userConvert.toVo(sysUser));

        long roleStartNanos = System.nanoTime();
        sysUserVo.setRoles(permissionService.getRolePermission(sysUser));
        long roleMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - roleStartNanos);

        long resourceStartNanos = System.nanoTime();
        sysUserVo.setPermissionResource(permissionResourceService.getResource(sysUser));
        long resourceMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - resourceStartNanos);

        long tenantStartNanos = System.nanoTime();
        List<SysTenant> tenants = tenantService.selectAccessibleTenants(sysUser.getUserId());
        List<Long> tenantIds = tenants.stream().map(SysTenant::getTenantId).toList();
        sysUserVo.setDefaultTenantId(tenantIds.isEmpty() ? null : tenantIds.get(0));
        sysUserVo.setTenantDataSourceKeys(buildTenantDataSourceKeys(tenants));
        long tenantMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - tenantStartNanos);

        long dataScopeStartNanos = System.nanoTime();
        sysUserVo.setDataScope(permissionService.resolveDataScopeSnapshot(sysUser.getUserId()));
        long dataScopeMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - dataScopeStartNanos);
        long totalMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - totalStartNanos);
        log.info("登录用户信息加载耗时，username={}，userQueryMs={}，roleMs={}，resourceMs={}，tenantMs={}，dataScopeMs={}，totalMs={}",
                username, userQueryMillis, roleMillis, resourceMillis, tenantMillis, dataScopeMillis, totalMillis);
        return R.ok(sysUserVo);
    }

    /**
     * 注册用户信息
     */
    @ApiWhitelist
    @PostMapping("/register")
    public R<Boolean> register(@RequestBody SysUserDTO request) {
        SysUser sysUser = userConvert.toEntity(request);
        String username = sysUser.getUserName();
        if (!("true".equals(configService.selectConfigByKey("sys.account.registerUser")))) {
            return R.fail("当前系统没有开启注册功能！");
        }
        if (!userService.checkUserNameUnique(sysUser)) {
            return R.fail("保存用户'" + username + "'失败，注册账号已存在");
        }
        return R.ok(userService.registerUser(sysUser));
    }

    /**
     * 记录用户登录IP地址和登录时间
     */
    @ApiWhitelist
    @PutMapping("/recordlogin")
    public R<Boolean> recordlogin(@RequestBody SysUserDTO request) {
        return R.ok(userService.updateLoginInfo(userConvert.toEntity(request)));
    }

    /**
     * 获取用户信息
     *
     * @return 用户信息
     */
    @GetMapping("getInfo")
    public AjaxResult getInfo() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUserVO user = loginUser.getSysUser();
        SysUser databaseUser = userService.getById(loginUser.getUserid());
        if (StringUtils.isNull(databaseUser)) {
            return AjaxResult.error("当前登录用户不存在，请重新登录");
        }
        PermissionResource permissionResource = permissionResourceService.getResource(databaseUser);
        Set<String> roles = loginUser.getRoles();
        AjaxResult ajax = AjaxResult.success();
        /**
         * 每次刷新会话时从系统库实时计算，避免继续使用角色授权变更前的令牌快照。
         */
        List<com.hk.system.domain.SysTenant> tenants = tenantService.selectAccessibleTenants(databaseUser.getUserId());
        List<Long> tenantIds = tenants.stream().map(com.hk.system.domain.SysTenant::getTenantId).toList();
        loginUser.setDefaultTenantId(tenantIds.isEmpty() ? null : tenantIds.get(0));
        loginUser.setTenantDataSourceKeys(buildTenantDataSourceKeys(tenants));
        loginUser.setDataScope(permissionService.resolveDataScopeSnapshot(databaseUser.getUserId()));
        loginUser.setPermissionResource(permissionResource);
        tokenService.setLoginUser(loginUser);
        ajax.put("user", SysCurrentUserVO.from(databaseUser));
        ajax.put("roles", roles);
        ajax.put("tenantIds", tenantIds);
        ajax.put("defaultTenantId", tenantIds.isEmpty() ? null : tenantIds.get(0));
        ajax.put("permissionResource", permissionResource);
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
    private Map<String, String> buildTenantDataSourceKeys(List<SysTenant> tenants) {
        return tenants.stream().collect(Collectors.toMap(
                tenant -> String.valueOf(tenant.getTenantId()), SysTenant::getDataSourceKey));
    }

    /**
     * 根据用户编号获取详细信息
     */
    @GetMapping(value = {"/", "/{userId}"})
    public AjaxResult getInfo(@PathVariable(required = false) Long userId) {
        AjaxResult ajax = AjaxResult.success();
        if (StringUtils.isNotNull(userId)) {
            userService.checkUserDataScope(userId);
            SysUser sysUser = userService.selectUserById(userId);
            SysUserVO view = userConvert.toVo(sysUser);
            view.setPassword(null);
            ajax.put(AjaxResult.DATA_TAG, view);
            ajax.put("postIds", postService.selectPostListByUserId(userId));
            ajax.put("roleIds", roleService.selectRoleListByUserId(userId));
        }
        List<SysRole> roles = roleService.selectRoleAll();
        List<SysRole> selectableRoles = SecurityUtils.isAdmin(userId) ? roles : roles.stream().filter(r -> !r.isAdmin()).collect(Collectors.toList());
        ajax.put("roles", roleConvert.toVoList(selectableRoles));
        ajax.put("posts", postConvert.toVoList(postService.selectPostAll()));
        return ajax;
    }

    /**
     * 新增用户
     */
    @Log(title = "用户管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody SysUserDTO user) {
        SysUser entity = userConvert.toEntity(user);
        deptService.checkDeptDataScope(user.getDeptId());
        roleService.checkRoleDataScope(user.getRoleIds());
        if (!StringUtils.equalsAny(user.getUserType(), "00", "01")) {
            return error("新增用户失败，用户类型只能为系统平台或业务平台");
        } else if (!userService.checkUserNameUnique(entity)) {
            return error("新增用户'" + user.getUserName() + "'失败，登录账号已存在");
        } else if (StringUtils.isNotEmpty(user.getPhonenumber()) && !userService.checkPhoneUnique(entity)) {
            return error("新增用户'" + user.getUserName() + "'失败，手机号码已存在");
        } else if (StringUtils.isNotEmpty(user.getEmail()) && !userService.checkEmailUnique(entity)) {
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
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody SysUserDTO user) {
        SysUser entity = userConvert.toEntity(user);
        userService.checkUserAllowed(entity);
        userService.checkUserDataScope(user.getUserId());
        deptService.checkDeptDataScope(user.getDeptId());
        roleService.checkRoleDataScope(user.getRoleIds());
        if (!userService.checkUserNameUnique(entity)) {
            return error("修改用户'" + user.getUserName() + "'失败，登录账号已存在");
        } else if (StringUtils.isNotEmpty(user.getPhonenumber()) && !userService.checkPhoneUnique(entity)) {
            return error("修改用户'" + user.getUserName() + "'失败，手机号码已存在");
        } else if (StringUtils.isNotEmpty(user.getEmail()) && !userService.checkEmailUnique(entity)) {
            return error("修改用户'" + user.getUserName() + "'失败，邮箱账号已存在");
        }
        user.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(userService.updateUser(user));
    }

    /**
     * 删除用户
     */
    @Log(title = "用户管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{userIds}")
    public AjaxResult remove(@PathVariable Long[] userIds) {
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
    public AjaxResult resetPwd(@RequestBody SysUserDTO request) {
        SysUser user = userConvert.toEntity(request);
        userService.checkUserAllowed(user);
        userService.checkUserDataScope(user.getUserId());
        user.setPassword(SecurityUtils.encryptPassword(user.getPassword()));
        user.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(userService.resetPwd(user));
    }

    /**
     * 状态修改
     */
    @Log(title = "用户管理", businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus")
    public AjaxResult changeStatus(@RequestBody SysUserDTO request) {
        SysUser user = userConvert.toEntity(request);
        userService.checkUserAllowed(user);
        userService.checkUserDataScope(user.getUserId());
        user.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(userService.updateUserStatus(user));
    }

    /**
     * 根据用户编号获取授权角色
     */
    @GetMapping("/authRole/{userId}")
    public AjaxResult authRole(@PathVariable("userId") Long userId) {
        AjaxResult ajax = AjaxResult.success();
        SysUser user = userService.selectUserById(userId);
        List<SysRoleDTO> roles = roleService.selectRolesByUserId(userId);
        SysUserVO view = userConvert.toVo(user);
        view.setPassword(null);
        ajax.put("user", view);
        List<SysRoleDTO> selectableRoles = SecurityUtils.isAdmin(userId) ? roles : roles.stream()
                .filter(r -> !SysRole.isAdmin(r.getRoleId())).collect(Collectors.toList());
        ajax.put("roles", roleConvert.toVoListFromDtoList(selectableRoles));
        return ajax;
    }

    /**
     * 用户授权角色
     */
    @Log(title = "用户管理", businessType = BusinessType.GRANT)
    @PutMapping("/authRole")
    public AjaxResult insertAuthRole(Long userId, Long[] roleIds) {
        userService.checkUserDataScope(userId);
        roleService.checkRoleDataScope(roleIds);
        userService.insertUserAuth(userId, roleIds);
        return success();
    }

    /**
     * 获取部门树列表
     */
    @GetMapping("/deptTree")
    public AjaxResult deptTree(SysDeptDTO query) {
        return success(deptService.selectDeptTreeList(deptConvert.toEntity(query)));
    }
}
