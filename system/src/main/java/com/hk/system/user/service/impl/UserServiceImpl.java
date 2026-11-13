package com.hk.system.user.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.core.utils.SpringUtils;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.validation.BeanValidators;
import com.hk.common.datasource.utils.BatchQueryUtils;
import com.hk.common.security.auth.utils.SecurityUtils;
import com.hk.system.api.user.domain.dto.UserDTO;
import com.hk.system.api.organization.domain.dto.WorkflowOrganizationQuery;
import com.hk.system.api.user.domain.vo.UserVO;
import com.hk.system.api.organization.domain.vo.WorkflowOrganizationUserVO;
import com.hk.system.user.convert.UserConvert;
import com.hk.system.organization.domain.Dept;
import com.hk.system.organization.domain.Post;
import com.hk.system.permission.domain.Role;
import com.hk.system.user.domain.User;
import com.hk.system.user.domain.UserPost;
import com.hk.system.user.domain.UserRole;
import com.hk.system.organization.mapper.PostMapper;
import com.hk.system.permission.mapper.RoleMapper;
import com.hk.system.user.mapper.UserMapper;
import com.hk.system.user.mapper.UserPostMapper;
import com.hk.system.user.mapper.UserRoleMapper;
import com.hk.system.configuration.service.IConfigService;
import com.hk.system.organization.service.IDeptService;
import com.hk.system.user.service.IUserService;
import jakarta.annotation.Resource;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * 用户 业务层处理
 *
 * @author hk
 */
