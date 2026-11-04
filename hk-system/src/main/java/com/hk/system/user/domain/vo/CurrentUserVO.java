package com.hk.system.user.domain.vo;

import com.hk.system.user.domain.User;
import lombok.Getter;
import lombok.Setter;

/**
 * 当前登录用户的前端会话信息。
 *
 * @author hk
 * @date 2026-08-06 00:00:00
 */
@Getter
@Setter
public class CurrentUserVO {

    /**
     * 用户标识。
     */
    private Long id;

    /**
     * 用户账号。
     */
    private String userName;

    /**
     * 用户昵称。
     */
    private String nickName;

    /**
     * 用户头像地址。
     */
    private String avatar;

    /**
     * 用户类型。
     */
    private String userType;

    /**
     * 将数据库用户转换为前端会话信息。
     *
     * @param user 数据库用户
     * @return 当前登录用户的前端会话信息
     */
    public static CurrentUserVO from(User user) {
        CurrentUserVO currentUser = new CurrentUserVO();
        currentUser.setId(user.getId());
        currentUser.setUserName(user.getUserName());
        currentUser.setNickName(user.getNickName());
        currentUser.setAvatar(user.getAvatar());
        currentUser.setUserType(user.getUserType());
        return currentUser;
    }
}
