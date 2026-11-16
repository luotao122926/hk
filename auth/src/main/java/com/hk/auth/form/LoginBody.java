package com.hk.auth.form;

import lombok.Data;

/**
 * 用户登录请求对象。
 *
 * @author hk
 * @date 2026-08-26 11:00:00
 */
@Data
public class LoginBody {

    /**
     * 用户名。
     */
    private String username;

    /**
     * 用户密码。
     */
    private String password;

    /**
     * 验证码。
     */
    private String code;

    /**
     * 验证码唯一标识。
     */
    private String uuid;

}
