package com.hk.algorithm.constant;

/**
 * 算法消息业务常量。
 *
 * @author hk
 * @date 2026-07-28 10:16:46
 */
public final class AlgorithmMessageConstants {
    /**
     * 算法输入组装消息业务类型。
     */
    public static final String BUSINESS_TYPE = "ALGORITHM_EXECUTION";
    /**
     * 算法输入组装消息主题。
     */
    public static final String TOPIC = "algorithm-lifecycle";
    /**
     * 算法输入组装消息消费者编码。
     */
    public static final String CONSUMER = "algorithm-lifecycle-consumer";
    /**
     * 算法解析提醒业务类型。
     */
    public static final String NOTIFY_BUSINESS_TYPE = "ALGORITHM_PARSE_NOTIFY";
    /**
     * 算法解析提醒主题。
     */
    public static final String NOTIFY_TOPIC = "algorithm-parse-notify";

    /**
     * 禁止实例化算法消息常量类。
     */
    private AlgorithmMessageConstants() {
    }
}
