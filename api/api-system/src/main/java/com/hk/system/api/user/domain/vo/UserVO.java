package com.hk.system.api.user.domain.vo;

import com.hk.common.security.auth.model.UserIdentity;
import com.hk.system.api.organization.domain.vo.DeptVO;
import com.hk.system.api.permission.domain.vo.RoleVO;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * 用户信息视图对象。
 *
 * @author hk
 * @date 2026-08-26 11:08:39
 */
@Getter
@Setter
public class UserVO extends BaseVO implements UserIdentity {

    /**
     * 用户标识。
     */
    private Long id;

    /**
     * 部门标识。
     */
    private Long deptId;

    /**
     * 部门名称。
     */
    private String deptName;

    /**
     * 用户账号。
     */
    private String userName;

    /**
     * 用户类型，例如00表示系统管理员。
     */
    private String userType;

    /**
     * 用户昵称。
     */
    private String nickName;

    /**
     * 用户邮箱。
     */
    private String email;

    /**
     * 手机号码。
     */
    private String phonenumber;

    /**
     * 用户性别。
     */
    private String sex;

    /**
     * 用户头像。
     */
    private String avatar;

    /**
     * 用户密码。
     */
    private String password;

    /**
     * 用户状态。
     */
    private String status;

    /**
     * 删除标志。
     */
    private String delFlag;

    /**
     * 最后登录 IP 地址。
     */
    private String loginIp;

    /**
     * 最后登录时间。
     */
    private Date loginDate;

    /**
     * 密码最后更新时间。
     */
    private Date pwdUpdateDate;

    /**
     * 用户所属部门。
     */
    private DeptVO dept;

    /**
     * 用户角色列表。
     */
    private List<RoleVO> roles;

    /**
     * 角色标识集合。
     */
    private Long[] roleIds;

    /**
     * 岗位标识集合。
     */
    private Long[] postIds;

    /**
     * 当前角色标识。
     */
    private Long roleId;

}

