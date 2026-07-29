package com.hk.algorithm.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.hk.algorithm.component.AlgorithmBusinessComponentRegistry;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.model.AlgorithmSubmitRequest;
import com.hk.algorithm.domain.model.AlgorithmSubmitResult;
import org.springframework.stereotype.Service;

/**
 * 算法执行应用路由服务，按业务类型转发提交和终止请求。
 *
 * @author hk
 * @date 2026-07-29 12:30:00
 */
@Service
public class AlgorithmExecutionApplicationService {

    /**
     * 算法业务组件注册中心。
     */
    private final AlgorithmBusinessComponentRegistry componentRegistry;

    /**
     * 算法执行状态服务。
     */
    private final AlgorithmExecutionStateService stateService;

    /**
     * 创建算法执行应用路由服务。
     *
     * @param componentRegistry 算法业务组件注册中心
     * @param stateService 算法执行状态服务
     */
    public AlgorithmExecutionApplicationService(AlgorithmBusinessComponentRegistry componentRegistry,
                                                AlgorithmExecutionStateService stateService) {
        this.componentRegistry = componentRegistry;
        this.stateService = stateService;
    }

    /**
     * 按请求业务类型提交新的算法执行任务。
     *
     * @param request 算法执行提交请求
     * @return 算法提交结果
     */
    public AlgorithmSubmitResult submit(AlgorithmSubmitRequest<JsonNode> request) {
        return componentRegistry.getRequired(request.getBusinessType())
                .application().submit(request.getBusinessData());
    }

    /**
     * 按执行日志记录的业务类型终止算法执行任务。
     *
     * @param executionId 执行日志主键
     * @return 是否成功修改执行状态
     */
    public boolean terminate(Long executionId) {
        AlgorithmExecutionLog execution = stateService.getRequired(executionId);
        return componentRegistry.getRequired(execution).application().terminate(executionId);
    }
}
