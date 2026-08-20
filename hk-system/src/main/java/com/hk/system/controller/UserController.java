package com.hk.system.controller;

import com.hk.common.core.domain.R;
import com.hk.common.core.model.LabelValue;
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
import com.hk.system.api.convert.RoleConvert;
import com.hk.system.api.convert.DeptConvert;
import com.hk.system.api.convert.SystemConvert;
import com.hk.system.api.convert.UserConvert;
import com.hk.system.api.domain.Dept;
import com.hk.system.api.domain.Role;
import com.hk.system.api.domain.User;
import com.hk.system.api.domain.dto.RoleDTO;
import com.hk.system.api.domain.dto.DeptDTO;
import com.hk.system.api.domain.dto.UserDTO;
import com.hk.system.api.domain.vo.UserVO;
import com.hk.system.api.model.LoginUser;
import com.hk.system.api.model.PermissionResource;
import com.hk.system.convert.PostConvert;
import com.hk.system.domain.Tenant;
import com.hk.system.domain.vo.CurrentUserVO;
import com.hk.system.service.*;
import com.hk.system.service.excel.UserExcelService;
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
public class UserController extends BaseController {

    @Resource
    private IUserService userService;

    @Resource
    private UserExcelService excelService;

    @Resource
    private UserConvert userConvert;

    @Resource
    private DeptConvert deptConvert;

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
    private IPermissionResourceService permissionResourceService;

    @Resource
    private IConfigService configService;

    @Resource
    private ITenantService tenantService;

    /**
     * 获取用户列表
     */
    @GetMapping("/list")
    public TableDataInfo list(UserDTO query) {
        User user = userConvert.toEntity(query);
        startPage();
        List<User> list = userService.selectUserList(user);
        List<UserVO> views = userConvert.toVoList(list);
        views.forEach(view -> view.setPassword(null));
        return getDataTable(list, views);
    }

    /**
     * 分页查询用户下拉选项。
     *
     * @param query 用户查询条件
     * @param pageNum 页码
     * @return 用户下拉分页数据
     */
    @GetMapping("/options")
    public AjaxResult options(UserDTO query, @RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<User> list = userService.selectUserList(userConvert.toEntity(query));
        return success(getLabelValuePage(list, currentPage, item ->
                new LabelValue<>(item.getNickName() + "（" + item.getUserName() + "）", item.getUserId())));
    }

    @Log(title = "用户管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, UserDTO query) {
        excelService.export(response, excelService.selectExportData(userConvert.toEntity(query)));
    }

    @Log(title = "用户管理", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<User> util = new ExcelUtil<User>(User.class);
        List<User> userList = util.importExcel(file.getInputStream());
        String operName = SecurityUtils.getUsername();
        String message = userService.importUser(userList, updateSupport, operName);
        return success(message);
    }

    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException {
        ExcelUtil<User> util = new ExcelUtil<User>(User.class);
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
        User sysUser = userService.selectUserByUserName(username);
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
        List<Tenant> tenants = tenantService.selectAccessibleTenants(sysUser.getUserId());
        List<Long> tenantIds = tenants.stream().map(Tenant::getTenantId).toList();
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
    public R<Boolean> register(@RequestBody UserDTO request) {
        User sysUser = userConvert.toEntity(request);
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
    public R<Boolean> recordlogin(@RequestBody UserDTO request) {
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
        UserVO user = loginUser.getSysUser();
        User databaseUser = userService.getById(loginUser.getUserid());
        if (StringUtils.isNull(databaseUser)) {
            return AjaxResult.error("当前登录用户不存在，请重新登录");
        }
        PermissionResource permissionResource = permissionResourceService.getResource(databaseUser);
        Set<String> roles = loginUser.getRoles();
        AjaxResult ajax = AjaxResult.success();
        /**
         * 每次刷新会话时从系统库实时计算，避免继续使用角色授权变更前的令牌快照。
         */
        List<com.hk.system.domain.Tenant> tenants = tenantService.selectAccessibleTenants(databaseUser.getUserId());
        List<Long> tenantIds = tenants.stream().map(com.hk.system.domain.Tenant::getTenantId).toList();
        loginUser.setDefaultTenantId(tenantIds.isEmpty() ? null : tenantIds.get(0));
        loginUser.setTenantDataSourceKeys(buildTenantDataSourceKeys(tenants));
        loginUser.setDataScope(permissionService.resolveDataScopeSnapshot(databaseUser.getUserId()));
        loginUser.setPermissionResource(permissionResource);
        tokenService.setLoginUser(loginUser);
        ajax.put("user", CurrentUserVO.from(databaseUser));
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
    private Map<String, String> buildTenantDataSourceKeys(List<Tenant> tenants) {
        return tenants.stream().collect(Collectors.toMap(
                tenant -> String.valueOf(tenant.getTenantId()), Tenant::getDataSourceKey));
    }

    /**
     * 根据用户编号获取详细信息
     */
    @GetMapping(value = {"/", "/{userId}"})
    public AjaxResult getInfo(@PathVariable(required = false) Long userId) {
        AjaxResult ajax = AjaxResult.success();
        if (StringUtils.isNotNull(userId)) {
            userService.checkUserDataScope(userId);
            User sysUser = userService.selectUserById(userId);
            UserVO view = userConvert.toVo(sysUser);
            view.setPassword(null);
            ajax.put(AjaxResult.DATA_TAG, view);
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
    @PostMapping
    public AjaxResult add(@Validated @RequestBody UserDTO user) {
        User entity = userConvert.toEntity(user);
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
    public AjaxResult edit(@Validated @RequestBody UserDTO user) {
        User entity = userConvert.toEntity(user);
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
    public AjaxResult resetPwd(@RequestBody UserDTO request) {
        User user = userConvert.toEntity(request);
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
    public AjaxResult changeStatus(@RequestBody UserDTO request) {
        User user = userConvert.toEntity(request);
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
        User user = userService.selectUserById(userId);
        List<RoleDTO> roles = roleService.selectRolesByUserId(userId);
        UserVO view = userConvert.toVo(user);
        view.setPassword(null);
        ajax.put("user", view);
        List<RoleDTO> selectableRoles = SecurityUtils.isAdmin(userId) ? roles : roles.stream()
                .filter(r -> !Role.isAdmin(r.getRoleId())).collect(Collectors.toList());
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
    public AjaxResult deptTree(DeptDTO query) {
        return success(deptService.selectDeptTreeList(deptConvert.toEntity(query)));
    }
}
