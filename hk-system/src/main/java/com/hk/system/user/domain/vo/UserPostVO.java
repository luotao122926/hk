package com.hk.system.user.domain.vo;

import com.hk.system.organization.domain.vo.PostVO;

import com.hk.common.core.web.domain.BaseVO;
import com.hk.system.api.user.domain.vo.UserVO;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户和岗位关联 sys_user_post
 *
 * @author hk
 * @date 2026-08-26 15:54:35
 */
@Getter
@Setter
public class UserPostVO extends BaseVO {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 关联用户。
     */
    private UserVO user;

    /**
     * 岗位ID
     */
    private Long postId;

    /**
     * 关联岗位。
     */
    private PostVO post;

}
