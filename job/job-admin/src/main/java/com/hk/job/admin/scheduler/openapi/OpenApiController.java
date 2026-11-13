package com.hk.job.admin.scheduler.openapi;

import com.hk.job.core.openapi.admin.dto.CallbackRequest;
import com.hk.job.core.openapi.admin.dto.JobAddRequest;
import com.hk.job.core.openapi.admin.dto.JobOperateRequest;
import com.hk.job.core.openapi.admin.dto.JobTriggerRequest;
import com.hk.job.core.openapi.admin.dto.JobUpdateRequest;
import com.hk.job.core.openapi.admin.dto.RegistryRequest;

import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.security.web.annotation.ApiWhitelist;
import com.hk.job.admin.domain.JobGroup;
import com.hk.job.admin.scheduler.config.JobAdminBootstrap;
import com.hk.job.core.constant.Const;
import com.hk.job.core.openapi.admin.AdminBiz;
import com.hk.job.core.openapi.admin.AdminJobBiz;
import com.hk.job.core.openapi.admin.dto.*;
import com.hk.job.core.util.JobJsonUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

/**
 * 执行器 OpenAPI 接口控制器。
 *
 * @author hk
 * @date 2026-09-14 00:00:00
 */
@Controller
public class OpenApiController {

    @Resource
    private AdminBiz adminBiz;

    @Resource
    private AdminJobBiz adminJobBiz;

    /**
     * 处理执行器注册、回调及管理操作请求。
     *
     * @param request     HTTP 请求
     * @param uri         请求路径中的 OpenAPI 操作名
     * @param accessToken 执行器访问令牌
     * @param appname     执行器应用名称
     * @param requestBody JSON 请求体
     * @return OpenAPI 操作结果
     */
    @RequestMapping("/api/{uri}")
    @ResponseBody
    @ApiWhitelist
    public Object api(HttpServletRequest request,
                      @PathVariable String uri,
                      @RequestHeader(value = Const.JOB_ACCESS_TOKEN, required = false) String accessToken,
                      @RequestHeader(value = Const.JOB_APPNAME, required = false) String appname,
                      @RequestBody(required = false) String requestBody) {

        // valid
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return AjaxResult.fail("invalid request, HttpMethod not support.");
        }
        if (StringUtils.isBlank(uri)) {
            return AjaxResult.fail("invalid request, uri-mapping empty.");
        }
        if (StringUtils.isBlank(requestBody)) {
            return AjaxResult.fail("invalid request, requestBody empty.");
        }

        // valid: appname + accessToken
        if (StringUtils.isBlank(accessToken) || StringUtils.isBlank(appname)) {
            return AjaxResult.fail("invalid request, accessToken or appname is empty.");
        }
        JobGroup jobGroup = JobAdminBootstrap.getInstance().getJobRegistryHelper().loadByAppName(appname);
        if (!(jobGroup != null && accessToken.equals(jobGroup.getAccessToken()))) {
            return AjaxResult.fail("invalid request, accessToken or appname invalid.");
        }

        // dispatch request
        try {
            return switch (uri) {
                case "callback" -> {
                    CallbackRequest callbackParam = JobJsonUtils.fromJson(requestBody, CallbackRequest.class);
                    yield adminBiz.callback(callbackParam);
                }
                case "registry" -> {
                    RegistryRequest registryParam = JobJsonUtils.fromJson(requestBody, RegistryRequest.class);
                    yield adminBiz.registry(registryParam);
                }
                case "registryRemove" -> {
                    RegistryRequest registryParam = JobJsonUtils.fromJson(requestBody, RegistryRequest.class);
                    yield adminBiz.registryRemove(registryParam);
                }
                case "addJob" -> {
                    JobAddRequest jobParam = JobJsonUtils.fromJson(requestBody, JobAddRequest.class);
                    yield adminJobBiz.addJob(jobParam);
                }
                case "updateJob" -> {
                    JobUpdateRequest jobParam = JobJsonUtils.fromJson(requestBody, JobUpdateRequest.class);
                    yield adminJobBiz.updateJob(jobParam);
                }
                case "removeJob" -> {
                    JobOperateRequest jobParam = JobJsonUtils.fromJson(requestBody, JobOperateRequest.class);
                    yield adminJobBiz.removeJob(jobParam);
                }
                case "startJob" -> {
                    JobOperateRequest jobParam = JobJsonUtils.fromJson(requestBody, JobOperateRequest.class);
                    yield adminJobBiz.startJob(jobParam);
                }
                case "stopJob" -> {
                    JobOperateRequest jobParam = JobJsonUtils.fromJson(requestBody, JobOperateRequest.class);
                    yield adminJobBiz.stopJob(jobParam);
                }
                case "triggerJob" -> {
                    JobTriggerRequest jobParam = JobJsonUtils.fromJson(requestBody, JobTriggerRequest.class);
                    yield adminJobBiz.triggerJob(jobParam);
                }
                default -> AjaxResult.fail("invalid request, uri-mapping(" + uri + ") not found.");
            };
        } catch (Exception e) {
            return AjaxResult.fail("openapi invoke error: " + e.getMessage());
        }

    }

}