@Service
public class UserServiceImpl extends BaseServiceImpl<UserMapper, User, UserVO> implements IUserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);
    @Resource
    protected Validator validator;
    @Resource
    private UserMapper userMapper;

    @Resource
    private RoleMapper roleMapper;

    @Resource
    private PostMapper postMapper;

    @Resource
    private UserRoleMapper userRoleMapper;

    @Resource
    private UserPostMapper userPostMapper;

    @Resource
    private UserConvert userConvert;

    @Resource
    private IConfigService configService;

    @Resource
    private IDeptService deptService;

    /**
     * 判断用户是否处于有效状态。
     *
     * @param user 用户信息
     * @return 是否有效
     */
    private static boolean isActive(User user) {
        return user != null && CommonStatus.ENABLED.getCode().equals(user.getStatus()) && "0".equals(user.getDelFlag());
    }

    /**
     * 将查询层级限制在工作流规则允许的范围内。
     *
     * @param levels 原始查询层级
     * @return 规范化后的查询层级
     */
    private static int normalizeLevels(Integer levels) {
        return levels == null ? 1 : Math.max(1, Math.min(levels, 20));
    }

    /**
     * 解析工作流核心审批规则需要的有效用户。
     *
     * @param query 工作流组织目录查询条件
     * @return 有效用户列表
     */
    @Override
    public List<WorkflowOrganizationUserVO> resolveWorkflowOrganization(WorkflowOrganizationQuery query) {
        if (query == null || query.queryType() == null) {
            throw new IllegalArgumentException("组织目录查询类型不能为空");
        }
        return switch (query.queryType()) {
            case "USERS", "ROLE_USERS", "POST_USERS", "DEPARTMENT_USERS" ->
                    userMapper.selectWorkflowOrganizationUsers(query);
            case "DEPARTMENT_LEADERS" -> {
                if (query.departmentId() == null || query.departmentId().isBlank()) {
                    yield List.of();
                }
                yield collectLeaders(deptService.selectDeptById(Long.valueOf(query.departmentId())), normalizeLevels(query.levels()));
            }
            case "MANAGERS" -> {
                if (query.userId() == null || query.userId().isBlank()) {
                    throw new IllegalArgumentException("基准用户标识不能为空");
                }
                User user = userMapper.selectUserById(Long.valueOf(query.userId()));
                if (!isActive(user)) {
                    throw new IllegalArgumentException("基准用户不存在或已停用");
                }
                Dept department = user.getDeptId() == null ? null : deptService.selectDeptById(user.getDeptId());
                if (department == null) {
                    yield List.of();
                }
                if (Boolean.FALSE.equals(query.includeDirectManager()) && department.getParentId() != null) {
                    department = deptService.selectDeptById(department.getParentId());
                }
                yield collectLeaders(department, normalizeLevels(query.levels()));
            }
            default -> throw new IllegalArgumentException("不支持的组织目录查询类型: " + query.queryType());
        };
    }

    /**
     * 沿部门层级收集有效且不重复的负责人。
     *
     * @param start  起始部门
     * @param levels 查询层级
     * @return 部门负责人列表
     */
    private List<WorkflowOrganizationUserVO> collectLeaders(Dept start, int levels) {
        if (start == null) {
            return List.of();
        }
        List<Long> ancestorIds = StringUtils.isBlank(start.getAncestors()) ? List.of()
                : Arrays.stream(start.getAncestors().split(",")).map(Long::valueOf)
                        .filter(id -> id != 0).toList();
        ancestorIds = ancestorIds.subList(Math.max(0, ancestorIds.size() - levels + 1), ancestorIds.size());
        Map<Long, Dept> departments = new HashMap<>();
        BatchQueryUtils.query(ancestorIds, batch -> deptService.list(
                        Wrappers.<Dept>lambdaQuery().in(Dept::getId, batch)))
                .forEach(dept -> departments.put(dept.getId(), dept));
        List<Dept> hierarchy = new ArrayList<>();
        Dept current = start;
        for (int level = 0; level < levels && current != null; level++) {
            hierarchy.add(current);
            current = departments.get(current.getParentId());
        }
        List<String> leaderNames = hierarchy.stream().map(Dept::getLeader)
                .filter(StringUtils::isNotBlank).distinct().toList();
        Map<String, User> leaders = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        BatchQueryUtils.query(leaderNames, batch -> userMapper.selectList(Wrappers.<User>lambdaQuery()
                        .in(User::getUserName, batch).eq(User::getDelFlag, "0")))
                .forEach(user -> leaders.put(user.getUserName(), user));
        Map<String, WorkflowOrganizationUserVO> result = new LinkedHashMap<>();
        for (Dept department : hierarchy) {
            if (StringUtils.isNotBlank(department.getLeader())) {
                User leader = leaders.get(department.getLeader());
                if (isActive(leader)) {
                    WorkflowOrganizationUserVO view = new WorkflowOrganizationUserVO();
                    view.setUserId(String.valueOf(leader.getId()));
                    view.setUserName(leader.getUserName());
                    view.setDisplayName(leader.getNickName());
                    view.setDepartmentId(leader.getDeptId() == null ? null : String.valueOf(leader.getDeptId()));
                    view.setEmail(leader.getEmail());
                    view.setPhoneNumber(leader.getPhonenumber());
                    result.putIfAbsent(view.getUserId(), view);
                }
            }
        }
        return new ArrayList<>(result.values());
    }

    /**
     * 批量取得当前用户有权访问的用户标识，保留原列表查询的数据权限过滤。
     *
     * @param userIds 待校验的用户标识
     * @return 可访问的用户标识
     */
    private Set<Long> selectAccessibleUserIds(Collection<Long> userIds) {
        if (SecurityUtils.isAdmin()) {
            return new HashSet<>(userIds);
        }
        List<UserVO> users = BatchQueryUtils.query(userIds, batch -> {
            UserDTO query = new UserDTO();
            query.setUserIds(batch);
            return selectUserList(query);
        });
        return users.stream().map(UserVO::getId).collect(Collectors.toSet());
    }

    /**
     * 根据条件分页查询用户列表
     *
     * @param query 用户查询条件
     * @return 用户信息集合信息
     */
    @Override
    public List<UserVO> selectUserList(UserDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectUserList", () -> userMapper.selectUserList(query));
    }

    /**
     * 查询包含部门展示信息的用户详情，数据访问权限由调用入口校验。
     *
     * @param userId 用户标识
     * @return 用户详情，不存在时返回空
     */
    @Override
    public UserVO selectUserDetailById(Long userId) {
        return userMapper.selectUserDetailById(userId);
    }

    /**
     * 根据条件分页查询已分配用户角色列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    @Override
    public List<User> selectAllocatedList(UserDTO user, Long roleId) {
        return queryWithDataPermission(user != null && user.isSkipDataPermission(), "selectAllocatedList",
                () -> userMapper.selectAllocatedList(user, roleId));
    }

    /**
     * 根据条件分页查询未分配用户角色列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    @Override
    public List<User> selectUnallocatedList(UserDTO user, Long roleId) {
        return queryWithDataPermission(user != null && user.isSkipDataPermission(), "selectUnallocatedList",
                () -> userMapper.selectUnallocatedList(user, roleId));
    }

    /**
     * 通过用户名查询用户
     *
     * @param userName 用户名
     * @return 用户对象信息
     */
    @Override
    public User selectUserByUserName(String userName) {
        return userMapper.selectUserByUserName(userName);
    }

    /**
     * 通过用户ID查询用户
     *
     * @param userId 用户ID
     * @return 用户对象信息
     */
    @Override
    public User selectUserById(Long userId) {
        return userMapper.selectUserById(userId);
    }

    /**
     * 查询用户所属角色组
     *
     * @param userName 用户名
     * @return 结果
     */
    @Override
    public String selectUserRoleGroup(String userName) {
        List<Role> list = roleMapper.selectRolesByUserName(userName);
        if (CollectionUtils.isEmpty(list)) {
            return StringUtils.EMPTY;
        }
        return list.stream().map(Role::getRoleName).collect(Collectors.joining(","));
    }

    /**
     * 查询用户所属岗位组
     *
     * @param userName 用户名
     * @return 结果
     */
    @Override
    public String selectUserPostGroup(String userName) {
        List<Post> list = postMapper.selectPostsByUserName(userName);
        if (CollectionUtils.isEmpty(list)) {
            return StringUtils.EMPTY;
        }
        return list.stream().map(Post::getPostName).collect(Collectors.joining(","));
    }

    /**
     * 仅根据登录账号校验唯一性，不排除当前记录。
     *
     * @param userName 登录账号
     * @return 未存在相同唯一字段组合时返回 true
     */
    @Override
    public boolean checkUserNameUnique(String userName) {
        return userMapper.checkUserNameUnique(userName) == null;
    }

    /**
     * 仅根据手机号码校验唯一性，不排除当前记录。
     *
     * @param phonenumber 手机号码
     * @return 未存在相同唯一字段组合时返回 true
     */
    @Override
    public boolean checkPhoneUnique(String phonenumber) {
        return userMapper.checkPhoneUnique(phonenumber) == null;
    }

    /**
     * 仅根据邮箱校验唯一性，不排除当前记录。
     *
     * @param email 邮箱
     * @return 未存在相同唯一字段组合时返回 true
     */
    @Override
    public boolean checkEmailUnique(String email) {
        return userMapper.checkEmailUnique(email) == null;
    }

    /**
     * 校验用户是否允许操作，超级管理员账号仅允许超级管理员修改。
     *
     * @param user 用户信息
     * @throws ServiceException 非超级管理员尝试修改超级管理员账号时抛出
     */
    @Override
    public void checkUserAllowed(User user) {
        if (StringUtils.isNotNull(user.getId()) && user.isAdmin() && !SecurityUtils.isAdmin()) {
            throw new ServiceException("仅超级管理员可以修改超级管理员账号");
        }
    }

    /**
     * 校验用户是否有数据权限
     *
     * @param userId 用户id
     */
    @Override
    public void checkUserDataScope(Long userId) {
        if (!SecurityUtils.isAdmin()) {
            UserDTO query = new UserDTO();
            query.setId(userId);
            List<UserVO> users = SpringUtils.getAopProxy(this).selectUserList(query);
            if (StringUtils.isEmpty(users)) {
                throw new ServiceException("没有权限访问用户数据！");
            }
        }
    }

    /**
     * 新增保存用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertUser(UserDTO user) {
        User entity = userConvert.toEntity(user);
        // 新增用户信息
        int rows = userMapper.insert(entity);
        user.setId(entity.getId());
        // 新增用户岗位关联
        insertUserPost(user.getId(), user.getPostIds());
        // 新增用户与角色管理
        insertUserRole(user.getId(), user.getRoleIds());
        return rows;
    }

    @Override
    public int batchInsert(List<User> list) {
        return list == null || list.isEmpty() ? 0 : userMapper.batchInsert(list);
    }

    /**
     * 注册用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public boolean registerUser(User user) {
        return userMapper.insert(user) > 0;
    }

    /**
     * 修改保存用户基础资料，密码仅通过专用密码接口更新。
     *
     * @param user 用户信息
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateUser(UserDTO user) {
        Long userId = user.getId();
        // 删除用户与角色关联
        userRoleMapper.deleteUserRoleByUserId(userId);
        // 新增用户与角色管理
        insertUserRole(userId, user.getRoleIds());
        // 删除用户与岗位关联
        userPostMapper.deleteUserPostByUserId(userId);
        // 新增用户与岗位管理
        insertUserPost(userId, user.getPostIds());
        User entity = userConvert.toEntity(user);
        return userMapper.updateUserInfo(entity);
    }

    /**
     * 用户授权角色
     *
     * @param userId  用户ID
     * @param roleIds 角色组
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insertUserAuth(Long userId, Long[] roleIds) {
        checkUserAllowed(new User(userId));
        userRoleMapper.deleteUserRoleByUserId(userId);
        insertUserRole(userId, roleIds);
    }

    /**
     * 修改用户状态
     *
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public int updateUserStatus(User user) {
        return userMapper.updateUserStatus(user.getId(), user.getStatus());
    }

    /**
     * 修改用户基本信息
     *
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public boolean updateUserProfile(User user) {
        return userMapper.updateById(user) > 0;
    }

    /**
     * 修改用户头像
     *
     * @param userId 用户ID
     * @param avatar 头像地址
     * @return 结果
     */
    @Override
    public boolean updateUserAvatar(Long userId, String avatar) {
        return userMapper.updateUserAvatar(userId, avatar) > 0;
    }

    /**
     * 更新用户登录信息（IP和登录时间）
     *
     * @param user 用户信息
     * @return 结果
     */
    public boolean updateLoginInfo(User user) {
        return userMapper.updateLoginInfo(user) > 0;
    }

    /**
     * 重置用户密码
     *
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public int resetPwd(User user) {
        return userMapper.resetUserPwd(user.getId(), user.getPassword());
    }

    /**
     * 重置用户密码
     *
     * @param userId   用户ID
     * @param password 密码
     * @return 结果
     */
    @Override
    public int resetUserPwd(Long userId, String password) {
        return userMapper.resetUserPwd(userId, password);
    }

    /**
     * 新增用户岗位信息
     *
     * @param userId 用户标识
     * @param posts  岗位标识数组
     */
    public void insertUserPost(Long userId, Long[] posts) {
        if (StringUtils.isNotEmpty(posts)) {
            // 新增用户与岗位管理
            List<UserPost> list = new ArrayList<>();
            for (Long postId : posts) {
                UserPost up = new UserPost();
                up.setUserId(userId);
                up.setPostId(postId);
                list.add(up);
            }
            userPostMapper.batchUserPost(list);
        }
    }

    /**
     * 新增用户角色信息
     *
     * @param userId  用户ID
     * @param roleIds 角色组
     */
    public void insertUserRole(Long userId, Long[] roleIds) {
        if (StringUtils.isNotEmpty(roleIds)) {
            // 新增用户与角色管理
            List<UserRole> list = new ArrayList<>();
            for (Long roleId : roleIds) {
                UserRole ur = new UserRole();
                ur.setUserId(userId);
                ur.setRoleId(roleId);
                list.add(ur);
            }
            userRoleMapper.batchUserRole(list);
        }
    }

    /**
     * 通过用户ID删除用户
     *
     * @param userId 用户ID
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteUserById(Long userId) {
        // 删除用户与角色关联
        userRoleMapper.deleteUserRoleByUserId(userId);
        // 删除用户与岗位表
        userPostMapper.deleteUserPostByUserId(userId);
        return userMapper.deleteUserById(userId);
    }

    /**
     * 批量删除用户信息
     *
     * @param userIds 需要删除的用户ID
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteUserByIds(Long[] userIds) {
        Set<Long> accessibleIds = selectAccessibleUserIds(Arrays.asList(userIds));
        for (Long userId : userIds) {
            checkUserAllowed(new User(userId));
            if (!accessibleIds.contains(userId)) {
                throw new ServiceException("没有权限访问用户数据！");
            }
        }
        // 删除用户与角色关联
        userRoleMapper.deleteUserRole(userIds);
        // 删除用户与岗位关联
        userPostMapper.deleteUserPost(userIds);
        return userMapper.deleteUserByIds(userIds);
    }

    /**
     * 导入用户数据
     *
     * @param userList        用户数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName        操作用户
     * @return 结果
     */
    @Override
    public String importUser(List<User> userList, Boolean isUpdateSupport, String operName) {
        if (StringUtils.isNull(userList) || userList.size() == 0) {
            throw new ServiceException("导入用户数据不能为空！");
        }
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        List<String> userNames = userList.stream().map(User::getUserName)
                .filter(StringUtils::isNotBlank).distinct().toList();
        Map<String, User> existingUsers = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        BatchQueryUtils.query(userNames, batch -> userMapper.selectList(Wrappers.<User>lambdaQuery()
                        .in(User::getUserName, batch).eq(User::getDelFlag, "0")))
                .forEach(user -> existingUsers.put(user.getUserName(), user));
        Set<Long> accessibleUserIds = Boolean.TRUE.equals(isUpdateSupport)
                ? selectAccessibleUserIds(existingUsers.values().stream().map(User::getId).toList())
                : Set.of();
        List<Long> deptIds = userList.stream().map(User::getDeptId).filter(Objects::nonNull).distinct().toList();
        Set<Long> accessibleDeptIds = SecurityUtils.isAdmin() ? new HashSet<>(deptIds)
                : BatchQueryUtils.query(deptIds, batch -> deptService.list(Wrappers.<Dept>lambdaQuery()
                                .in(Dept::getId, batch).eq(Dept::getDelFlag, "0")))
                        .stream().map(Dept::getId).collect(Collectors.toSet());
        String password = userList.stream().anyMatch(user -> user.getUserName() == null
                || !existingUsers.containsKey(user.getUserName()))
                ? configService.selectConfigByKey("sys.user.initPassword") : null;
        Set<String> importedNames = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (User user : userList) {
            try {
                if (StringUtils.isNotBlank(user.getUserName()) && !importedNames.add(user.getUserName())) {
                    throw new ServiceException("导入数据中账号重复");
                }
                User u = user.getUserName() == null ? null : existingUsers.get(user.getUserName());
                if (StringUtils.isNull(u)) {
                    BeanValidators.validateWithException(validator, user);
                    if (user.getDeptId() != null && !accessibleDeptIds.contains(user.getDeptId())) {
                        throw new ServiceException("没有权限访问部门数据！");
                    }
                    user.setPassword(SecurityUtils.encryptPassword(password));
                    user.setCreateBy(operName);
                    userMapper.insert(user);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "、账号 " + user.getUserName() + " 导入成功");
                } else if (isUpdateSupport) {
                    BeanValidators.validateWithException(validator, user);
                    checkUserAllowed(u);
                    if (!accessibleUserIds.contains(u.getId())) {
                        throw new ServiceException("没有权限访问用户数据！");
                    }
                    if (user.getDeptId() != null && !accessibleDeptIds.contains(user.getDeptId())) {
                        throw new ServiceException("没有权限访问部门数据！");
                    }
                    user.setId(u.getId());
                    user.setDeptId(u.getDeptId());
                    user.setUpdateBy(operName);
                    userMapper.updateById(user);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "、账号 " + user.getUserName() + " 更新成功");
                } else {
                    failureNum++;
                    failureMsg.append("<br/>" + failureNum + "、账号 " + user.getUserName() + " 已存在");
                }
            } catch (Exception e) {
                failureNum++;
                String msg = "<br/>" + failureNum + "、账号 " + user.getUserName() + " 导入失败：";
                failureMsg.append(msg + e.getMessage());
                log.error(msg, e);
            }
        }
        if (failureNum > 0) {
            failureMsg.insert(0, "很抱歉，导入失败！共 " + failureNum + " 条数据格式不正确，错误如下：");
            throw new ServiceException(failureMsg.toString());
        } else {
            successMsg.insert(0, "恭喜您，数据已全部导入成功！共 " + successNum + " 条，数据如下：");
        }
        return successMsg.toString();
    }


}
