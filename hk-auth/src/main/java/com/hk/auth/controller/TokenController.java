package com.hk.auth.controller;

import com.hk.auth.form.LoginBody;
import com.hk.auth.form.RegisterBody;
import com.hk.auth.form.UnLockBody;
import com.hk.auth.service.CaptchaService;
import com.hk.auth.service.SysLoginService;
import com.hk.common.core.domain.R;
import com.hk.common.core.utils.JwtUtils;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.security.annotation.ApiWhitelist;
import com.hk.common.security.auth.AuthUtil;
import com.hk.common.security.service.TokenService;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.api.model.LoginUser;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 令牌认证接口。
 *
 * @author hk
 * @date 2026-08-14 16:39:55
 */
@Slf4j
@RestController
public class TokenController {

    @Resource
    private TokenService tokenService;

    @Resource
    private SysLoginService sysLoginService;

    @Resource
    private CaptchaService captchaService;

    /**
     * 生成登录或注册使用的验证码。
     *
     * @return 验证码图片及唯一标识
     */
    @GetMapping("code")
    @ApiWhitelist
    public AjaxResult code() {
        return captchaService.createCaptcha();
    }

    /**
     * 校验用户凭证并签发访问令牌。
     *
     * @param form 登录请求参数
     * @return 访问令牌及登录上下文摘要
     */
    @PostMapping("login")
    @ApiWhitelist
    public R<?> login(@RequestBody LoginBody form) {
        long requestStartNanos = System.nanoTime();
        captchaService.checkCaptcha(form.getCode(), form.getUuid());
        LoginUser userInfo = sysLoginService.login(form.getUsername(), form.getPassword());
        long authenticationMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - requestStartNanos);
        long tokenStartNanos = System.nanoTime();
        Map<String, Object> token = tokenService.createToken(userInfo);
        long tokenMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - tokenStartNanos);
        long totalMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - requestStartNanos);
        log.info("登录接口分段耗时，username={}，authenticationMs={}，tokenMs={}，totalMs={}",
                form.getUsername(), authenticationMillis, tokenMillis, totalMillis);
        return R.ok(token);
    }

    @DeleteMapping("logout")
    @ApiWhitelist
    public R<?> logout(HttpServletRequest request) {
        String token = SecurityUtils.getToken(request);
        if (StringUtils.isNotEmpty(token)) {
            String username = JwtUtils.getUserName(token);
            // 删除用户缓存记录
            AuthUtil.logoutByToken(token);
            // 记录用户退出日志
            sysLoginService.logout(username);
        }
        return R.ok();
    }

    @PostMapping("refresh")
    public R<?> refresh(HttpServletRequest request) {
        LoginUser loginUser = tokenService.getLoginUser(request);
        if (StringUtils.isNotNull(loginUser)) {
            // 刷新令牌有效期
            tokenService.refreshToken(loginUser);
            return R.ok();
        }
        return R.ok();
    }

    @PostMapping("register")
    @ApiWhitelist
    public R<?> register(@RequestBody RegisterBody registerBody) {
        captchaService.checkCaptcha(registerBody.getCode(), registerBody.getUuid());
        // 用户注册
        sysLoginService.register(registerBody.getUsername(), registerBody.getPassword());
        return R.ok();
    }

    /**
     * 解锁屏幕
     */
    @PostMapping("/unlockscreen")
    public R<?> unlockScreen(@RequestBody UnLockBody unLockBody) {
        sysLoginService.unlock(unLockBody.getPassword());
        return R.ok();
    }
}

