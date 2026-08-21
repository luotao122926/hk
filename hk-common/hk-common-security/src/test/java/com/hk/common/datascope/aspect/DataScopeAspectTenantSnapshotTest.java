package com.hk.common.datascope.aspect;

import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.core.context.SecurityContextHolder;
import com.hk.common.core.model.DataScopeSnapshot;
import com.hk.common.core.web.domain.BaseEntity;
import com.hk.common.datascope.annotation.DataScope;
import com.hk.system.api.model.LoginUser;
import org.aspectj.lang.JoinPoint;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.LinkedHashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 登录用户数据权限快照应用测试。
 *
 * @author hk
 * @date 2026-08-13 10:35:00
 */
class DataScopeAspectTenantSnapshotTest {

    /**
     * 测试完成后清理登录用户上下文。
     */
    @AfterEach
    void clearContext() {
        SecurityContextHolder.remove();
    }

    /**
     * 验证部门和本人权限会合并成业务库过滤条件。
     *
     * @throws Throwable 权限切面或测试注解读取失败时抛出
     */
    @Test
    void shouldApplyResolvedDepartmentAndSelfScope() throws Throwable {
        DataScopeSnapshot snapshot = new DataScopeSnapshot();
        snapshot.setUserId(8L);
        snapshot.setSelfData(true);
        snapshot.setDeptIds(new LinkedHashSet<>(java.util.List.of(10L, 11L)));
        setLoginUser(snapshot);
        BaseEntity entity = new BaseEntity();
        JoinPoint joinPoint = mock(JoinPoint.class);
        when(joinPoint.getArgs()).thenReturn(new Object[]{entity});

        new DataScopeAspect().doBefore(joinPoint, dataScope());

        assertEquals(" AND (b.dept_id IN (10,11) OR b.create_user_id = 8)",
                entity.getParams().get(DataScopeAspect.DATA_SCOPE));
    }

    /**
     * 验证空数据权限快照会强制拒绝全部业务数据。
     *
     * @throws Throwable 权限切面或测试注解读取失败时抛出
     */
    @Test
    void shouldDenyWhenSnapshotContainsNoScope() throws Throwable {
        setLoginUser(new DataScopeSnapshot());
        BaseEntity entity = new BaseEntity();
        JoinPoint joinPoint = mock(JoinPoint.class);
        when(joinPoint.getArgs()).thenReturn(new Object[]{entity});

        new DataScopeAspect().doBefore(joinPoint, dataScope());

        assertEquals(" AND 1 = 0", entity.getParams().get(DataScopeAspect.DATA_SCOPE));
    }

    /**
     * 验证没有租户上下文时会使用登录态数据权限快照。
     *
     * @throws Throwable 权限切面或测试注解读取失败时抛出
     */
    @Test
    void shouldApplyLoginUserSnapshotWhenTenantContextMissing() throws Throwable {
        DataScopeSnapshot snapshot = new DataScopeSnapshot();
        snapshot.setDeptIds(new LinkedHashSet<>(java.util.List.of(20L)));
        setLoginUser(snapshot);
        BaseEntity entity = new BaseEntity();
        JoinPoint joinPoint = mock(JoinPoint.class);
        when(joinPoint.getArgs()).thenReturn(new Object[]{entity});

        new DataScopeAspect().doBefore(joinPoint, dataScope());

        assertEquals(" AND (b.dept_id IN (20))", entity.getParams().get(DataScopeAspect.DATA_SCOPE));
    }

    /**
     * 设置测试所需的登录用户上下文。
     *
     * @param snapshot 数据权限快照
     */
    private void setLoginUser(DataScopeSnapshot snapshot) {
        LoginUser loginUser = new LoginUser();
        loginUser.setDataScope(snapshot);
        SecurityContextHolder.set(SecurityConstants.LOGIN_USER, loginUser);
    }

    /**
     * 获取测试方法上的数据权限注解。
     *
     * @return 数据权限注解
     * @throws Exception 反射读取失败时抛出
     */
    private DataScope dataScope() throws Exception {
        Method method = getClass().getDeclaredMethod("scopeMarker", BaseEntity.class);
        return method.getAnnotation(DataScope.class);
    }

    /**
     * 提供测试使用的数据权限字段配置。
     *
     * @param entity 测试实体
     */
    @DataScope(userAlias = "b", deptAlias = "b", userField = "create_user_id")
    private void scopeMarker(BaseEntity entity) {
    }
}
