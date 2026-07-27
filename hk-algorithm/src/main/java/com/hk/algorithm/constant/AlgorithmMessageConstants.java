package com.hk.algorithm.constant;

/**
 * 算法消息业务常量。
 *
 * @author hk
 * @date 2026-07-27 18:40:00
 */
public final class AlgorithmMessageConstants {
    /**
     * 算法执行提交消息业务类型。
     */
    public static final String SUBMIT_BUSINESS_TYPE = "ALGORITHM_SUBMIT";
    /**
     * 算法执行提交消息主题。
     */
    public static final String SUBMIT_TOPIC = "algorithm-execution-submit";
    /**
     * 算法执行提交消息消费者编码。
     */
    public static final String SUBMIT_CONSUMER = "algorithm-submit-consumer";
    /**
     * 算法调度唤醒业务类型。
     */
    public static final String DISPATCH_BUSINESS_TYPE = "ALGORITHM_DISPATCH";
    /**
     * 算法调度唤醒主题。
     */
    public static final String DISPATCH_TOPIC = "algorithm-execution-wakeup";
    /**
     * 算法调度唤醒消费者编码。
     */
    public static final String DISPATCH_CONSUMER = "algorithm-dispatch-consumer";
    /**
     * 算法完成事件业务类型。
     */
    public static final String COMPLETION_BUSINESS_TYPE = "ALGORITHM_COMPLETED";
    /**
     * 算法完成事件主题。
     */
    public static final String COMPLETION_TOPIC = "algorithm-execution-completed";
    /**
     * 算法完成事件消费者编码。
     */
    public static final String COMPLETION_CONSUMER = "algorithm-result-consumer";
    /**
     * 算法解析提醒业务类型。
     */
    public static final String NOTIFY_BUSINESS_TYPE = "ALGORITHM_PARSE_NOTIFY";
    /**
     * 算法解析提醒主题。
     */
    public static final String NOTIFY_TOPIC = "algorithm-parse-notify";

    private AlgorithmMessageConstants() {
    }
}
