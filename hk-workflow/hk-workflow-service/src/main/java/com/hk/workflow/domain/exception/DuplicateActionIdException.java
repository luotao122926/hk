package com.hk.workflow.domain.exception;

/**
 * 审批动作幂等键重复的事务控制异常。
 *
 * @author hk
 * @date 2026-09-28 12:08:12
 */
public class DuplicateActionIdException extends RuntimeException {

    /**
     * 创建审批动作幂等键重复异常。
     *
     * @param cause 数据库唯一键异常
     */
    public DuplicateActionIdException(Throwable cause) {
        super("工作流审批动作已处理", cause);
    }
}
