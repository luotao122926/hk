package com.hk.workflow.domain.exception;

/**
 * 提交请求幂等键重复的事务控制异常。
 *
 * @author hk
 * @date 2026-09-28 12:08:12
 */
public class DuplicateRequestIdException extends RuntimeException {

    /**
     * 创建幂等键重复异常。
     *
     * @param cause 数据库唯一键异常
     */
    public DuplicateRequestIdException(Throwable cause) {
        super("工作流提交请求已处理", cause);
    }
}
