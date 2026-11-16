package com.hk.algorithm.domain.enums;

/**
 * 算法解析消息提示类型。
 *
 * @author hk
 * @date 2026-07-27 17:00:00
 */
public enum AlgorithmMessagePromptType {

    /**
     * 根据解析结果自动选择提示类型。
     */
    AUTO,

    /**
     * 普通信息提示。
     */
    INFO,

    /**
     * 成功信息提示。
     */
    SUCCESS,

    /**
     * 警告信息提示。
     */
    WARNING,

    /**
     * 错误信息提示。
     */
    ERROR
}
