package com.hk.common.security.web.annotation;

import java.lang.annotation.*;

/**
 * 标记无需 Token 认证即可访问的公开接口。
 *
 * @author hk
 * @date 2026-07-31 17:10:00
 */
@Documented
@Inherited
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface ApiWhitelist {
}
