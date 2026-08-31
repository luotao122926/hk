package com.hk.algorithm.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.algorithm.component.AlgorithmDataHandler;
import com.hk.common.core.exception.ServiceException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * 算法业务输入绑定与参数校验公共组件。
 *
 * @author hk
 * @date 2026-08-14 13:30:00
 */
@Component
public class AlgorithmDataBinder {

    /**
     * JSON数据转换器。
     */
    private final ObjectMapper objectMapper;

    /**
     * 业务请求参数校验器。
     */
    private final Validator validator;

    /**
     * 创建算法业务输入绑定与校验组件。
     *
     * @param objectMapper JSON数据转换器
     * @param validator    业务请求参数校验器
     */
    public AlgorithmDataBinder(ObjectMapper objectMapper, Validator validator) {
        this.objectMapper = objectMapper;
        this.validator = validator;
    }

    /**
     * 按业务数据处理器声明的类型绑定并校验请求数据，供任务提交入口使用。
     *
     * @param businessData 原始业务请求数据
     * @param dataHandler  当前算法输入处理器
     * @param <P>          业务请求数据类型
     * @return 绑定并校验后的业务请求数据
     */
    public <P> P bindAndValidate(JsonNode businessData, AlgorithmDataHandler<P> dataHandler) {
        P request = bind(businessData, dataHandler);
        Set<ConstraintViolation<P>> violations = validator.validate(request);
        if (!violations.isEmpty()) {
            String message = violations.stream()
                    .map(item -> item.getPropertyPath() + " " + item.getMessage())
                    .sorted()
                    .collect(Collectors.joining("; "));
            throw new ServiceException("算法业务数据校验失败: " + message);
        }
        return request;
    }

    /**
     * 按业务数据处理器声明的类型绑定请求数据，供消息消费入口使用。
     * 提交阶段已完成参数校验，消费端只做类型转换，避免重复校验。
     *
     * @param businessData 原始业务请求数据
     * @param dataHandler  当前算法输入处理器
     * @param <P>          业务请求数据类型
     * @return 绑定后的业务请求数据
     */
    public <P> P bind(JsonNode businessData, AlgorithmDataHandler<P> dataHandler) {
        if (businessData == null || businessData.isNull()) {
            throw new ServiceException("算法业务数据不能为空");
        }
        try {
            return objectMapper.convertValue(businessData, dataHandler.getRequestType());
        } catch (IllegalArgumentException exception) {
            throw new ServiceException("算法业务数据类型转换失败: " + exception.getMessage());
        }
    }
}
