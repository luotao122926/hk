package com.hk.system.api.model;

import com.hk.common.redis.config.RedisConfig;
import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.redis.service.RedisService;
import com.hk.common.security.auth.model.LoginIdentity;
import com.hk.common.security.auth.service.TokenService;
import com.hk.common.security.auth.utils.SecurityUtils;
import com.hk.common.security.config.SecurityCacheConfiguration;
import com.hk.common.security.context.SecurityContextHolder;
import com.hk.common.security.permission.model.DataPermissionConditionSnapshot;
import com.hk.common.security.permission.model.DataScopePermission;
import com.hk.common.security.permission.model.DataScopePermissionBranch;
import com.hk.common.security.permission.model.PermissionResource;
import com.hk.common.security.web.config.WebMvcConfig;
import com.hk.common.security.web.handler.GlobalExceptionHandler;
import com.hk.system.api.user.domain.vo.UserVO;
import com.hk.system.api.organization.domain.vo.DeptVO;
import com.hk.system.api.permission.domain.vo.RoleVO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 系统登录实现与独立安全契约、历史 Redis 缓存的兼容测试。
 *
 * @author hk
 * @date 2026-11-13 16:00:00
 */
class SecurityContractCompatibilityTest {

    /**
     * 清理当前测试的登录上下文。
     */
    @AfterEach
    void clearContext() {
        SecurityContextHolder.remove();
    }

    /**
     * 认证服务通过接口访问具体用户，仍保留原登录缓存和令牌响应行为。
     */
    @Test
    void authenticatesSystemLoginThroughSecurityContract() {
        LoginUser login = login();
        RedisService redis = mock(RedisService.class);
        TokenService service = new TokenService();
        ReflectionTestUtils.setField(service, "redisService", redis);
        Map<String, Object> response = service.createToken(login);
        assertNotNull(response.get("access_token"));
        assertNotNull(login.getToken());
        assertEquals(42L, login.getUserid());
        assertEquals("tester", login.getUsername());
        assertTrue(login.getExpireTime() > login.getLoginTime());
        assertEquals(List.of(2L, 9L), response.get("tenant_ids"));
        verify(redis).setCacheObject(anyString(), same(login), anyLong(), eq(TimeUnit.MINUTES));
        SecurityContextHolder.set(SecurityConstants.LOGIN_USER, login);
        assertSame(login, SecurityUtils.getLoginUser());
        assertSame(login, SecurityUtils.getLoginUser(LoginUser.class));
        assertInstanceOf(LoginIdentity.class, login);
    }

