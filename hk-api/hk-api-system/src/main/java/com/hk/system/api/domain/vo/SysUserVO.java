package com.hk.system.api.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * SysUserVO
 */
@Getter
@Setter
public class SysUserVO extends BaseVO {

    private static final long serialVersionUID = 1L;

    private Long userId;

    private Long deptId;

    private String userName;

    /** User category, for example 00 for system administrators. */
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

    private SysDeptVO dept;

    /**
     * 瑙掕壊瀵硅薄
     */
    private List<SysRoleVO> roles;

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
