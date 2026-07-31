package com.hk.common.datascope.annotation;

import java.lang.annotation.*;

/**
 * 部门及用户数据权限范围过滤注解。
 *
 * @author hk
 * @date 2026-07-30 15:15:00
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DataScope {

    /**
     * 用户表别名。
     *
     * @return 用户表别名
     */
    String userAlias() default "";

    /**
     * 部门表别名。
     *
     * @return 部门表别名
     */
    String deptAlias() default "";

    /**
     * 用户标识字段名称。
     *
     * @return 用户标识字段名称
     */
    String userField() default "user_id";

    /**
     * 部门标识字段名称。
     *
     * @return 部门标识字段名称
     */
    String deptField() default "dept_id";
}
