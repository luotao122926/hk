package com.hk.algorithm.component;

import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import com.hk.algorithm.domain.enums.AlgorithmFileScene;
import com.hk.algorithm.domain.model.AlgorithmDataContext;
import com.hk.common.core.exception.ServiceException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 算法业务处理器公共校验测试。
 *
 * @author hk
 * @date 2026-08-28 17:25:00
 */
class AbstractAlgorithmHandlerTest {

    /**
     * 验证公共校验可以返回合法上下文中的执行日志、业务数据和文件场景。
     */
    @Test
    void shouldReturnValidatedContextValues() {
        TestAlgorithmHandler handler = new TestAlgorithmHandler();
        AlgorithmExecutionLog execution = execution(AlgorithmBusinessType.AP);
        AlgorithmDataContext<String> context = AlgorithmDataContext.<String>builder()
                .execution(execution)
                .scene(AlgorithmFileScene.INPUT)
                .businessData("input")
                .build();

        assertSame(execution, handler.execution(context));
        assertEquals("input", handler.businessData(context));
        assertEquals(AlgorithmFileScene.INPUT, handler.fileScene(context));
    }

    /**
     * 验证执行日志业务类型与处理器不一致时拒绝继续处理。
     */
    @Test
    void shouldRejectMismatchedBusinessType() {
        TestAlgorithmHandler handler = new TestAlgorithmHandler();
        AlgorithmExecutionLog execution = execution(AlgorithmBusinessType.AP);
        execution.setBusinessType("UNKNOWN");

        assertThrows(ServiceException.class,
                () -> handler.execution(execution));
    }

    /**
     * 创建指定业务类型的算法执行日志测试数据。
     *
     * @param businessType 算法业务类型
     * @return 算法执行日志测试数据
     */
    private AlgorithmExecutionLog execution(AlgorithmBusinessType businessType) {
        AlgorithmExecutionLog execution = new AlgorithmExecutionLog();
        execution.setExecutionId(1L);
        execution.setBusinessType(businessType.getCode());
        return execution;
    }

    /**
     * 暴露公共校验方法的算法处理器测试实现。
     *
     * @author hk
     * @date 2026-08-28 17:25:00
     */
    private static final class TestAlgorithmHandler extends AbstractAlgorithmHandler {

        /**
         * 创建AP业务算法处理器测试实现。
         */
        private TestAlgorithmHandler() {
            super(AlgorithmBusinessType.AP);
        }

        /**
         * 校验并返回算法执行日志。
         *
         * @param execution 算法执行日志
         * @return 已完成校验的算法执行日志
         */
        private AlgorithmExecutionLog execution(AlgorithmExecutionLog execution) {
            return requireExecution(execution);
        }

        /**
         * 校验算法上下文并返回执行日志。
         *
         * @param context 算法数据上下文
         * @return 已完成校验的算法执行日志
         */
        private AlgorithmExecutionLog execution(AlgorithmDataContext<?> context) {
            return requireExecution(context);
        }

        /**
         * 校验算法上下文并返回业务数据。
         *
         * @param context 算法数据上下文
         * @return 已完成校验的业务数据
         */
        private String businessData(AlgorithmDataContext<String> context) {
            return requireBusinessData(context);
        }

        /**
         * 校验算法上下文并返回文件生命周期场景。
         *
         * @param context 算法数据上下文
         * @return 文件生命周期场景
         */
        private AlgorithmFileScene fileScene(AlgorithmDataContext<?> context) {
            return requireFileScene(context);
        }
    }
}
