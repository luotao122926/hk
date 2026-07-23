package com.hk.system.api.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseDTO;
import com.hk.system.api.domain.SysDept;
import com.hk.system.api.domain.SysRole;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * SysUserDTO
 */
@Getter
@Setter
public class SysUserDTO extends BaseDTO {
    private static final long serialVersionUID = 1L;

    private String createBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    private String updateBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    private String remark;

    private Long userId;

    private Long deptId;

    private String userName;

    /** User category. */
    private String userType;

    private String nickName;

    private String email;

    private String phonenumber;

    private String sex;

    /**
     * 鐢ㄦ埛澶村儚
     */
    private String avatar;

    /**
     * 瀵嗙爜
     */
    private String password;

    private String status;

    /**
     * 鍒犻櫎鏍囧織
     */
    private String delFlag;

    private String loginIp;

    private Date loginDate;

    /**
     * 瀵嗙爜鏈€鍚庢洿鏂版椂闂?
     */
    private Date pwdUpdateDate;

    private SysDept dept;

    /**
     * 瑙掕壊瀵硅薄
     */
    private List<SysRole> roles;

    /**
     * 瑙掕壊缁?
     */
    private Long[] roleIds;

    /**
     * 宀椾綅缁?
     */
    private Long[] postIds;

    /**
     * 瑙掕壊ID
     */
    private Long roleId;
}
