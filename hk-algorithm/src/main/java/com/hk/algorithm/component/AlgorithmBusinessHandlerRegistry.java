package com.hk.algorithm.component;

import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import com.hk.algorithm.domain.enums.AlgorithmInputType;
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
public class AlgorithmBusinessHandlerRegistry {

    /**
     * 按业务类型建立的完整能力索引。
     */
    private final Map<AlgorithmBusinessType, AlgorithmBusinessHandlers> handlers =
            new EnumMap<>(AlgorithmBusinessType.class);

    /**
     * 创建统一算法业务处理器注册中心。
     *
     * @param businessHandlers 所有已注册的算法业务处理器
     */
    public AlgorithmBusinessHandlerRegistry(List<AlgorithmBusinessHandler> businessHandlers) {
        Map<AlgorithmBusinessType, Map<AlgorithmInputType, AlgorithmDataHandler<?>>> dataHandlerMap =
                new EnumMap<>(AlgorithmBusinessType.class);
        Map<AlgorithmBusinessType, AlgorithmFileHandler> fileMap =
                new EnumMap<>(AlgorithmBusinessType.class);
        Map<AlgorithmBusinessType, AlgorithmMessageHandler> messageMap =
                new EnumMap<>(AlgorithmBusinessType.class);
        Map<AlgorithmBusinessType, AlgorithmProcessHandler> processMap =
                new EnumMap<>(AlgorithmBusinessType.class);
        for (AlgorithmBusinessHandler handler : businessHandlers) {
            registerCapabilities(handler, dataHandlerMap, fileMap, messageMap, processMap);
        }
        for (AlgorithmBusinessType businessType : AlgorithmBusinessType.values()) {
            Map<AlgorithmInputType, AlgorithmDataHandler<?>> businessDataHandlers =
                    dataHandlerMap.get(businessType);
            if (businessDataHandlers == null || businessDataHandlers.isEmpty()) {
                throw new ServiceException(businessType.getCode() + " 未注册算法数据处理器");
            }
            handlers.put(businessType, new AlgorithmBusinessHandlers(
                    businessDataHandlers,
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
    public AlgorithmBusinessHandlers getRequired(AlgorithmBusinessType businessType) {
        AlgorithmBusinessHandlers result = handlers.get(businessType);
        if (result == null) {
            throw new ServiceException("未注册算法业务处理器: " + businessType);
        }
        return result;
    }

    /**
     * 根据执行日志获取完整算法能力集合。
     *
     * @param execution 算法执行日志
     * @return 完整算法能力集合
     */
    public AlgorithmBusinessHandlers getRequired(AlgorithmExecutionLog execution) {
        return getRequired(AlgorithmBusinessType.fromCode(execution.getBusinessType()));
    }

    /**
     * 根据业务类型和输入类型获取算法数据处理器。
     *
     * @param businessType 算法业务类型
     * @param inputType    算法输入类型
     * @return 对应算法数据处理器
     */
    public AlgorithmDataHandler<?> getRequiredDataHandler(AlgorithmBusinessType businessType,
                                                            AlgorithmInputType inputType) {
        AlgorithmDataHandler<?> handler = getRequired(businessType).dataHandlers().get(inputType);
        if (handler == null) {
            throw new ServiceException("未注册算法数据处理器: " + inputType + ":" + businessType);
        }
        return handler;
    }

    /**
     * 根据执行日志获取算法数据处理器，历史数据未记录输入类型时按JSON处理。
     *
     * @param execution 算法执行日志
     * @return 对应算法数据处理器
     */
    public AlgorithmDataHandler<?> getRequiredDataHandler(AlgorithmExecutionLog execution) {
        AlgorithmInputType inputType = execution.getInputType() == null
                ? AlgorithmInputType.JSON : AlgorithmInputType.fromCode(execution.getInputType());
        return getRequiredDataHandler(
                AlgorithmBusinessType.fromCode(execution.getBusinessType()), inputType);
    }

    /**
     * 识别单个业务处理器实现的能力接口并注册到对应索引。
     *
     * @param handler         待识别的算法业务处理器
     * @param dataHandlers    数据处理器索引
     * @param fileHandlers    文件处理器索引
     * @param messageHandlers 消息处理器索引
     * @param processHandlers 进程处理器索引
     */
    private void registerCapabilities(
            AlgorithmBusinessHandler handler,
            Map<AlgorithmBusinessType, Map<AlgorithmInputType, AlgorithmDataHandler<?>>> dataHandlers,
            Map<AlgorithmBusinessType, AlgorithmFileHandler> fileHandlers,
            Map<AlgorithmBusinessType, AlgorithmMessageHandler> messageHandlers,
            Map<AlgorithmBusinessType, AlgorithmProcessHandler> processHandlers) {
        if (handler instanceof AlgorithmDataHandler<?> dataHandler) {
            registerDataHandler(dataHandlers, dataHandler);
        }
        if (handler instanceof AlgorithmFileHandler fileHandler) {
            register(fileHandlers, handler.getBusinessType(), fileHandler, "算法文件处理器");
        }
        if (handler instanceof AlgorithmMessageHandler messageHandler) {
            register(messageHandlers, handler.getBusinessType(), messageHandler, "算法消息处理器");
        }
        if (handler instanceof AlgorithmProcessHandler processHandler) {
            register(processHandlers, handler.getBusinessType(), processHandler, "算法进程处理器");
        }
    }

    /**
     * 将算法数据处理器注册到业务类型和输入类型二级索引。
     *
     * @param handlers 数据处理器索引
     * @param handler  待注册的数据处理器
     */
    private void registerDataHandler(
            Map<AlgorithmBusinessType, Map<AlgorithmInputType, AlgorithmDataHandler<?>>> handlers,
            AlgorithmDataHandler<?> handler) {
        Map<AlgorithmInputType, AlgorithmDataHandler<?>> businessHandlers =
                handlers.computeIfAbsent(handler.getBusinessType(),
                        ignored -> new EnumMap<>(AlgorithmInputType.class));
        AlgorithmDataHandler<?> previous = businessHandlers.put(handler.getInputType(), handler);
        if (previous != null) {
            throw new ServiceException("算法数据处理器重复注册: "
                    + handler.getInputType() + ":" + handler.getBusinessType());
        }
    }

    /**
     * 将单一能力处理器注册到业务类型索引。
     *
     * @param handlers     处理器索引
     * @param businessType 算法业务类型
     * @param handler      待注册处理器
     * @param handlerName  处理器名称
     * @param <T>          处理器类型
     */
    private <T> void register(Map<AlgorithmBusinessType, T> handlers,
                              AlgorithmBusinessType businessType,
                              T handler,
                              String handlerName) {
        T previous = handlers.put(businessType, handler);
        if (previous != null) {
            throw new ServiceException(handlerName + "重复注册: " + businessType);
        }
    }

    /**
     * 获取指定业务类型的必需处理器。
     *
     * @param values        处理器索引
     * @param businessType  业务类型
     * @param componentName 处理器名称
     * @param <T>           业务处理器类型
     * @return 对应业务处理器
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
