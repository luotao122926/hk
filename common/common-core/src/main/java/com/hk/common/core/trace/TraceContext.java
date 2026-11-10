package com.hk.common.core.trace;

import org.slf4j.MDC;

import java.util.UUID;

/**
 * 统一管理链路编号及其线程作用域，不传递认证和租户上下文。
 *
 * @author hk
 * @date 2026-11-10 16:00:00
 */
public final class TraceContext {

    /**
     * 日志上下文与响应式上下文共用的链路编号键。
     */
    public static final String TRACE_ID = "traceId";

    /**
     * 禁止实例化链路工具。
     */
    private TraceContext() {
    }

    /**
     * 创建不包含分隔符的链路编号。
     *
     * @return 新的链路编号
     */
    public static String generate() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 校验来自请求或消息的编号，拒绝超长及非规范内容。
     *
     * @param value 待校验编号
     * @return 是否为规范编号
     */
    public static boolean isValid(String value) {
        return value != null && value.matches("[0-9a-f]{32}");
    }

    /**
     * 沿用合法编号，否则创建新编号。
     *
     * @param value 外部编号
     * @return 可使用的链路编号
     */
    public static String resolve(String value) {
        return isValid(value) ? value : generate();
    }

    /**
     * 获取当前线程的合法链路编号。
     *
     * @return 编号，不存在时为空
     */
    public static String current() {
        String value = MDC.get(TRACE_ID);
        return isValid(value) ? value : null;
    }

    /**
     * 创建作用域，关闭时恢复原编号，适用于嵌套调用和调用者执行策略。
     *
     * @param value 当前作用域编号，空值表示清除当前编号
     * @return 必须关闭的作用域
     */
    public static Scope open(String value) {
        String previous = MDC.get(TRACE_ID);
        set(value);
        return () -> set(previous);
    }

    /**
     * 捕获提交时的编号并包装任务，保证任务结束后恢复执行线程上下文。
     *
     * @param task 待执行任务
     * @return 包装后的任务
     */
    public static Runnable wrap(Runnable task) {
        String captured = current();
        return () -> {
            try (Scope ignored = open(captured)) {
                task.run();
            }
        };
    }

    /**
     * 仅修改链路编号，保留其他组件的日志上下文。
     *
     * @param value 编号，为空时删除
     */
    private static void set(String value) {
        if (value == null) {
            MDC.remove(TRACE_ID);
        } else {
            MDC.put(TRACE_ID, value);
        }
    }

    /**
     * 无受检异常的链路作用域。
     *
     * @author hk
     * @date 2026-11-10 16:00:00
     */
    @FunctionalInterface
    public interface Scope extends AutoCloseable {

        /**
         * 恢复进入作用域前的日志编号。
         */
        @Override
        void close();
    }
}