    /**
     * 登录签发后通过真实缓存序列化器读取完整用户，覆盖日期、角色和部门字段。
     */
    @Test
    void readsIssuedTokenThroughSerializedLoginCache() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(RedisConfig.class, SecurityCacheConfiguration.class))
                .withBean(RedisConnectionFactory.class, () -> mock(RedisConnectionFactory.class))
                .withBean(CacheManager.class, ConcurrentMapCacheManager::new)
                .run(context -> {
                    assertNull(context.getStartupFailure());
                    var serializer = context.getBean(StringRedisTemplate.class).getValueSerializer();
                    Map<String, byte[]> cache = new LinkedHashMap<>();
                    RedisService redis = mock(RedisService.class);
                    doAnswer(invocation -> {
                        cache.put(invocation.getArgument(0), serialize(serializer, invocation.getArgument(1)));
                        return null;
                    }).when(redis).setCacheObject(anyString(), any(), anyLong(), eq(TimeUnit.MINUTES));
                    when(redis.getCacheObject(anyString())).thenAnswer(invocation ->
                            serializer.deserialize(cache.get(invocation.getArgument(0))));
                    TokenService service = new TokenService();
                    ReflectionTestUtils.setField(service, "redisService", redis);
                    LoginUser original = login();
                    original.setRoles(new LinkedHashSet<>(List.of("admin")));
                    UserVO user = original.getSysUser();
                    user.setCreateTime(new Date(1_700_000_000_000L));
                    user.setUpdateTime(new Date(1_700_000_001_000L));
                    user.setLoginDate(new Date(1_700_000_002_000L));
                    user.setPwdUpdateDate(new Date(1_700_000_003_000L));
                    user.setDept(new DeptVO());
                    user.getDept().setId(7L);
                    user.setRoles(new ArrayList<>(List.of(new RoleVO())));
                    user.setRoleIds(new Long[]{3L});
                    String token = (String) service.createToken(original).get("access_token");
                    LoginUser cached = assertInstanceOf(LoginUser.class,
                            serializer.deserialize(cache.values().iterator().next()));
                    assertEquals(user.getCreateTime(), cached.getSysUser().getCreateTime());
                    LoginUser restored = assertInstanceOf(LoginUser.class, service.getLoginUser(token));
                    assertEquals(42L, restored.getUserid());
                    assertEquals(7L, restored.getSysUser().getDept().getId());
                    assertEquals(original.getRoles(), restored.getRoles());
                    assertEquals(List.of(2L, 9L), restored.getTenantIds());
                    assertNull(service.getLoginUser("invalid-token"));
                    cache.clear();
                    assertNull(service.getLoginUser(token));
                });
    }

    /**
     * Servlet 应用仍能注册原有认证服务和 MVC 配置，条件隔离仅作用于网关。
     */
    @Test
    void keepsAuthenticationInfrastructureInServletApplications() {
        new WebApplicationContextRunner()
                .withUserConfiguration(TokenService.class, WebMvcConfig.class, GlobalExceptionHandler.class)
                .withBean(RedisService.class, () -> mock(RedisService.class))
                .withBean("redisTemplate", StringRedisTemplate.class, () -> mock(StringRedisTemplate.class))
                .run(context -> {
                    assertNull(context.getStartupFailure());
                    assertEquals(1, context.getBeansOfType(TokenService.class).size());
                    assertEquals(1, context.getBeansOfType(WebMvcConfig.class).size());
                    assertEquals(1, context.getBeansOfType(GlobalExceptionHandler.class).size());
                });
    }

    /**
     * 通过实际自动配置恢复包含旧类型名称的会话，且普通业务字符串不被替换。
     */
    @Test
    void restoresLegacyPermissionTypesUsingConfiguredRedisTemplate() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(RedisConfig.class, SecurityCacheConfiguration.class))
                .withBean(RedisConnectionFactory.class, () -> mock(RedisConnectionFactory.class))
                .withBean(CacheManager.class, ConcurrentMapCacheManager::new)
                .run(context -> {
                    assertNull(context.getStartupFailure());
                    var serializer = context.getBean(StringRedisTemplate.class).getValueSerializer();
                    LoginUser original = login();
                    String current = new String(serialize(serializer, original), StandardCharsets.UTF_8);
                    assertTrue(current.contains("\"@class\""));
                    String legacy = current.replace("com.hk.common.security.permission.model.DataScopePermissionBranch", "com.hk.common.core.model.DataScopePermissionBranch")
                            .replace("com.hk.common.security.permission.model.DataScopePermission", "com.hk.common.core.model.DataScopePermission")
                            .replace("com.hk.common.security.permission.model.DataPermissionConditionSnapshot", "com.hk.common.core.model.DataPermissionConditionSnapshot")
                            .replace("com.hk.common.security.permission.model.PermissionResource", "com.hk.system.api.model.PermissionResource");
                    LoginUser restored = assertInstanceOf(LoginUser.class,
                            serializer.deserialize(legacy.getBytes(StandardCharsets.UTF_8)));
                    assertEquals("com.hk.common.core.model.DataScopePermission", restored.getUsername());
                    assertEquals(42L, restored.getDataPermission().getUserId());
                    assertEquals("amount", restored.getDataPermission().getBranches().get(0).getConditions(7L).get(0).getFieldCode());
                    var page = restored.getPermissionResource().getSystems().get(0).getMenus().get(0).getPages().get(0);
                    assertEquals(5L, page.getBtns().get(0).getBtnId());
                    assertEquals("amount", page.getColumns().get(0).getCode());
                    assertInstanceOf(DataScopePermission.class, restored.getDataPermission());
                });
    }

    /**
     * 使用序列化器声明的对象类型写入缓存。
     *
     * @param serializer 模板的值序列化器
     * @param value 缓存对象
     * @param <T> 序列化器接受的类型
     * @return 序列化后的字节
     */
    @SuppressWarnings("unchecked")
    private <T> byte[] serialize(RedisSerializer<T> serializer, Object value) {
        return serializer.serialize((T) value);
    }

    /**
     * 创建包含用户、租户、权限分支及完整节点类型的登录对象。
     *
     * @return 测试登录对象
     */
    private LoginUser login() {
        UserVO user = new UserVO();
        user.setId(42L);
        user.setUserName("tester");
        LoginUser login = new LoginUser();
        login.setSysUser(user);
        login.setUsername("com.hk.common.core.model.DataScopePermission");
        login.setTenantDataSourceKeys(new LinkedHashMap<>(Map.of("9", "tenant9", "2", "tenant2")));
        DataScopePermission scope = new DataScopePermission();
        scope.setUserId(42L);
        scope.setFormatVersion(DataScopePermission.CURRENT_FORMAT_VERSION);
        DataScopePermissionBranch branch = new DataScopePermissionBranch();
        DataPermissionConditionSnapshot condition = new DataPermissionConditionSnapshot();
        condition.setFieldCode("amount");
        branch.setPageConditions(new LinkedHashMap<>(Map.of(7L, new ArrayList<>(List.of(condition)))));
        scope.setBranches(new ArrayList<>(List.of(branch)));
        login.setDataPermission(scope);
        PermissionResource resource = new PermissionResource();
        PermissionResource.SystemResource system = new PermissionResource.SystemResource();
        PermissionResource.MenuResource menu = new PermissionResource.MenuResource();
        PermissionResource.PageResource page = new PermissionResource.PageResource();
        PermissionResource.BtnResource button = new PermissionResource.BtnResource();
        PermissionResource.ColumnResource column = new PermissionResource.ColumnResource();
        button.setBtnId(5L);
        column.setCode("amount");
        page.getBtns().add(button);
        page.getColumns().add(column);
        menu.getPages().add(page);
        system.getMenus().add(menu);
        resource.getSystems().add(system);
        login.setPermissionResource(resource);
        return login;
    }
}
