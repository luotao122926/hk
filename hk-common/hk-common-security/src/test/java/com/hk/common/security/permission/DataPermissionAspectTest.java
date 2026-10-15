package com.hk.common.security.permission;

import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.core.context.SecurityContextHolder;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.model.DataScopePermission;
import com.hk.system.api.model.LoginUser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 无参数据权限注解的切面行为校验。
 *
 * @author hk
 * @date 2026-10-14 17:00:00
 */
class DataPermissionAspectTest {

    /**
     * 测试代理。
     */
    private GuardedQueries queries;

    /**
     * 初始化可信登录态与数据权限切面。
     */
    @BeforeEach
    void setUp() {
        LoginUser user = new LoginUser();
        user.setUserid(1L);
        DataScopePermission snapshot = new DataScopePermission();
        snapshot.setUserId(1L);
        user.setDataPermission(snapshot);
        SecurityContextHolder.set(SecurityConstants.LOGIN_USER, user);
        AspectJProxyFactory factory = new AspectJProxyFactory(new GuardedQueries());
        factory.addAspect(new DataPermissionAspect());
        queries = factory.getProxy();
    }

    /**
     * 清理每个测试的线程权限状态。
     */
    @AfterEach
    void tearDown() {
        while (DataPermissionContext.isActive()) {
            DataPermissionContext.pop();
        }
        SecurityContextHolder.remove();
    }

    /**
     * 验证标记接口进入切面并在成功后恢复线程上下文。
     */
    @Test
    void appliesMarkerWithoutResourceValue() {
        assertEquals("filtered", queries.filtered());
        assertFalse(DataPermissionContext.isActive());
    }

    /**
     * 验证没有命中受保护查询时正常返回，不使用一次性过滤标记。
     */
    @Test
    void allowsMarkedMethodWithoutResourceQuery() {
        assertEquals("unfiltered", queries.unfiltered());
        assertFalse(DataPermissionContext.isActive());
        assertEquals("plain", queries.plain());
    }

    /**
     * 验证异常及登录态缺失时均不会遗留线程启用状态。
     */
    @Test
    void clearsContextAfterFailureAndRejectsMissingLogin() {
        assertThrows(ServiceException.class, () -> queries.failed());
        assertFalse(DataPermissionContext.isActive());
        SecurityContextHolder.remove();
        assertThrows(ServiceException.class, () -> queries.filtered());
        assertFalse(DataPermissionContext.isActive());
    }

    /**
     * 测试带标记与不带标记的查询入口。
     *
     * @author hk
     * @date 2026-10-14 17:00:00
     */
    static class GuardedQueries {

        /**
         * 模拟已被 SQL 拦截器过滤的查询。
         *
         * @return 查询结果
         */
        @DataPermission
        public String filtered() {
            assertTrue(DataPermissionContext.isActive());
            return "filtered";
        }

        /**
         * 模拟未命中受保护资源的查询。
         *
         * @return 查询结果
         */
        @DataPermission
        public String unfiltered() {
            return "unfiltered";
        }

        /**
         * 模拟受保护调用在启用范围内抛出异常。
         *
         * @return 查询结果
         */
        @DataPermission
        public String failed() {
            throw new ServiceException("查询失败");
        }

        /**
         * 模拟未启用数据权限的查询。
         *
         * @return 查询结果
         */
        public String plain() {
            return "plain";
        }
    }
}
