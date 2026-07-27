package com.hk.algorithm.controller;

import com.hk.algorithm.domain.enums.AlgorithmInvocationMode;
import com.hk.algorithm.domain.model.AlgorithmSubmitRequest;
import com.hk.algorithm.domain.model.AlgorithmSubmitResult;
import com.hk.algorithm.service.AlgorithmExecutionApplicationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 算法执行 Feign 内部调用接口。
 *
 * @author hk
 * @date 2026-07-27 20:30:00
 */
@RestController
@RequestMapping("/inner/algorithm/executions")
public class AlgorithmExecutionInternalController {
    /**
     * 算法执行应用服务。
     */
    private final AlgorithmExecutionApplicationService applicationService;

    /**
     * 创建算法执行内部调用接口。
     *
     * @param applicationService 算法执行应用服务
     */
    public AlgorithmExecutionInternalController(AlgorithmExecutionApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    /**
     * 通过 Feign 或内部 HTTP 调用提交算法执行任务。
     *
     * @param request 算法执行提交请求
     * @return 算法执行提交结果
     */
    @PostMapping
    public AlgorithmSubmitResult submit(@Valid @RequestBody AlgorithmSubmitRequest request) {
        request.setInvocationMode(AlgorithmInvocationMode.FEIGN.name());
        return applicationService.submit(request);
    }
}
