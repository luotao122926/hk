package com.hk.algorithm.component;

import com.hk.algorithm.domain.enums.AlgorithmInputType;

import java.util.Map;

/**
 * 单个业务类型需要的完整算法能力集合。
 *
 * @param dataHandlers   按输入类型索引的数据处理器
 * @param fileHandler    算法文件处理器
 * @param messageHandler 算法消息处理器
 * @param processHandler 算法进程处理器
 * @author hk
 * @date 2026-07-29 11:30:00
 */
public record AlgorithmBusinessHandlers(
        Map<AlgorithmInputType, AlgorithmDataHandler<?>> dataHandlers,
        AlgorithmFileHandler fileHandler,
        AlgorithmMessageHandler messageHandler,
        AlgorithmProcessHandler processHandler) {

    /**
     * 固化当前业务类型的数据处理器索引，避免注册完成后被外部修改。
     */
    public AlgorithmBusinessHandlers {
        dataHandlers = Map.copyOf(dataHandlers);
    }
}
