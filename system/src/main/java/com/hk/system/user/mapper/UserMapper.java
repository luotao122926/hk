package com.hk.system.user.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.system.api.user.domain.dto.UserDTO;
import com.hk.system.api.organization.domain.dto.WorkflowOrganizationQuery;
import com.hk.system.api.user.domain.vo.UserVO;
import com.hk.system.api.organization.domain.vo.WorkflowOrganizationUserVO;
import com.hk.system.user.domain.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户表 数据层
 *
 * @author hk
 */
public interface UserMapper extends BatchMapper<User> {

    /**
     * 按工作流组织规则查询有效用户。
     *
     * @param query 工作流组织目录查询条件
     * @return 有效用户列表
     */
    List<WorkflowOrganizationUserVO> selectWorkflowOrganizationUsers(WorkflowOrganizationQuery query);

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
     * 根据条件分页查询已配用户角色列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    List<User> selectAllocatedList(@Param("user") UserDTO user, @Param("roleId") Long roleId);

    /**
     * 根据条件分页查询未分配用户角色列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    List<User> selectUnallocatedList(@Param("user") UserDTO user, @Param("roleId") Long roleId);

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
     * 修改用户头像
     *
     * @param userId 用户ID
     * @param avatar 头像地址
     * @return 结果
     */
    int updateUserAvatar(@Param("userId") Long userId, @Param("avatar") String avatar);

    /**
     * 修改用户状态
     *
     * @param userId 用户ID
     * @param status 状态
     * @return 结果
     */
    int updateUserStatus(@Param("userId") Long userId, @Param("status") String status);

    /**
     * 修改用户基础资料，不更新密码及密码更新时间。
     *
     * @param user 用户资料
     * @return 更新记录数
     */
    int updateUserInfo(User user);

    /**
     * 更新用户登录信息（IP和登录时间）
     *
     * @param user 用户信息
     * @return 结果
     */
    int updateLoginInfo(User user);

    /**
     * 重置用户密码
     *
     * @param userId   用户ID
     * @param password 密码
     * @return 结果
     */
    int resetUserPwd(@Param("userId") Long userId, @Param("password") String password);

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
     * 校验用户名称是否唯一
     *
     * @param userName 用户名称
     * @return 结果
     */
    User checkUserNameUnique(String userName);

    /**
     * 校验手机号码是否唯一
     *
     * @param phonenumber 手机号码
     * @return 结果
     */
    User checkPhoneUnique(String phonenumber);

    /**
     * 校验email是否唯一
     *
     * @param email 用户邮箱
     * @return 结果
     */
    User checkEmailUnique(String email);
}
