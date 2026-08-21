package com.hk.algorithm.component;

/**
 * 单个业务类型需要的完整算法能力集合。
 *
 * @param dataHandler    算法输入和输出数据处理器
 * @param fileHandler    算法文件处理器
 * @param messageHandler 算法消息处理器
 * @param processHandler 算法进程处理器
 * @author hk
 * @date 2026-07-29 11:30:00
 */
public record AlgorithmBusinessComponents(
        AlgorithmDataHandler<?> dataHandler,
        AlgorithmFileHandler fileHandler,
        AlgorithmMessageHandler messageHandler,
        AlgorithmProcessHandler processHandler) {
}
