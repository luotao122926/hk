package com.hk.workflow.domain.exception;

/**
 * 不同提交请求竞争同一申请轮次时使用的事务控制异常。
 *
 * @author hk
 * @date 2026-09-28 12:08:12
 */
public class DuplicateSubmissionRoundException extends RuntimeException {

    /**
     * 创建申请轮次冲突异常。
     *
     * @param cause 数据库唯一键冲突
     */
    public DuplicateSubmissionRoundException(Throwable cause) {
        super(cause);
    }
}
