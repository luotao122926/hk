package com.hk.common.security.annotation;

import java.lang.annotation.*;

/**
 * Marks an API as public and exempt from token authentication.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface ApiWhitelist {
}
