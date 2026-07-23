package com.hk.common.datascope.annotation;

import java.lang.annotation.*;

/**
 * Applies department and user data-scope filtering.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DataScope {

    String userAlias() default "";

    String deptAlias() default "";

    String userField() default "user_id";

    String deptField() default "dept_id";
}
