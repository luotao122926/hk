package com.hk.algorithm.component.ap;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.algorithm.config.AlgorithmExecutionProperties;
import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import com.hk.algorithm.mapper.AlgorithmExecutionLogMapper;
import com.hk.algorithm.service.AbstractAlgorithmExecutionApplicationService;
import com.hk.algorithm.service.AlgorithmExecutionCoordinator;
import com.hk.algorithm.service.AlgorithmExecutionStateService;
import jakarta.validation.Validator;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

/**
 * AP 业务算法执行应用服务。
 *
 * @author hk
 * @date 2026-07-29 14:50:00
 */
@Component
public class ApAlgorithmBusinessApplication
        extends AbstractAlgorithmExecutionApplicationService<JsonNode> {

    /**
     * 创建 AP 业务算法执行应用服务。
     *
     * @param objectMapper JSON 数据转换器
     * @param validator 请求参数校验器
     * @param properties 算法执行配置
     * @param executionMapper 算法执行日志数据访问接口
     * @param stateService 算法执行状态服务
     * @param messageHandler AP 业务消息处理器
     * @param executionCoordinatorProvider 算法执行统一协调器提供器
     */
    public ApAlgorithmBusinessApplication(ObjectMapper objectMapper,
                                          Validator validator,
                                          AlgorithmExecutionProperties properties,
                                          AlgorithmExecutionLogMapper executionMapper,
                                          AlgorithmExecutionStateService stateService,
                                          ApAlgorithmMessageHandler messageHandler,
                                          ObjectProvider<AlgorithmExecutionCoordinator>
                                                  executionCoordinatorProvider) {
        super(objectMapper.getTypeFactory().constructType(JsonNode.class), objectMapper, validator,
                properties, executionMapper, stateService, messageHandler, executionCoordinatorProvider);
    }

    /**
     * 获取当前应用支持的业务类型。
     *
     * @return AP 业务类型
     */
    @Override
    public AlgorithmBusinessType getBusinessType() {
        return AlgorithmBusinessType.AP;
    }
}
