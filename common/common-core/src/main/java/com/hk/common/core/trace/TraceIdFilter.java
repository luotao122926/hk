package com.hk.common.core.trace;

import com.hk.common.core.constant.RequestHeaderConstants;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 为普通请求、异步分派及异常分派建立独立的日志链路作用域。
 *
 * @author hk
 * @date 2026-11-10 16:00:00
 */
public class TraceIdFilter extends OncePerRequestFilter {

    /**
     * 复用请求属性中的编号，避免同一请求重新分派时生成多个编号。
     *
     * @param request 当前请求
     * @param response 当前响应
     * @param chain 过滤链
     * @throws ServletException 下游请求处理失败时抛出
     * @throws IOException 下游读写失败时抛出
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        Object existing = request.getAttribute(TraceContext.TRACE_ID);
        String traceId = existing instanceof String value && TraceContext.isValid(value)
                ? value : TraceContext.resolve(request.getHeader(RequestHeaderConstants.TRACE_ID_HEADER));
        request.setAttribute(TraceContext.TRACE_ID, traceId);
        response.setHeader(RequestHeaderConstants.TRACE_ID_HEADER, traceId);
        try (TraceContext.Scope ignored = TraceContext.open(traceId)) {
            chain.doFilter(request, response);
        }
    }

    /**
     * 异步请求重新分派时重新绑定执行线程。
     *
     * @return 不跳过异步分派
     */
    @Override
    protected boolean shouldNotFilterAsyncDispatch() {
        return false;
    }

    /**
     * 异常页面也沿用原请求编号。
     *
     * @return 不跳过异常分派
     */
    @Override
    protected boolean shouldNotFilterErrorDispatch() {
        return false;
    }

    /**
     * 容器在原过滤链内触发异常分派时恢复响应头及日志作用域。
     *
     * @param request 当前请求
     * @param response 当前响应
     * @param chain 过滤链
     * @throws ServletException 下游请求处理失败时抛出
     * @throws IOException 下游读写失败时抛出
     */
    @Override
    protected void doFilterNestedErrorDispatch(HttpServletRequest request, HttpServletResponse response,
                                               FilterChain chain) throws ServletException, IOException {
        doFilterInternal(request, response, chain);
    }
}
