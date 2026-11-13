package com.hk.integration.controller;

import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.security.web.annotation.ApiWhitelist;
import com.hk.integration.core.IntegrationExecutor;
import com.hk.integration.model.request.IntegrationOutboundRequest;
import com.hk.integration.model.response.IntegrationHandleResult;
import com.hk.integration.model.response.IntegrationPullTaskResult;
import org.springframework.web.bind.annotation.*;

/**
 * 主动访问第三方接口统一控制器。
 *
 * @author hk
 * @date 2026-07-27 00:00:00
 */
@RestController
@RequestMapping("/outbound")
public class IntegrationOutboundController {
    /**
     * 主动访问第三方接口执行器。
     */
    private final IntegrationExecutor integrationExecutor;

    /**
     * 创建主动访问第三方接口统一控制器。
     *
     * @param integrationExecutor 第三方接口统一执行器
     */
    public IntegrationOutboundController(IntegrationExecutor integrationExecutor) {
        this.integrationExecutor = integrationExecutor;
    }

    /**
     * 主动拉取第三方接口数据。
     *
     * @param channelCode 第三方系统编码
     * @param apiCode     第三方接口编码
     * @param request     分页请求
     * @return 处理结果
     */
    @ApiWhitelist
    @PostMapping("/pull/{channelCode}/{apiCode}")
    public AjaxResult<IntegrationHandleResult> pull(
            @PathVariable String channelCode,
            @PathVariable String apiCode,
            @RequestBody(required = false) IntegrationOutboundRequest request) {
        IntegrationHandleResult result = integrationExecutor.execute(channelCode, apiCode, request);
        return AjaxResult.success(result);
    }

    /**
     * 向第三方接口推送数据。
     *
     * @param channelCode 第三方系统编码
     * @param apiCode     第三方接口编码
     * @param request     推送请求
     * @return 推送汇总结果
     */
    @PostMapping("/push/{channelCode}/{apiCode}")
    public AjaxResult<IntegrationHandleResult> push(
            @PathVariable String channelCode,
            @PathVariable String apiCode,
            @RequestBody(required = false) IntegrationOutboundRequest request) {
        IntegrationHandleResult result = integrationExecutor.push(channelCode, apiCode, request);
        return AjaxResult.success(result);
    }

    /**
     * 异步拉取指定第三方系统下全部主动访问接口数据。
     *
     * @param channelCode 第三方系统编码
     * @param request     分页请求
     * @return 异步拉取任务结果
     */
    @PostMapping("/pullAllAsync/{channelCode}")
    public AjaxResult<IntegrationPullTaskResult> pullAllAsync(
            @PathVariable String channelCode,
            @RequestBody(required = false) IntegrationOutboundRequest request) {
        IntegrationPullTaskResult result = integrationExecutor.executeAllAsync(channelCode, request);
        return AjaxResult.success(result);
    }

    /**
     * 查询异步拉取任务结果。
     *
     * @param taskId 异步拉取任务标识
     * @return 异步拉取任务结果
     */
    @GetMapping("/taskResult/{taskId}")
    public AjaxResult<IntegrationPullTaskResult> taskResult(@PathVariable String taskId) {
        return integrationExecutor.findPullTaskResult(taskId)
                .map(AjaxResult::<IntegrationPullTaskResult>success)
                .orElseGet(() -> AjaxResult.<IntegrationPullTaskResult>error("异步拉取任务不存在：" + taskId));
    }
}
