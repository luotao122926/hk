package com.hk.gateway.filter;

import com.hk.common.core.constant.RequestHeaderConstants;
import com.hk.common.core.trace.TraceContext;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;
import reactor.core.publisher.SignalType;

import java.util.Arrays;

/**
 * 在网关入口创建可信链路编号，以响应式上下文和显式日志参数避免线程串号。
 *
 * @author hk
 * @date 2026-11-10 16:00:00
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TraceIdWebFilter implements WebFilter {

    /**
     * 网关请求完成日志。
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(TraceIdWebFilter.class);

    /**
     * 覆盖客户端编号，在响应提交前保证错误响应也携带链路编号。
     *
     * @param exchange 当前请求交换对象
     * @param chain 响应式过滤链
     * @return 请求处理结果
     */
    @Override
    public Mono<Void> filter(@NonNull ServerWebExchange exchange, @NonNull WebFilterChain chain) {
        return Mono.defer(() -> {
            String traceId = TraceContext.generate();
            long started = System.nanoTime();
            exchange.getAttributes().put(TraceContext.TRACE_ID, traceId);
            exchange.getResponse().beforeCommit(() -> {
                exchange.getResponse().getHeaders().set(RequestHeaderConstants.TRACE_ID_HEADER, traceId);
                if (exchange.getRequest().getHeaders().getOrigin() != null) {
                    String exposed = exchange.getResponse().getHeaders().getFirst(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS);
                    if (exposed == null || exposed.isBlank()) {
                        exchange.getResponse().getHeaders().set(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, RequestHeaderConstants.TRACE_ID_HEADER);
                    } else if (Arrays.stream(exposed.split(",")).map(String::trim)
                            .noneMatch(RequestHeaderConstants.TRACE_ID_HEADER::equalsIgnoreCase)) {
                        exchange.getResponse().getHeaders().set(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS,
                                exposed + ", " + RequestHeaderConstants.TRACE_ID_HEADER);
                    }
                }
                LOGGER.info("网关响应提交 traceId={} method={} path={} status={} durationMs={}", traceId,
                        exchange.getRequest().getMethod(), exchange.getRequest().getPath().value(),
                        exchange.getResponse().getStatusCode() == null ? HttpStatus.OK.value()
                                : exchange.getResponse().getStatusCode().value(),
                        (System.nanoTime() - started) / 1_000_000);
                return Mono.empty();
            });
            ServerWebExchange traced = exchange.mutate().request(builder -> builder.headers(
                    headers -> headers.set(RequestHeaderConstants.TRACE_ID_HEADER, traceId))).build();
            return Mono.defer(() -> chain.filter(traced))
                    .doOnError(error -> LOGGER.error("网关请求异常 traceId={} method={} path={}", traceId,
                            exchange.getRequest().getMethod(), exchange.getRequest().getPath().value(), error))
                    .doFinally(signal -> {
                        if (signal == SignalType.CANCEL) {
                            LOGGER.info("网关请求取消 traceId={} method={} path={} durationMs={}", traceId,
                                    exchange.getRequest().getMethod(), exchange.getRequest().getPath().value(),
                                    (System.nanoTime() - started) / 1_000_000);
                        }
                    })
                    .contextWrite(context -> context.put(TraceContext.TRACE_ID, traceId));
        });
    }

}
