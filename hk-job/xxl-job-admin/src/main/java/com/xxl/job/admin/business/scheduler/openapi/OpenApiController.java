package com.xxl.job.admin.business.scheduler.openapi;

import com.xxl.job.admin.business.model.XxlJobGroup;
import com.xxl.job.admin.business.scheduler.config.XxlJobAdminBootstrap;
import com.xxl.job.core.constant.Const;
import com.xxl.job.core.openapi.admin.AdminBiz;
import com.xxl.job.core.openapi.admin.AdminJobBiz;
import com.xxl.job.core.openapi.admin.dto.CallbackRequest;
import com.xxl.job.core.openapi.admin.dto.JobAddRequest;
import com.xxl.job.core.openapi.admin.dto.JobOperateRequest;
import com.xxl.job.core.openapi.admin.dto.JobTriggerRequest;
import com.xxl.job.core.openapi.admin.dto.JobUpdateRequest;
import com.xxl.job.core.openapi.admin.dto.RegistryRequest;
import com.hk.common.security.annotation.ApiWhitelist;
import com.xxl.tool.core.StringTool;
import com.xxl.tool.json.GsonTool;
import com.xxl.tool.response.Response;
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
     * @param request HTTP 请求
     * @param uri 请求路径中的 OpenAPI 操作名
     * @param accessToken 执行器访问令牌
     * @param appname 执行器应用名称
     * @param requestBody JSON 请求体
     * @return OpenAPI 操作结果
     */
    @RequestMapping("/api/{uri}")
    @ResponseBody
    @ApiWhitelist
    public Object api(HttpServletRequest request,
                      @PathVariable String uri,
                      @RequestHeader(value = Const.XXL_JOB_ACCESS_TOKEN, required = false) String accessToken,
                      @RequestHeader(value = Const.XXL_JOB_APPNAME, required = false) String appname,
                      @RequestBody(required = false) String requestBody) {

        // valid
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return Response.ofFail("invalid request, HttpMethod not support.");
        }
        if (StringTool.isBlank(uri)) {
            return Response.ofFail("invalid request, uri-mapping empty.");
        }
        if (StringTool.isBlank(requestBody)) {
            return Response.ofFail("invalid request, requestBody empty.");
        }

        // valid: appname + accessToken
        if (StringTool.isBlank(accessToken) || StringTool.isBlank(appname)) {
            return Response.ofFail("invalid request, accessToken or appname is empty.");
        }
        XxlJobGroup xxlJobGroup = XxlJobAdminBootstrap.getInstance().getJobRegistryHelper().loadByAppName(appname);
        if (!(xxlJobGroup!=null && accessToken.equals(xxlJobGroup.getAccessToken()))) {
            return Response.ofFail("invalid request, accessToken or appname invalid.");
        }

        // dispatch request
        try {
            return switch (uri) {
                case "callback" -> {
                    CallbackRequest callbackParam = GsonTool.fromJson(requestBody, CallbackRequest.class);
                    yield adminBiz.callback(callbackParam);
                }
                case "registry" -> {
                    RegistryRequest registryParam = GsonTool.fromJson(requestBody, RegistryRequest.class);
                    yield adminBiz.registry(registryParam);
                }
                case "registryRemove" -> {
                    RegistryRequest registryParam = GsonTool.fromJson(requestBody, RegistryRequest.class);
                    yield adminBiz.registryRemove(registryParam);
                }
                case "addJob" -> {
                    JobAddRequest jobParam = GsonTool.fromJson(requestBody, JobAddRequest.class);
                    yield adminJobBiz.addJob(jobParam);
                }
                case "updateJob" -> {
                    JobUpdateRequest jobParam = GsonTool.fromJson(requestBody, JobUpdateRequest.class);
                    yield adminJobBiz.updateJob(jobParam);
                }
                case "removeJob" -> {
                    JobOperateRequest jobParam = GsonTool.fromJson(requestBody, JobOperateRequest.class);
                    yield adminJobBiz.removeJob(jobParam);
                }
                case "startJob" -> {
                    JobOperateRequest jobParam = GsonTool.fromJson(requestBody, JobOperateRequest.class);
                    yield adminJobBiz.startJob(jobParam);
                }
                case "stopJob" -> {
                    JobOperateRequest jobParam = GsonTool.fromJson(requestBody, JobOperateRequest.class);
                    yield adminJobBiz.stopJob(jobParam);
                }
                case "triggerJob" -> {
                    JobTriggerRequest jobParam = GsonTool.fromJson(requestBody, JobTriggerRequest.class);
                    yield adminJobBiz.triggerJob(jobParam);
                }
                default -> Response.ofFail("invalid request, uri-mapping(" + uri + ") not found.");
            };
        } catch (Exception e) {
            return Response.ofFail("openapi invoke error: " + e.getMessage());
        }

    }

}
