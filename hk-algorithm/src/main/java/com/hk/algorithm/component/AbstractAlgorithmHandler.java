package com.hk.algorithm.component;

import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import com.hk.algorithm.domain.enums.AlgorithmFileScene;
import com.hk.algorithm.domain.model.AlgorithmDataContext;
import com.hk.common.core.exception.ServiceException;

import java.util.Objects;

/**
 * 算法业务处理器公共基类，统一保存处理器所属的业务类型。
 *
 * @author hk
 * @date 2026-08-28 15:30:00
 */
public abstract class AbstractAlgorithmHandler implements AlgorithmBusinessHandler {

    /**
     * 当前处理器所属的算法业务类型。
     */
    private final AlgorithmBusinessType businessType;

    /**
     * 创建指定业务类型的算法处理器。
     *
     * @param businessType 算法业务类型
     */
    protected AbstractAlgorithmHandler(AlgorithmBusinessType businessType) {
        this.businessType = Objects.requireNonNull(businessType, "算法业务类型不能为空");
    }

    /**
     * 获取当前处理器支持的业务类型。
     *
     * @return 算法业务类型
     */
    @Override
    public final AlgorithmBusinessType getBusinessType() {
        return businessType;
    }

    /**
     * 校验并返回当前处理器可以处理的算法执行日志。
     *
     * @param execution 算法执行日志
     * @return 已完成基础校验的算法执行日志
     */
    protected final AlgorithmExecutionLog requireExecution(AlgorithmExecutionLog execution) {
        if (execution == null || execution.getExecutionId() == null) {
            throw new ServiceException("算法执行日志不能为空");
        }
        if (!businessType.getCode().equals(execution.getBusinessType())) {
            throw new ServiceException("算法执行日志业务类型与处理器不匹配: "
                    + execution.getBusinessType() + ":" + businessType.getCode());
        }
        return execution;
    }

    /**
     * 校验算法数据上下文并返回其中的执行日志。
     *
     * @param context 算法数据上下文
     * @return 已完成基础校验的算法执行日志
     */
    protected final AlgorithmExecutionLog requireExecution(AlgorithmDataContext<?> context) {
        if (context == null) {
            throw new ServiceException("算法数据上下文不能为空");
        }
        return requireExecution(context.getExecution());
    }

    /**
     * 校验并返回算法上下文中的业务数据。
     *
     * @param context 算法数据上下文
     * @param <P>     业务数据类型
     * @return 已完成非空校验的业务数据
     */
    protected final <P> P requireBusinessData(AlgorithmDataContext<P> context) {
        requireExecution(context);
        if (context.getBusinessData() == null) {
            throw new ServiceException("算法业务数据不能为空");
        }
        return context.getBusinessData();
    }

    /**
     * 校验并返回算法上下文中的文件生命周期场景。
     *
     * @param context 算法数据上下文
     * @return 文件生命周期场景
     */
    protected final AlgorithmFileScene requireFileScene(AlgorithmDataContext<?> context) {
        requireExecution(context);
        if (context.getScene() == null) {
            throw new ServiceException("算法文件生命周期场景不能为空");
        }
        return context.getScene();
    }
}
