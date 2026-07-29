package com.hk.algorithm.service;

import com.hk.algorithm.domain.model.ClaimedAlgorithmExecution;
import com.hk.algorithm.component.AlgorithmBusinessComponentRegistry;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.concurrent.RejectedExecutionException;

/**
 * 算法执行调度协调器。
 *
 * @author hk
 * @date 2026-07-28 16:33:34
 */
@Service
public class AlgorithmExecutionCoordinator {
    /**
     * 算法执行任务原子领取服务。
     */
    private final AlgorithmExecutionClaimService claimService;
    /**
     * 算法进程启动服务。
     */
    private final AlgorithmBusinessComponentRegistry componentRegistry;
    /**
     * 算法进程启动线程池。
     */
    private final ThreadPoolTaskExecutor launcherExecutor;
    /**
     * 算法执行完成处理器提供器。
     */
    private final ObjectProvider<AlgorithmExecutionFinalizer> finalizerProvider;

    /**
     * 创建算法执行调度协调器。
     *
     * @param claimService 算法执行任务原子领取服务
     * @param componentRegistry 算法业务组件注册中心
     * @param launcherExecutor 算法进程启动线程池
     * @param finalizerProvider 算法执行完成处理器提供器
     */
    public AlgorithmExecutionCoordinator(AlgorithmExecutionClaimService claimService,
                                         AlgorithmBusinessComponentRegistry componentRegistry,
                                         @Qualifier("algorithmLauncherExecutor")
                                         ThreadPoolTaskExecutor launcherExecutor,
                                         ObjectProvider<AlgorithmExecutionFinalizer> finalizerProvider) {
        this.claimService = claimService;
        this.componentRegistry = componentRegistry;
        this.launcherExecutor = launcherExecutor;
        this.finalizerProvider = finalizerProvider;
    }

    /**
     * 尝试调度指定业务类型中的下一条任务。
     *
     * @param businessType 业务类型
     */
    public void tryDispatch(String businessType) {
        ClaimedAlgorithmExecution claimed = claimService.claimNext(businessType);
        if (claimed == null) {
            return;
        }
        try {
            launcherExecutor.execute(() -> componentRegistry.getRequired(claimed.getExecution())
                    .processHandler().start(claimed));
        } catch (RejectedExecutionException exception) {
            AlgorithmExecutionFinalizer finalizer = finalizerProvider.getIfAvailable();
            if (finalizer != null) {
                finalizer.finalizeAbnormal(claimed.getExecution().getExecutionId(),
                        "算法进程启动线程池已满");
            }
        }
    }
}
