package com.hk.workflow.flowable.strategy;

import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.core.command.WorkflowTaskActionCommand;
import com.hk.workflow.core.enums.WorkflowAction;
import com.hk.workflow.service.approval.strategy.WorkflowTaskActionFactory;
import com.hk.workflow.service.approval.strategy.WorkflowTaskActionStrategy;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.runtime.ChangeActivityStateBuilder;
import org.flowable.task.api.Task;
import org.flowable.task.api.TaskQuery;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/**
 * Flowable 动作策略的自动注册、参数校验及引擎调用测试。
 *
 * @author hk
 * @date 2026-10-13 14:52:14
 */
class FlowableTaskActionStrategyTest {

    private TaskService tasks;
    private RuntimeService runtime;
    private WorkflowTaskActionFactory factory;

    /**
     * 用于验证真实组件扫描和策略集合注入的 Spring 上下文。
     */
    private AnnotationConfigApplicationContext spring;

    /**
     * 扫描真实策略组件，确认注册不依赖手工动作映射。
     */
    @BeforeEach
    void setUp() {
        tasks = mock(TaskService.class);
        runtime = mock(RuntimeService.class);
        spring = new AnnotationConfigApplicationContext();
        spring.registerBean(TaskService.class, () -> tasks);
        spring.registerBean(RuntimeService.class, () -> runtime);
        spring.register(WorkflowTaskActionFactory.class);
        spring.scan("com.hk.workflow.flowable.strategy");
        spring.refresh();
        factory = spring.getBean(WorkflowTaskActionFactory.class);
    }

    /**
     * 关闭测试上下文，释放组件资源。
     */
    @AfterEach
    void tearDown() {
        spring.close();
    }

    /**
     * 验证全部已定义动作调用正确的引擎接口，并保持原有变量及目标参数。
     *
     * @param action 当前任务动作
     */
    @ParameterizedTest
    @EnumSource(WorkflowAction.class)
    void shouldRegisterAndExecuteEngineAction(WorkflowAction action) {
        assertEquals(5, spring.getBeansOfType(WorkflowTaskActionStrategy.class).size());
        WorkflowTaskActionCommand command = command(action, "starter", List.of("10"));
        WorkflowTaskActionStrategy strategy = factory.require(action);
        strategy.validate(command);
        boolean returned = Set.of(WorkflowAction.RETURN_TO_STARTER, WorkflowAction.RETURN_TO_NODE,
                WorkflowAction.REJECT_RETURN).contains(action);
        TaskQuery query = null;
        ChangeActivityStateBuilder builder = null;
        if (returned) {
            query = mock(TaskQuery.class, RETURNS_SELF);
            builder = mock(ChangeActivityStateBuilder.class, RETURNS_SELF);
            Task task = mock(Task.class);
            when(tasks.createTaskQuery()).thenReturn(query);
            when(query.singleResult()).thenReturn(task);
            when(task.getTaskDefinitionKey()).thenReturn("approve");
            when(runtime.createChangeActivityStateBuilder()).thenReturn(builder);
        }

        strategy.execute(command, "process-1");

        switch (action) {
            case APPROVE -> {
                verify(tasks).complete("task-1", Map.of("workflowDecision", "APPROVE"));
            }
            case REJECT_END -> {
                verify(tasks).complete("task-1", Map.of("workflowDecision", "REJECT"));
            }
            case RETURN_TO_STARTER, RETURN_TO_NODE, REJECT_RETURN -> {
                verify(tasks).createTaskQuery();
                verify(query).processInstanceId("process-1");
                verify(query).active();
                verify(query).singleResult();
                verify(runtime).createChangeActivityStateBuilder();
                verify(builder).processInstanceId("process-1");
                verify(builder).moveActivityIdTo("approve", "starter");
                verify(builder).changeState();
                verifyNoMoreInteractions(query, builder);
            }
            case TRANSFER -> {
                verify(tasks).setAssignee("task-1", "10");
            }
            case DELEGATE -> {
                verify(tasks).delegateTask("task-1", "10");
            }
            case RESOLVE_DELEGATION -> {
                verify(tasks).resolveTask("task-1", Map.of());
            }
        }
        verifyNoMoreInteractions(tasks, runtime);
    }

