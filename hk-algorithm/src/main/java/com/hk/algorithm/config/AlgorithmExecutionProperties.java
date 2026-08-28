package com.hk.algorithm.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.file.Path;

/**
 * 算法执行配置属性。
 *
 * @author hk
 * @date 2026-07-29 16:20:00
 */
@ConfigurationProperties(prefix = "hk.algorithm")
@Getter
@Setter
public class AlgorithmExecutionProperties {

    /**
     * 算法脚本受控根目录。
     */
    private Path scriptRoot = Path.of("algorithm-scripts");
    /**
     * 集群可同时运行的算法进程数量。
     */
    private int maxConcurrent = 2;
    /**
     * 算法进程启动线程数量。
     */
    private int launcherThreads = 4;
    /**
     * 执行领取租约秒数。
     */
    private long leaseSeconds = 60L;
    /**
     * 进程退出后等待终态状态文件的宽限秒数。
     */
    private long processExitGraceSeconds = 10L;
    /**
     * 单次扫描允许处理的过期执行数量。
     */
    private int pollingBatchSize = 100;
}
