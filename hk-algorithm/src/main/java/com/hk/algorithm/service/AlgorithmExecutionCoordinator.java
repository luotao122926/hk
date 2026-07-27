package com.hk.algorithm.service;

import com.hk.algorithm.domain.model.ClaimedAlgorithmExecution;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.concurrent.RejectedExecutionException;

/**
 * 算法执行调度协调器。
 *
 * @author hk
 * @date 2026-07-27 18:40:00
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
    private final AlgorithmProcessLauncher processLauncher;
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
     * @param processLauncher 算法进程启动服务
     * @param launcherExecutor 算法进程启动线程池
     * @param finalizerProvider 算法执行完成处理器提供器
     */
    public AlgorithmExecutionCoordinator(AlgorithmExecutionClaimService claimService,
                                         AlgorithmProcessLauncher processLauncher,
                                         @Qualifier("algorithmLauncherExecutor")
                                         ThreadPoolTaskExecutor launcherExecutor,
                                         ObjectProvider<AlgorithmExecutionFinalizer> finalizerProvider) {
        this.claimService = claimService;
        this.processLauncher = processLauncher;
        this.launcherExecutor = launcherExecutor;
        this.finalizerProvider = finalizerProvider;
    }

    /**
     * 尝试调度指定串行分组中的下一条任务。
     *
     * @param laneKey 串行执行分组标识
     * @return 是否成功领取并提交任务
     */
    public boolean tryDispatch(String laneKey) {
        ClaimedAlgorithmExecution claimed = claimService.claimNext(laneKey);
        if (claimed == null) {
            return false;
        }
        try {
            launcherExecutor.execute(() -> processLauncher.launch(claimed));
            return true;
        } catch (RejectedExecutionException exception) {
            AlgorithmExecutionFinalizer finalizer = finalizerProvider.getIfAvailable();
            if (finalizer != null) {
                finalizer.finalizeAbnormal(claimed.getExecution().getExecutionId(), claimed.getClaimToken(),
                        "算法进程启动线程池已满");
            }
            return false;
        }
    }
}
