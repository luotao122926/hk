package com.hk.workflow.service.approval.strategy;

import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.core.command.WorkflowTaskActionCommand;
import com.hk.workflow.core.enums.WorkflowAction;

import java.util.Set;

/**
 * 工作流任务动作策略，声明动作并在统一事务内执行对应引擎操作。
 *
 * @author hk
 * @date 2026-10-13 15:06:19
 */
public interface WorkflowTaskActionStrategy {

    /**
     * 声明本策略支持的动作，用于自动注册。
     *
     * @return 非空且不可变的动作集合
     */
    Set<WorkflowAction> supportedActions();

    /**
     * 在读取申请和写入幂等屏障前校验动作专属参数。
     *
     * @param command 已通过基础参数校验的任务命令
     * @throws ServiceException 动作专属参数不合法时抛出
     */
    default void validate(WorkflowTaskActionCommand command) {
    }

    /**
     * 在执行器完成权限、版本和幂等校验后执行引擎操作。
     *
     * @param command           已校验的任务动作命令
     * @param processInstanceId 申请发布的流程实例标识
     * @throws ServiceException 引擎操作不满足业务条件时抛出
     */
    void execute(WorkflowTaskActionCommand command, String processInstanceId);
}
