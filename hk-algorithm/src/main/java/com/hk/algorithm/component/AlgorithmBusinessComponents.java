package com.hk.algorithm.component;

/**
 * 单个业务类型需要的完整算法能力集合。
 *
 * @param application 算法提交和终止入口
 * @param fileHandler 算法文件处理器
 * @param messageHandler 算法消息处理器
 * @param processHandler 算法进程处理器
 * @author hk
 * @date 2026-07-29 11:30:00
 */
public record AlgorithmBusinessComponents(
        AlgorithmBusinessApplication application,
        AlgorithmFileHandler fileHandler,
        AlgorithmMessageHandler messageHandler,
        AlgorithmProcessHandler processHandler) {
}
