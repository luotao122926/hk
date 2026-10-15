package com.hk.common.security.permission;

import com.hk.common.core.exception.ServiceException;
import com.hk.common.security.utils.SecurityUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;

/**
 * 数据权限启用标记切面。
 *
 * @author hk
 * @date 2026-10-14 13:30:00
 */
@Aspect
public class DataPermissionAspect {

    /**
     * 匹配带有数据权限注解的方法。
     */
    @Pointcut("@annotation(com.hk.common.security.permission.DataPermission)")
    public void dataPermissionPointcut() {
    }

    /**
     * 为当前接口启用数据权限，并在请求结束后清理。
     *
     * @param joinPoint 连接点
     * @return 接口返回值
     * @throws Throwable 接口执行异常
     */
    @Around("dataPermissionPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        if (SecurityUtils.getLoginUser() == null || SecurityUtils.getLoginUser().getDataPermission() == null) {
            throw new ServiceException("数据权限登录信息缺失，请重新登录");
        }
        DataPermissionContext.push();
        try {
            return joinPoint.proceed();
        } finally {
            DataPermissionContext.pop();
        }
    }
}
