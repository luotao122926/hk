package com.hk.integration.controller;

import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.security.annotation.ApiWhitelist;
import com.hk.integration.core.IntegrationOutboundExecutor;
import com.hk.integration.model.request.IntegrationOutboundRequest;
import com.hk.integration.model.response.IntegrationHandleResult;
import com.hk.integration.model.response.IntegrationPullTaskResult;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 主动访问第三方接口统一控制器。
 *
 * @author hk
 * @date 2026-07-27 00:00:00
 */
@RestController
@RequestMapping("/integration/outbound")
@ApiWhitelist
@ConditionalOnProperty(prefix = "hk.integration.controller", name = "enabled", havingValue = "true", matchIfMissing = true)
public class IntegrationOutboundController {
    /**
     * 主动访问第三方接口执行器。
     */
    private final IntegrationOutboundExecutor outboundExecutor;

    /**
     * 创建主动访问第三方接口统一控制器。
     *
     * @param outboundExecutor 主动访问第三方接口执行器
     */
    public IntegrationOutboundController(IntegrationOutboundExecutor outboundExecutor) {
        this.outboundExecutor = outboundExecutor;
    }

    /**
     * 主动拉取第三方接口数据。
     *
     * @param channelCode 第三方系统编码
     * @param apiCode 第三方接口编码
     * @param request 分页请求
     * @return 处理结果
     */
    @PostMapping("/{channelCode}/{apiCode}/pull")
    public AjaxResult pull(
            @PathVariable String channelCode,
            @PathVariable String apiCode,
            @RequestBody(required = false) IntegrationOutboundRequest request) {
        IntegrationHandleResult result = outboundExecutor.execute(channelCode, apiCode, request);
        return AjaxResult.success(result);
    }

    /**
     * 向第三方接口推送数据。
     *
     * @param channelCode 第三方系统编码
     * @param apiCode 第三方接口编码
     * @param request 推送请求
     * @return 推送汇总结果
     */
    @PostMapping("/{channelCode}/{apiCode}/push")
    public AjaxResult push(
            @PathVariable String channelCode,
            @PathVariable String apiCode,
            @RequestBody(required = false) IntegrationOutboundRequest request) {
        IntegrationHandleResult result = outboundExecutor.push(channelCode, apiCode, request);
        return AjaxResult.success(result);
    }

    /**
     * 异步拉取指定第三方系统下全部主动访问接口数据。
     *
     * @param channelCode 第三方系统编码
     * @param request 分页请求
     * @return 异步拉取任务结果
     */
    @PostMapping("/{channelCode}/pull-all")
    public AjaxResult pullAllAsync(
            @PathVariable String channelCode,
            @RequestBody(required = false) IntegrationOutboundRequest request) {
        IntegrationPullTaskResult result = outboundExecutor.executeAllAsync(channelCode, request);
        return AjaxResult.success(result);
    }

    /**
     * 查询异步拉取任务结果。
     *
     * @param taskId 异步拉取任务标识
     * @return 异步拉取任务结果
     */
    @GetMapping("/tasks/{taskId}")
    public AjaxResult taskResult(@PathVariable String taskId) {
        return outboundExecutor.findPullTaskResult(taskId)
                .map(AjaxResult::success)
                .orElseGet(() -> AjaxResult.error("异步拉取任务不存在：" + taskId));
    }
}