    /**
     * 验证所有退回策略拒绝缺失或空白目标节点。
     *
     * @param action 退回动作
     */
    @ParameterizedTest
    @EnumSource(value = WorkflowAction.class, names = {"RETURN_TO_STARTER", "RETURN_TO_NODE", "REJECT_RETURN"})
    void shouldRejectReturnWithoutTarget(WorkflowAction action) {
        WorkflowTaskActionStrategy strategy = factory.require(action);
        assertThrows(ServiceException.class, () -> strategy.validate(command(action, null, List.of())));
        assertThrows(ServiceException.class, () -> strategy.validate(command(action, " ", List.of())));
        verifyNoInteractions(tasks, runtime);
    }

    /**
     * 验证转办及委派必须指定且只指定一个目标用户。
     *
     * @param action 转办或委派动作
     */
    @ParameterizedTest
    @EnumSource(value = WorkflowAction.class, names = {"TRANSFER", "DELEGATE"})
    void shouldRejectInvalidTargetUserCount(WorkflowAction action) {
        WorkflowTaskActionStrategy strategy = factory.require(action);
        assertThrows(ServiceException.class, () -> strategy.validate(command(action, null, List.of())));
        assertThrows(ServiceException.class, () -> strategy.validate(command(action, null, List.of("10", "11"))));
        verifyNoInteractions(tasks, runtime);
    }

    /**
     * 验证没有活动任务时保留原有退回错误，不执行活动迁移。
     */
    @Test
    void shouldRejectReturnWithoutActiveTask() {
        TaskQuery query = mock(TaskQuery.class, RETURNS_SELF);
        when(tasks.createTaskQuery()).thenReturn(query);

        ServiceException exception = assertThrows(ServiceException.class,
                () -> factory.require(WorkflowAction.RETURN_TO_NODE).execute(
                        command(WorkflowAction.RETURN_TO_NODE, "starter", List.of()), "process-1"));

        assertEquals("当前流程没有可退回的活动任务", exception.getMessage());
        verifyNoInteractions(runtime);
    }

    /**
     * 验证重复声明同一动作的策略不能注册。
     */
    @Test
    void shouldRejectDuplicateRegistration() {
        WorkflowTaskActionStrategy strategy = factory.require(WorkflowAction.APPROVE);
        assertThrows(IllegalStateException.class, () -> new WorkflowTaskActionFactory(List.of(strategy, strategy)));
    }

    /**
     * 验证未声明动作的策略不能注册。
     */
    @Test
    void shouldRejectStrategyWithoutActions() {
        WorkflowTaskActionStrategy strategy = mock(WorkflowTaskActionStrategy.class);
        when(strategy.supportedActions()).thenReturn(Set.of());
        assertThrows(IllegalStateException.class, () -> new WorkflowTaskActionFactory(List.of(strategy)));
    }

    /**
     * 验证未注册动作及空动作不会回退到其他策略。
     */
    @Test
    void shouldRejectMissingAction() {
        WorkflowTaskActionFactory empty = new WorkflowTaskActionFactory(List.of());
        assertThrows(ServiceException.class, () -> empty.require(WorkflowAction.APPROVE));
        assertThrows(ServiceException.class, () -> factory.require(null));
        verifyNoInteractions(tasks, runtime);
    }

    /**
     * 构造策略执行及专属参数校验使用的统一命令。
     *
     * @param action 任务动作
     * @param targetNode 退回目标节点
     * @param users 转办或委派目标用户
     * @return 统一任务命令
     */
    private WorkflowTaskActionCommand command(WorkflowAction action, String targetNode, List<String> users) {
        return new WorkflowTaskActionCommand("1", "task-1", action, "action-1", 0, null, targetNode, users, null);
    }
}
