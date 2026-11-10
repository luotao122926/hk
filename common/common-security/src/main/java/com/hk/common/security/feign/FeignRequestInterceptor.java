package com.hk.common.security.feign;

import com.hk.common.core.constant.RequestHeaderConstants;
import com.hk.common.core.trace.TraceContext;
import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.core.context.SecurityContextHolder;
import com.hk.common.core.utils.ServletUtils;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.utils.ip.IpUtils;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

import java.util.Map;

import static com.hk.common.core.constant.RequestHeaderConstants.SYSTEM_HEADER;
import static com.hk.common.core.constant.RequestHeaderConstants.TENANT_HEADER;
import static com.hk.common.core.constant.ServiceNameConstants.WORKFLOW_SERVICE;

/**
 * Feign 请求上下文透传拦截器。
 *
 * @author hk
 * @date 2026-07-30 13:41:00
 */
@Component
public class FeignRequestInterceptor implements RequestInterceptor {

    /**
     * 将当前请求的认证、用户、系统和客户端地址上下文传递到 Feign 请求。
     *
     * @param requestTemplate Feign 请求模板
     */
    @Override
    public void apply(RequestTemplate requestTemplate) {
        requestTemplate.removeHeader(RequestHeaderConstants.TRACE_ID_HEADER);
        requestTemplate.header(RequestHeaderConstants.TRACE_ID_HEADER, TraceContext.resolve(TraceContext.current()));
        requestTemplate.removeHeader(SecurityConstants.FROM_SOURCE);
        requestTemplate.header(SecurityConstants.FROM_SOURCE, SecurityConstants.INNER);
        boolean workflowTarget = isWorkflowTarget(requestTemplate);
        if (workflowTarget) {
            requestTemplate.removeHeader(TENANT_HEADER);
        }
        String permissionScope = SecurityContextHolder.get(SecurityConstants.REQUEST_PERMISSION_SCOPE);
        if (!permissionScope.isBlank()) {
            String[] scopeIds = permissionScope.split(":", -1);
            if (scopeIds.length == 3) {
                requestTemplate.header(RequestHeaderConstants.PERMISSION_SYSTEM_HEADER, scopeIds[0]);
                requestTemplate.header(RequestHeaderConstants.PERMISSION_MENU_HEADER, scopeIds[1]);
                requestTemplate.header(RequestHeaderConstants.PERMISSION_PAGE_HEADER, scopeIds[2]);
            }
        }
        HttpServletRequest httpServletRequest = ServletUtils.getRequest();
        if (StringUtils.isNotNull(httpServletRequest)) {
            Map<String, String> headers = ServletUtils.getHeaders(httpServletRequest);
            String userId = headers.get(SecurityConstants.DETAILS_USER_ID);
            if (StringUtils.isNotEmpty(userId)) {
                requestTemplate.header(SecurityConstants.DETAILS_USER_ID, userId);
            }
            String userKey = headers.get(SecurityConstants.USER_KEY);
            if (StringUtils.isNotEmpty(userKey)) {
                requestTemplate.header(SecurityConstants.USER_KEY, userKey);
            }
            String userName = headers.get(SecurityConstants.DETAILS_USERNAME);
            if (StringUtils.isNotEmpty(userName)) {
                requestTemplate.header(SecurityConstants.DETAILS_USERNAME, userName);
            }
            String authentication = headers.get(SecurityConstants.AUTHORIZATION_HEADER);
            if (StringUtils.isNotEmpty(authentication)) {
                requestTemplate.header(SecurityConstants.AUTHORIZATION_HEADER, authentication);
            }
            String systemCode = headers.get(SYSTEM_HEADER);
            boolean systemHeaderDeclared = requestTemplate.headers().keySet().stream()
                    .anyMatch(SYSTEM_HEADER::equalsIgnoreCase);
            if (StringUtils.isNotEmpty(systemCode) && !systemHeaderDeclared) {
                requestTemplate.header(SYSTEM_HEADER, systemCode);
            }
            String tenantId = headers.get(TENANT_HEADER);
            if (!workflowTarget && StringUtils.isNotEmpty(tenantId)) {
                requestTemplate.header(TENANT_HEADER, tenantId);
            }
            requestTemplate.header("X-Forwarded-For", IpUtils.getIpAddr());
        }
    }

    /**
     * 判断当前 Feign 请求是否发往中心工作流服务。
     *
     * @param requestTemplate Feign 请求模板
     * @return 是否为工作流目标服务
     */
    private boolean isWorkflowTarget(RequestTemplate requestTemplate) {
        return requestTemplate.feignTarget() != null
                && WORKFLOW_SERVICE.equalsIgnoreCase(requestTemplate.feignTarget().name());
    }
}
