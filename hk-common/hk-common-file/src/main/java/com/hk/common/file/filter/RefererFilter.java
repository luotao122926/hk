package com.hk.common.file.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * 文件防盗链过滤器。
 *
 * @author hk
 * @date 2026-07-27 11:00:00
 */
public class RefererFilter implements Filter {
    /**
     * 允许访问文件资源的域名列表。
     */
    private final List<String> allowedDomains;

    /**
     * 创建文件防盗链过滤器。
     *
     * @param allowedDomains 允许访问文件资源的域名列表
     */
    public RefererFilter(List<String> allowedDomains) {
        this.allowedDomains = allowedDomains == null ? new ArrayList<>() : allowedDomains;
    }

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String referer = req.getHeader("Referer");
        if (referer == null || referer.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied: Referer header is required");
            return;
        }
        boolean allowed = allowedDomains.stream().anyMatch(referer::contains);
        if (allowed) {
            chain.doFilter(request, response);
            return;
        }
        resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied: Referer '" + referer + "' is not allowed");
    }

    @Override
    public void destroy() {
    }
}
