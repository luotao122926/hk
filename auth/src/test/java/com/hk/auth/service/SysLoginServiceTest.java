package com.hk.auth.service;

import com.hk.auth.controller.TokenController;
import com.hk.auth.form.LoginBody;
import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.security.context.SecurityContextHolder;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.security.permission.model.DataScopePermission;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.security.auth.service.TokenService;
import com.hk.common.security.auth.utils.SecurityUtils;
import com.hk.system.api.user.feign.UserFeign;
import com.hk.system.api.model.LoginUser;
import com.hk.common.security.permission.model.PermissionResource;
import com.hk.system.api.user.domain.vo.UserVO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 验证登录先校验凭证再加载权限，任何认证或上下文失败均不能签发令牌。
 *
 * @author hk
 * @date 2026-11-06 10:46:19
 */
class SysLoginServiceTest {

    /**
     * 系统用户远程接口。
     */
    private UserFeign users;

    /**
     * 登录密码校验组件。
     */
    private SysPasswordService passwords;

    /**
     * 认证日志组件。
     */
    private SysRecordLogService logs;

    /**
     * 令牌签发组件。
     */
    private TokenService tokens;

    /**
     * 验证码校验组件。
     */
    private CaptchaService captchas;

    /**
     * 被验证的真实认证流程。
     */
    private SysLoginService service;

    /**
     * 调用真实认证流程的令牌接口。
     */
    private TokenController controller;

    /**
     * 密码校验前加载的基础账号。
     */
    private UserVO account;

    /**
     * 密码校验后从系统服务加载的完整登录上下文。
     */
    private LoginUser context;

    /**
     * 构造成功登录基础数据，权限和租户使用合法空集合验证空授权仍可登录。
     */
    @BeforeEach
    void setUp() {
        users = mock(UserFeign.class);
        passwords = mock(SysPasswordService.class);
        logs = mock(SysRecordLogService.class);
        tokens = mock(TokenService.class);
        captchas = mock(CaptchaService.class);
        service = new SysLoginService();
        ReflectionTestUtils.setField(service, "userFeign", users);
        ReflectionTestUtils.setField(service, "passwordService", passwords);
        ReflectionTestUtils.setField(service, "recordLogService", logs);
        controller = new TokenController();
        ReflectionTestUtils.setField(controller, "sysLoginService", service);
        ReflectionTestUtils.setField(controller, "tokenService", tokens);
        ReflectionTestUtils.setField(controller, "captchaService", captchas);
        account = account();
        context = new LoginUser();
        context.setSysUser(account());
        context.setRoles(Set.of());
        context.setPermissionResource(new PermissionResource());
        DataScopePermission data = new DataScopePermission();
        data.setUserId(2L);
        data.setFormatVersion(DataScopePermission.CURRENT_FORMAT_VERSION);
        context.setDataPermission(data);
        context.setTenantDataSourceKeys(Map.of());
        when(users.getLoginAccount("tester", SecurityConstants.INNER)).thenReturn(AjaxResult.ok(account));
        when(users.getUserInfo("tester", SecurityConstants.INNER)).thenReturn(AjaxResult.ok(context));
        when(tokens.createToken(context)).thenReturn(Map.of("access_token", "test-token"));
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("192.0.2.5");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    /**
     * 清理线程中的请求和认证上下文。
     */
    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
        SecurityContextHolder.remove();
    }

    /**
     * 成功路径依次执行验证码、基础账号、密码、完整上下文和令牌创建。
     */
    @Test
    void validatesPasswordBeforeLoadingContextAndIssuingToken() {
        controller.login(form());
        var order = inOrder(captchas, users, passwords, tokens);
        order.verify(captchas).checkCaptcha("1234", "captcha-id");
        order.verify(users).getLoginAccount("tester", SecurityConstants.INNER);
        order.verify(passwords).validate(account, "correct-password", "192.0.2.5");
        order.verify(users).getUserInfo("tester", SecurityConstants.INNER);
        order.verify(tokens).createToken(context);
        verify(logs).recordUserLogin(eq(2L), eq("192.0.2.5"), any());
    }

    /**
     * 密码错误时只读取基础账号，不加载完整上下文、不记录成功或创建会话。
     */
    @Test
    void rejectsWrongPasswordWithoutLoadingContextOrIssuingToken() {
        doThrow(new ServiceException("密码错误")).when(passwords).validate(any(), anyString(), anyString());
        assertThrows(ServiceException.class, () -> controller.login(form()));
        verify(users, never()).getUserInfo(anyString(), anyString());
        verifyNoInteractions(tokens, logs);
    }

