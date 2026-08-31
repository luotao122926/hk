package com.hk.algorithm.support;

import com.hk.algorithm.domain.enums.AlgorithmMessageScene;

import java.util.Locale;

/**
 * 算法执行公共消息与说明文本工具。
 *
 * @author hk
 * @date 2026-08-14 14:30:00
 */
public final class AlgorithmMessageSupport {

    /**
     * 执行日志允许记录的最大说明长度。
     */
    private static final int MAX_MESSAGE_LENGTH = 2000;

    /**
     * 禁止实例化算法消息工具类。
     */
    private AlgorithmMessageSupport() {
    }

    /**
     * 截断执行日志允许记录的异常或结果说明。
     *
     * @param message 原始说明
     * @return 截断后的说明
     */
    public static String trim(String message) {
        return message == null || message.length() <= MAX_MESSAGE_LENGTH
                ? message : message.substring(0, MAX_MESSAGE_LENGTH);
    }

    /**
     * 生成可重复计算的算法生命周期消息标识。
     *
     * @param executionId 执行日志主键
     * @param scene       消息场景
     * @return 消息唯一标识
     */
    public static String messageId(Long executionId, AlgorithmMessageScene scene) {
        return "algorithm:" + executionId + ":" + scene.name();
    }
}
