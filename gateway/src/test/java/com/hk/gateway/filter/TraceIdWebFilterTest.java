package com.hk.gateway.filter;

import com.hk.common.core.constant.RequestHeaderConstants;
import com.hk.common.core.trace.TraceContext;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 验证响应式线程切换、并发请求、异常响应和跨域响应的链路编号。
 *
 * @author hk
 * @date 2026-11-10 16:00:00
 */
class TraceIdWebFilterTest {

    /**
     * 网关覆盖外部编号，经过异步线程切换后仍能从上下文及请求头读取相同编号。
     */
    @Test
    void isolatesConcurrentReactiveRequests() {
        TraceIdWebFilter filter = new TraceIdWebFilter();
        Set<String> ids = ConcurrentHashMap.newKeySet();
        String external = TraceContext.generate();
        Flux.range(0, 50).flatMap(index -> {
            MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/test")
                    .header(RequestHeaderConstants.TRACE_ID_HEADER, external)
                    .header(HttpHeaders.ORIGIN, "https://example.com"));
            exchange.getResponse().getHeaders().set(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, "Content-Disposition");
            return filter.filter(exchange, traced -> Mono.delay(Duration.ofMillis(1))
                    .then(Mono.deferContextual(context -> {
                        String id = context.get(TraceContext.TRACE_ID);
                        assertNotEquals(external, id);
                        assertTrue(TraceContext.isValid(id));
                        assertTrue(ids.add(id));
                        assertEquals(id, traced.getRequest().getHeaders().getFirst(RequestHeaderConstants.TRACE_ID_HEADER));
                        assertEquals(id, traced.getAttribute(TraceContext.TRACE_ID));
                        return traced.getResponse().setComplete();
                    }))).then(Mono.fromRunnable(() -> {
                        assertTrue(ids.contains(exchange.getResponse().getHeaders().getFirst(RequestHeaderConstants.TRACE_ID_HEADER)));
                        assertEquals("Content-Disposition, X-Trace-Id",
                                exchange.getResponse().getHeaders().getFirst(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS));
                    }));
        }, 20).then().block(Duration.ofSeconds(10));
        assertEquals(50, ids.size());
        assertNull(TraceContext.current());
    }

    /**
     * 外层异常处理器提交响应时仍执行链路响应头回写。
     */
    @Test
    void returnsTraceForErrorResponses() {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/missing"));
        new TraceIdWebFilter().filter(exchange, traced -> Mono.error(new IllegalStateException("测试异常")))
                .onErrorResume(error -> {
                    exchange.getResponse().setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR);
                    return exchange.getResponse().setComplete();
                }).block(Duration.ofSeconds(5));
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, exchange.getResponse().getStatusCode());
        assertEquals(exchange.getAttribute(TraceContext.TRACE_ID),
                exchange.getResponse().getHeaders().getFirst(RequestHeaderConstants.TRACE_ID_HEADER));
    }
}
