package com.hk.algorithm.component;

import com.hk.algorithm.config.AlgorithmExecutionProperties;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import com.hk.common.core.exception.ServiceException;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * 按业务类型统一管理算法数据、文件、消息和进程能力。
 *
 * @author hk
 * @date 2026-07-29 11:30:00
 */
@Component
public class AlgorithmBusinessComponentRegistry {

    /**
     * 按业务类型建立的完整能力索引。
     */
    private final Map<AlgorithmBusinessType, AlgorithmBusinessComponents> components =
            new EnumMap<>(AlgorithmBusinessType.class);

    /**
     * 创建统一算法业务组件注册中心。
     *
     * @param dataHandlers    算法数据处理器列表
     * @param fileHandlers    算法文件处理器列表
     * @param messageHandlers 算法消息处理器列表
     * @param processHandlers 算法进程处理器列表
     * @param properties      算法执行配置
     */
    public AlgorithmBusinessComponentRegistry(List<AlgorithmDataHandler<?>> dataHandlers,
                                              List<AlgorithmFileHandler> fileHandlers,
                                              List<AlgorithmMessageHandler> messageHandlers,
                                              List<AlgorithmProcessHandler> processHandlers,
                                              AlgorithmExecutionProperties properties) {
        Map<AlgorithmBusinessType, AlgorithmDataHandler<?>> dataMap = index(dataHandlers,
                "算法数据处理器");
        Map<AlgorithmBusinessType, AlgorithmFileHandler> fileMap = index(fileHandlers, "算法文件处理器");
        Map<AlgorithmBusinessType, AlgorithmMessageHandler> messageMap = index(messageHandlers,
                "算法消息处理器");
        Map<AlgorithmBusinessType, AlgorithmProcessHandler> processMap = index(processHandlers,
                "算法进程处理器");
        for (String configuredBusinessType : properties.getBusinessTypes().keySet()) {
            AlgorithmBusinessType.fromCode(configuredBusinessType);
        }
        for (AlgorithmBusinessType businessType : AlgorithmBusinessType.values()) {
            AlgorithmExecutionProperties.BusinessPolicy policy =
                    properties.getRequiredBusinessPolicy(businessType.getCode());
            properties.getRequiredDefinition(policy.getAlgorithmCode());
            components.put(businessType, new AlgorithmBusinessComponents(
                    required(dataMap, businessType, "算法数据处理器"),
                    required(fileMap, businessType, "算法文件处理器"),
                    required(messageMap, businessType, "算法消息处理器"),
                    required(processMap, businessType, "算法进程处理器")));
        }
    }

    /**
     * 根据业务类型获取完整算法能力集合。
     *
     * @param businessType 算法业务类型
     * @return 完整算法能力集合
     */
    public AlgorithmBusinessComponents getRequired(AlgorithmBusinessType businessType) {
        AlgorithmBusinessComponents result = components.get(businessType);
        if (result == null) {
            throw new ServiceException("未注册算法业务组件: " + businessType);
        }
        return result;
    }

    /**
     * 根据执行日志获取完整算法能力集合。
     *
     * @param execution 算法执行日志
     * @return 完整算法能力集合
     */
    public AlgorithmBusinessComponents getRequired(AlgorithmExecutionLog execution) {
        AlgorithmBusinessComponents result = getRequired(
                AlgorithmBusinessType.fromCode(execution.getBusinessType()));
        if (!result.dataHandler().getBusinessType().getCode().equals(execution.getBusinessType())) {
            throw new ServiceException("算法业务组件与执行日志不匹配: " + execution.getExecutionId());
        }
        return result;
    }

    /**
     * 将同类业务组件建立为业务类型索引。
     *
     * @param values        同类业务组件列表
     * @param componentName 组件名称
     * @param <T>           业务组件类型
     * @return 按业务类型建立的组件索引
     */
    private <T extends AlgorithmBusinessComponent> Map<AlgorithmBusinessType, T> index(
            List<T> values, String componentName) {
        Map<AlgorithmBusinessType, T> result = new EnumMap<>(AlgorithmBusinessType.class);
        for (T value : values) {
            T previous = result.put(value.getBusinessType(), value);
            if (previous != null) {
                throw new ServiceException(componentName + "重复注册: " + value.getBusinessType());
            }
        }
        return result;
    }

    /**
     * 获取指定业务类型的必需组件。
     *
     * @param values        组件索引
     * @param businessType  业务类型
     * @param componentName 组件名称
     * @param <T>           业务组件类型
     * @return 对应业务组件
     */
    private <T> T required(Map<AlgorithmBusinessType, T> values,
                           AlgorithmBusinessType businessType,
                           String componentName) {
        T value = values.get(businessType);
        if (value == null) {
            throw new ServiceException(businessType.getCode() + " 未注册" + componentName);
        }
        return value;
    }
}