    /**
     * 不存在的账号在基础查询阶段结束，不调用密码、权限或令牌组件。
     */
    @Test
    void rejectsUnknownAccountWithoutLoadingContext() {
        when(users.getLoginAccount("tester", SecurityConstants.INNER)).thenReturn(AjaxResult.fail("账号不存在"));
        assertThrows(ServiceException.class, () -> controller.login(form()));
        verify(users, never()).getUserInfo(anyString(), anyString());
        verifyNoInteractions(passwords, tokens);
    }

    /**
     * 已停用或删除的账号在密码校验前拒绝，避免加载其权限。
     *
     * @param state 账号不可用状态
     */
    @ParameterizedTest
    @ValueSource(strings = {"disabled", "deleted"})
    void rejectsUnavailableAccountsBeforePasswordAndContext(String state) {
        if ("disabled".equals(state)) {
            account.setStatus("1");
        } else {
            account.setDelFlag("2");
        }
        assertThrows(ServiceException.class, () -> controller.login(form()));
        verify(users, never()).getUserInfo(anyString(), anyString());
        verifyNoInteractions(passwords, tokens);
    }

    /**
     * 第二次远程调用失败时不能将已通过密码校验误判为完整登录成功。
     *
     * @param state 上下文失败形式
     */
    @ParameterizedTest
    @ValueSource(strings = {"failure", "exception", "empty"})
    void rejectsContextFailuresWithoutIssuingToken(String state) {
        switch (state) {
            case "failure" -> when(users.getUserInfo("tester", SecurityConstants.INNER))
                    .thenReturn(AjaxResult.fail("权限加载失败"));
            case "exception" -> when(users.getUserInfo("tester", SecurityConstants.INNER))
                    .thenThrow(new ServiceException("系统服务不可用"));
            default -> when(users.getUserInfo("tester", SecurityConstants.INNER)).thenReturn(null);
        }
        assertThrows(ServiceException.class, () -> controller.login(form()));
        verify(passwords).validate(account, "correct-password", "192.0.2.5");
        verifyNoInteractions(tokens, logs);
    }

    /**
     * 两次查询之间密码、账号或账号状态变化时拒绝使用旧凭证继续建立会话。
     *
     * @param state 账号变化形式
     */
    @ParameterizedTest
    @ValueSource(strings = {"password", "identity", "disabled", "deleted"})
    void rejectsAccountChangesBetweenAuthenticationAndContextLoading(String state) {
        switch (state) {
            case "password" -> context.getSysUser().setPassword("changed-hash");
            case "identity" -> context.getSysUser().setId(3L);
            case "disabled" -> context.getSysUser().setStatus("1");
            default -> context.getSysUser().setDelFlag("2");
        }
        assertThrows(ServiceException.class, () -> controller.login(form()));
        verifyNoInteractions(tokens, logs);
    }

    /**
     * 缺失权限快照时不得创建一个等待业务接口补载的不完整登录会话。
     */
    @Test
    void rejectsIncompleteContextBeforeIssuingToken() {
        context.setPermissionResource(null);
        assertThrows(ServiceException.class, () -> controller.login(form()));
        verifyNoInteractions(tokens, logs);
    }

    /**
     * 屏幕解锁无论密码是否正确都只查询基础账号，不重新加载权限。
     *
     * @param valid 密码是否正确
     */
    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void unlocksUsingOnlyBasicAccountInformation(boolean valid) {
        account.setPassword(SecurityUtils.encryptPassword("correct-password"));
        SecurityContextHolder.setUserName("tester");
        if (valid) {
            assertDoesNotThrow(() -> service.unlock("correct-password"));
        } else {
            assertThrows(ServiceException.class, () -> service.unlock("wrong-password"));
        }
        verify(users).getLoginAccount("tester", SecurityConstants.INNER);
        verify(users, never()).getUserInfo(anyString(), anyString());
        verifyNoInteractions(tokens);
    }

    /**
     * 创建独立的基础账号对象，避免两次远程查询共享实例掩盖账号变更。
     *
     * @return 有效的基础账号
     */
    private UserVO account() {
        UserVO user = new UserVO();
        user.setId(2L);
        user.setUserName("tester");
        user.setPassword("verified-hash");
        user.setStatus("0");
        user.setDelFlag("0");
        return user;
    }

    /**
     * 创建通过参数长度校验的登录请求。
     *
     * @return 登录请求
     */
    private LoginBody form() {
        LoginBody body = new LoginBody();
        body.setUsername("tester");
        body.setPassword("correct-password");
        body.setCode("1234");
        body.setUuid("captcha-id");
        return body;
    }
}
