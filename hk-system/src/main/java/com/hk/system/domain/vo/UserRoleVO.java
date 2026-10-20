package com.hk.system.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import com.hk.system.api.domain.vo.RoleVO;
import com.hk.system.api.domain.vo.UserVO;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户和角色关联 sys_user_role
 *
 * @author hk
 * @date 2026-08-26 15:54:35
 */
@Getter
@Setter
public class UserRoleVO extends BaseVO {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 关联用户。
     */
    private UserVO user;

    /**
     * 角色ID
     */
    private Long roleId;

    /**
     * 关联角色。
     */
    private RoleVO role;

}
