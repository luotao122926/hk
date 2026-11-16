package com.hk.common.security.context;

import com.hk.common.core.web.RequestContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 安全门面与基础设施共享同一份请求上下文的回归测试。
 *
 * @author hk
 * @date 2026-11-13 16:00:00
 */
class SecurityContextHolderTest {

    /**
     * 清理当前测试线程。
     */
    @AfterEach
    void clearContext() {
        SecurityContextHolder.remove();
    }

    /**
     * 安全门面写入的身份必须对基础设施可见，反向修改和清理也必须一致。
     */
    @Test
    void sharesOneContextWithInfrastructure() {
        SecurityContextHolder.setUserId("27");
        assertEquals(27L, RequestContext.getUserId());
        RequestContext.setUserName("operator");
        assertEquals("operator", SecurityContextHolder.getUserName());
        assertSame(RequestContext.getLocalMap(), SecurityContextHolder.getLocalMap());
        RequestContext.remove();
        assertNull(SecurityContextHolder.getUserId());
        assertEquals("", SecurityContextHolder.getUserName());
    }

    /**
     * 线程池任务恢复旧映射后，调用方和后续任务均不能残留本次登录状态。
     *
     * @throws Exception 异步执行或等待失败时抛出
     */
    @Test
    void restoresSharedContextAcrossReusedWorkerThreads() throws Exception {
        var executor = Executors.newSingleThreadExecutor();
        try {
            executor.submit(() -> RequestContext.setUserName("worker-original")).get();
            SecurityContextHolder.setUserName("caller");
            Map<String, Object> snapshot = new ConcurrentHashMap<>(SecurityContextHolder.getLocalMap());
            String observed = executor.submit(() -> {
                Map<String, Object> previous = RequestContext.getLocalMap();
                try {
                    RequestContext.setLocalMap(snapshot);
                    return SecurityContextHolder.getUserName();
                } finally {
                    RequestContext.setLocalMap(previous);
                }
            }).get();
            assertEquals("caller", observed);
            assertEquals("worker-original", executor.submit(SecurityContextHolder::getUserName).get());
            assertEquals("caller", SecurityContextHolder.getUserName());
        } finally {
            executor.shutdownNow();
        }
    }
}
