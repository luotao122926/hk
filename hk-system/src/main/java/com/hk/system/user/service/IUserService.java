package com.hk.system.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.common.core.exception.ServiceException;
import com.hk.system.api.user.domain.dto.UserDTO;
import com.hk.system.api.organization.domain.dto.WorkflowOrganizationQuery;
import com.hk.system.api.user.domain.vo.UserVO;
import com.hk.system.api.organization.domain.vo.WorkflowOrganizationUserVO;
import com.hk.system.user.domain.User;

import java.util.List;

/**
 * 用户 业务层
 *
 * @author hk
 */
public interface IUserService extends IService<User> {

    /**
     * 解析工作流核心审批规则需要的有效用户。
     *
     * @param query 工作流组织目录查询条件
     * @return 有效用户列表
     */
    List<WorkflowOrganizationUserVO> resolveWorkflowOrganization(WorkflowOrganizationQuery query);

    /**
     * 根据条件分页查询用户列表
     *
     * @param query 用户查询条件
     * @return 用户信息集合信息
     */
    List<UserVO> selectUserList(UserDTO query);

    /**
     * 查询用户详情及所属部门展示信息。
     *
     * @param userId 用户标识
     * @return 用户详情，不存在时返回空
     */
    UserVO selectUserDetailById(Long userId);

    /**
     * 根据条件分页查询已分配用户角色列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    List<User> selectAllocatedList(UserDTO user, Long roleId);

    /**
     * 根据条件分页查询未分配用户角色列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    List<User> selectUnallocatedList(UserDTO user, Long roleId);

    /**
     * 通过用户名查询用户
     *
     * @param userName 用户名
     * @return 用户对象信息
     */
    User selectUserByUserName(String userName);

    /**
     * 通过用户ID查询用户
     *
     * @param userId 用户ID
     * @return 用户对象信息
     */
    User selectUserById(Long userId);

    /**
     * 根据用户ID查询用户所属角色组
     *
     * @param userName 用户名
     * @return 结果
     */
    String selectUserRoleGroup(String userName);

    /**
     * 根据用户ID查询用户所属岗位组
     *
     * @param userName 用户名
     * @return 结果
     */
    String selectUserPostGroup(String userName);

    /**
     * 仅根据登录账号校验唯一性，不排除当前记录。
     *
     * @param userName 登录账号
     * @return 未存在相同唯一字段组合时返回 true
     */
    boolean checkUserNameUnique(String userName);

    /**
     * 仅根据手机号码校验唯一性，不排除当前记录。
     *
     * @param phonenumber 手机号码
     * @return 未存在相同唯一字段组合时返回 true
     */
    boolean checkPhoneUnique(String phonenumber);

    /**
     * 仅根据邮箱校验唯一性，不排除当前记录。
     *
     * @param email 邮箱
     * @return 未存在相同唯一字段组合时返回 true
     */
    boolean checkEmailUnique(String email);

    /**
     * 校验用户是否允许操作，超级管理员账号仅允许超级管理员修改。
     *
     * @param user 用户信息
     * @throws ServiceException 非超级管理员尝试修改超级管理员账号时抛出
     */
    void checkUserAllowed(User user);

    /**
     * 校验用户是否有数据权限
     *
     * @param userId 用户id
     */
    void checkUserDataScope(Long userId);

    /**
     * 新增用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    int insertUser(UserDTO user);

    int batchInsert(List<User> list);

    /**
     * 注册用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    boolean registerUser(User user);

    /**
     * 修改用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    int updateUser(UserDTO user);

    /**
     * 用户授权角色
     *
     * @param userId  用户ID
     * @param roleIds 角色组
     */
    void insertUserAuth(Long userId, Long[] roleIds);

    /**
     * 修改用户状态
     *
     * @param user 用户信息
     * @return 结果
     */
    int updateUserStatus(User user);

    /**
     * 修改用户基本信息
     *
     * @param user 用户信息
     * @return 结果
     */
    boolean updateUserProfile(User user);

    /**
     * 修改用户头像
     *
     * @param userId 用户ID
     * @param avatar 头像地址
     * @return 结果
     */
    boolean updateUserAvatar(Long userId, String avatar);

    /**
     * 更新用户登录信息（IP和登录时间）
     *
     * @param user 用户信息
     * @return 结果
     */
    boolean updateLoginInfo(User user);

    /**
     * 重置用户密码
     *
     * @param user 用户信息
     * @return 结果
     */
    int resetPwd(User user);

    /**
     * 重置用户密码
     *
     * @param userId   用户ID
     * @param password 密码
     * @return 结果
     */
    int resetUserPwd(Long userId, String password);

    /**
     * 通过用户ID删除用户
     *
     * @param userId 用户ID
     * @return 结果
     */
    int deleteUserById(Long userId);

    /**
     * 批量删除用户信息
     *
     * @param userIds 需要删除的用户ID
     * @return 结果
     */
    int deleteUserByIds(Long[] userIds);

    /**
     * 导入用户数据
     *
     * @param userList        用户数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName        操作用户
     * @return 结果
     */
    String importUser(List<User> userList, Boolean isUpdateSupport, String operName);
}
