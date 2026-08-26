package com.hk.system.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import com.hk.system.api.domain.vo.UserVO;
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
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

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
