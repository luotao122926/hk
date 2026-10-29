package com.hk.system.api.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.annotation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.web.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * 用户数据传输对象。
 *
 * @author hk
 * @date 2026-08-18 15:20:00
 */
@Getter
@Setter
public class UserDTO extends BaseDTO {

    /**
     * 创建者账号。
     */
    private String createBy;

    /**
     * 创建时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新者账号。
     */
    private String updateBy;

    /**
     * 更新时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 用户标识。
     */
    private Long userId;

    /**
     * 批量查询的用户标识。
     */
    private List<Long> userIds;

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
     * 用户类型。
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
     * 用户头像地址。
     */
    private String avatar;

    /**
     * 用户密码。
     */
    private String password;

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
     * 最后登录时间范围开始值。
     */
    private Date loginDateStart;

    /**
     * 最后登录时间范围结束值。
     */
    private Date loginDateEnd;

    /**
     * 密码最后更新时间。
     */
    private Date pwdUpdateDate;

    /**
     * 密码最后更新时间范围开始值。
     */
    private Date pwdUpdateDateStart;

    /**
     * 密码最后更新时间范围结束值。
     */
    private Date pwdUpdateDateEnd;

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

    /**
     * 获取通用启停状态，空值由业务默认值或必填约束处理。
     *
     * @return 启停状态编码
     */
    @Override
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    public String getStatus() {
        return super.getStatus();
    }
}

