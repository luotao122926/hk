package com.hk.message.remote;

import com.hk.common.core.domain.R;

/**
 * 消息远程调用响应校验工具。
 *
 * @author hk
 * @date 2026-07-30 13:15:00
 */
final class RemoteMessageResponseValidator {

    /**
     * 禁止创建消息远程调用响应校验工具实例。
     */
    private RemoteMessageResponseValidator() {
    }

    /**
     * 校验远程调用成功并返回响应数据。
     *
     * @param response  远程调用响应
     * @param operation 操作说明
     * @param <T>       响应数据类型
     * @return 响应数据，业务允许为空时可返回空
     */
    static <T> T requireData(R<T> response, String operation) {
        if (response == null) {
            throw new IllegalStateException(operation + "失败：System 服务未返回响应");
        }
        if (!R.isSuccess(response)) {
            throw new IllegalStateException(operation + "失败：" + safeMessage(response.getMsg()));
        }
        return response.getData();
    }

    /**
     * 校验远程调用成功且业务结果为 true。
     *
     * @param response  远程调用响应
     * @param operation 操作说明
     */
    static void requireTrue(R<Boolean> response, String operation) {
        Boolean result = requireData(response, operation);
        if (!Boolean.TRUE.equals(result)) {
            throw new IllegalStateException(operation + "失败：System 服务未完成数据库操作");
        }
    }

    /**
     * 获取非空的远程异常说明。
     *
     * @param message 原始异常说明
     * @return 非空异常说明
     */
    private static String safeMessage(String message) {
        return message == null || message.isBlank() ? "未知错误" : message;
    }
}
