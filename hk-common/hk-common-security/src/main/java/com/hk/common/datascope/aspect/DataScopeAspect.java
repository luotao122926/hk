package com.hk.common.datascope.aspect;

import com.hk.common.core.model.DataScopeSnapshot;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.web.domain.BaseEntity;
import com.hk.common.datascope.annotation.DataScope;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.api.model.LoginUser;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 数据权限范围过滤切面。
 *
 * @author hk
 * @date 2026-07-30 15:15:00
 */
@Aspect
@Component
public class DataScopeAspect {
    /**
     * 数据权限过滤参数键。
     */
    public static final String DATA_SCOPE = "dataScope";

    /**
     * 在目标方法执行前清理并设置数据权限过滤条件。
     *
     * @param point               方法切点
     * @param controllerDataScope 数据权限注解
     * @throws Throwable 数据权限处理异常
     */
    @Before("@annotation(controllerDataScope)")
    public void doBefore(JoinPoint point, DataScope controllerDataScope) throws Throwable {
        clearDataScope(point);
        handleDataScope(point, controllerDataScope);
    }

    /**
     * 根据登录用户权限快照及注解配置处理数据权限。
     *
     * @param joinPoint           方法切点
     * @param controllerDataScope 数据权限注解
     */
    protected void handleDataScope(final JoinPoint joinPoint, DataScope controllerDataScope) {
        DataScopeSnapshot snapshot = resolveCurrentSnapshot();
        if (snapshot != null) {
            applySnapshot(joinPoint, snapshot, controllerDataScope);
        }
    }

    /**
     * 获取当前请求可用的数据权限快照。
     *
     * @return 数据权限快照，不存在时返回空
     */
    private DataScopeSnapshot resolveCurrentSnapshot() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        return loginUser == null ? null : loginUser.getDataScope();
    }

    /**
     * 将系统数据源预先计算的权限快照应用为业务 SQL 条件。
     *
     * @param joinPoint 切点
     * @param snapshot  数据权限快照
     * @param dataScope 数据权限注解
     */
    private void applySnapshot(JoinPoint joinPoint, DataScopeSnapshot snapshot, DataScope dataScope) {
        if (snapshot.isAllData()) {
            return;
        }
        List<String> conditions = new ArrayList<>();
        if (snapshot.getDeptIds() != null && !snapshot.getDeptIds().isEmpty()
                && StringUtils.isNotBlank(dataScope.deptAlias())) {
            String deptIds = snapshot.getDeptIds().stream().map(String::valueOf).collect(java.util.stream.Collectors.joining(","));
            conditions.add(StringUtils.format("{}.{} IN ({})", dataScope.deptAlias(), dataScope.deptField(), deptIds));
        }
        if (snapshot.isSelfData() && snapshot.getUserId() != null && StringUtils.isNotBlank(dataScope.userAlias())) {
            conditions.add(StringUtils.format("{}.{} = {}", dataScope.userAlias(), dataScope.userField(), snapshot.getUserId()));
        }
        String sql = conditions.isEmpty() ? " AND 1 = 0" : " AND (" + String.join(" OR ", conditions) + ")";
        Object params = joinPoint.getArgs()[0];
        if (params instanceof BaseEntity baseEntity) {
            baseEntity.getParams().put(DATA_SCOPE, sql);
        }
    }

    /**
     * 拼接权限 SQL 前清空已有条件，防止外部参数注入。
     *
     * @param joinPoint 方法切点
     */
    private void clearDataScope(final JoinPoint joinPoint) {
        Object params = joinPoint.getArgs()[0];
        if (StringUtils.isNotNull(params) && params instanceof BaseEntity) {
            BaseEntity baseEntity = (BaseEntity) params;
            baseEntity.getParams().put(DATA_SCOPE, "");
        }
    }
}
