package com.hk.system.service.impl;

import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BatchServiceImpl;
import com.hk.common.core.utils.SpringUtils;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.utils.bean.BeanValidators;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.api.domain.dto.UserDTO;
import com.hk.system.api.domain.dto.WorkflowOrganizationQuery;
import com.hk.system.api.domain.vo.WorkflowOrganizationUserVO;
import com.hk.system.convert.UserConvert;
import com.hk.system.domain.*;
import com.hk.system.mapper.*;
import com.hk.system.service.IConfigService;
import com.hk.system.service.IDeptService;
import com.hk.system.service.IUserService;
import jakarta.annotation.Resource;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 用户 业务层处理
 *
 * @author hk
 */
@Service
public class UserServiceImpl extends BatchServiceImpl<UserMapper, User> implements IUserService {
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
            case "DEPARTMENT_LEADERS" -> departmentLeaders(query.departmentId(), query.levels());
            case "MANAGERS" -> managers(query.userId(), query.levels(), query.includeDirectManager());
            default -> throw new IllegalArgumentException("不支持的组织目录查询类型: " + query.queryType());
        };
    }

    /**
     * 查询指定用户所在部门链路的负责人。
     *
     * @param userId        基准用户标识
     * @param levels        向上查询层级
     * @param includeDirect 是否包含当前部门负责人
     * @return 部门负责人列表
     */
    private List<WorkflowOrganizationUserVO> managers(String userId, Integer levels, Boolean includeDirect) {
        User user = requireActiveUser(userId);
        Dept department = user.getDeptId() == null ? null : deptService.selectDeptById(user.getDeptId());
        if (department == null) {
            return List.of();
        }
        if (Boolean.FALSE.equals(includeDirect) && department.getParentId() != null) {
            department = deptService.selectDeptById(department.getParentId());
        }
        return collectLeaders(department, normalizeLevels(levels));
    }

    /**
     * 查询指定部门链路的负责人。
     *
     * @param departmentId 部门标识
     * @param levels       向上查询层级
     * @return 部门负责人列表
     */
    private List<WorkflowOrganizationUserVO> departmentLeaders(String departmentId, Integer levels) {
        if (departmentId == null || departmentId.isBlank()) {
            return List.of();
        }
        return collectLeaders(deptService.selectDeptById(Long.valueOf(departmentId)), normalizeLevels(levels));
    }

    /**
     * 沿部门层级收集有效且不重复的负责人。
     *
     * @param start  起始部门
     * @param levels 查询层级
     * @return 部门负责人列表
     */
    private List<WorkflowOrganizationUserVO> collectLeaders(Dept start, int levels) {
        Map<String, WorkflowOrganizationUserVO> result = new LinkedHashMap<>();
        Dept current = start;
        for (int level = 0; level < levels && current != null; level++) {
            if (current.getLeader() != null && !current.getLeader().isBlank()) {
                User leader = userMapper.selectUserByUserName(current.getLeader());
                if (isActive(leader)) {
                    WorkflowOrganizationUserVO view = toWorkflowOrganizationView(leader);
                    result.putIfAbsent(view.getUserId(), view);
                }
            }
            current = current.getParentId() == null || current.getParentId() == 0
                    ? null : deptService.selectDeptById(current.getParentId());
        }
        return new ArrayList<>(result.values());
    }

    /**
     * 查询并校验基准用户处于有效状态。
     *
     * @param userId 用户标识
     * @return 有效用户
     */
    private User requireActiveUser(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("基准用户标识不能为空");
        }
        User user = userMapper.selectUserById(Long.valueOf(userId));
        if (!isActive(user)) {
            throw new IllegalArgumentException("基准用户不存在或已停用");
        }
        return user;
    }

    /**
     * 判断用户是否处于有效状态。
     *
     * @param user 用户信息
     * @return 是否有效
     */
    private static boolean isActive(User user) {
        return user != null && "0".equals(user.getStatus()) && "0".equals(user.getDelFlag());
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
     * 将用户实体转换为工作流组织目录视图。
     *
     * @param user 用户实体
     * @return 工作流组织目录用户视图
     */
    private static WorkflowOrganizationUserVO toWorkflowOrganizationView(User user) {
        WorkflowOrganizationUserVO view = new WorkflowOrganizationUserVO();
        view.setUserId(String.valueOf(user.getUserId()));
        view.setUserName(user.getUserName());
        view.setDisplayName(user.getNickName());
        view.setDepartmentId(user.getDeptId() == null ? null : String.valueOf(user.getDeptId()));
        view.setEmail(user.getEmail());
        view.setPhoneNumber(user.getPhonenumber());
        return view;
    }

    /**
     * 根据条件分页查询用户列表
     *
     * @param query 用户查询条件
     * @return 用户信息集合信息
     */
    @Override
    public List<User> selectUserList(UserDTO query) {
        return userMapper.selectUserList(query);
    }

    /**
     * 根据条件分页查询已分配用户角色列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    @Override
    public List<User> selectAllocatedList(User user, Long roleId) {
        return userMapper.selectAllocatedList(user, roleId);
    }

    /**
     * 根据条件分页查询未分配用户角色列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    @Override
    public List<User> selectUnallocatedList(User user, Long roleId) {
        return userMapper.selectUnallocatedList(user, roleId);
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
     * 校验用户名称是否唯一
     *
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public boolean checkUserNameUnique(User user) {
        Long userId = StringUtils.isNull(user.getUserId()) ? -1L : user.getUserId();
        User info = userMapper.checkUserNameUnique(user.getUserName());
        if (StringUtils.isNotNull(info) && info.getUserId().longValue() != userId.longValue()) {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 校验手机号码是否唯一
     *
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public boolean checkPhoneUnique(User user) {
        Long userId = StringUtils.isNull(user.getUserId()) ? -1L : user.getUserId();
        User info = userMapper.checkPhoneUnique(user.getPhonenumber());
        if (StringUtils.isNotNull(info) && info.getUserId().longValue() != userId.longValue()) {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 校验email是否唯一
     *
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public boolean checkEmailUnique(User user) {
        Long userId = StringUtils.isNull(user.getUserId()) ? -1L : user.getUserId();
        User info = userMapper.checkEmailUnique(user.getEmail());
        if (StringUtils.isNotNull(info) && info.getUserId().longValue() != userId.longValue()) {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 校验用户是否允许操作
     *
     * @param user 用户信息
     */
    @Override
    public void checkUserAllowed(User user) {
        if (StringUtils.isNotNull(user.getUserId()) && user.isAdmin()) {
            throw new ServiceException("不允许操作超级管理员用户");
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
            query.setUserId(userId);
            List<User> users = SpringUtils.getAopProxy(this).selectUserList(query);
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
        user.setUserId(entity.getUserId());
        // 新增用户岗位关联
        insertUserPost(user.getUserId(), user.getPostIds());
        // 新增用户与角色管理
        insertUserRole(user.getUserId(), user.getRoleIds());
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
     * 修改保存用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateUser(UserDTO user) {
        Long userId = user.getUserId();
        // 删除用户与角色关联
        userRoleMapper.deleteUserRoleByUserId(userId);
        // 新增用户与角色管理
        insertUserRole(userId, user.getRoleIds());
        // 删除用户与岗位关联
        userPostMapper.deleteUserPostByUserId(userId);
        // 新增用户与岗位管理
        insertUserPost(userId, user.getPostIds());
        return userMapper.updateById(userConvert.toEntity(user));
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
        return userMapper.updateUserStatus(user.getUserId(), user.getStatus());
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
        return userMapper.resetUserPwd(user.getUserId(), user.getPassword());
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
     * 新增用户角色信息
     *
     * @param user 用户对象
     */
    /**
     * 新增用户岗位信息
     *
     * @param user 用户对象
     */
    public void insertUserPost(Long userId, Long[] posts) {
        if (StringUtils.isNotEmpty(posts)) {
            // 新增用户与岗位管理
            List<UserPost> list = new ArrayList<UserPost>();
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
            List<UserRole> list = new ArrayList<UserRole>();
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
        for (Long userId : userIds) {
            checkUserAllowed(new User(userId));
            checkUserDataScope(userId);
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
        for (User user : userList) {
            try {
                // 验证是否存在这个用户
                User u = userMapper.selectUserByUserName(user.getUserName());
                if (StringUtils.isNull(u)) {
                    BeanValidators.validateWithException(validator, user);
                    deptService.checkDeptDataScope(user.getDeptId());
                    String password = configService.selectConfigByKey("sys.user.initPassword");
                    user.setPassword(SecurityUtils.encryptPassword(password));
                    user.setCreateBy(operName);
                    userMapper.insert(user);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "、账号 " + user.getUserName() + " 导入成功");
                } else if (isUpdateSupport) {
                    BeanValidators.validateWithException(validator, user);
                    checkUserAllowed(u);
                    checkUserDataScope(u.getUserId());
                    deptService.checkDeptDataScope(user.getDeptId());
                    user.setUserId(u.getUserId());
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
