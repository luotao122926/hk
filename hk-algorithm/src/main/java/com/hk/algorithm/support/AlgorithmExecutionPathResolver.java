package com.hk.algorithm.support;

import com.hk.algorithm.config.AlgorithmExecutionProperties;
import org.springframework.stereotype.Component;

import java.nio.file.Path;

/**
 * 算法执行目录协议解析器，根据执行标识生成受控的输入、输出和状态路径。
 *
 * @author hk
 * @date 2026-07-28 16:33:34
 */
@Component
public class AlgorithmExecutionPathResolver {

    /**
     * 输入文件目录名称。
     */
    private static final String INPUT_DIRECTORY = "input";

    /**
     * 输出文件目录名称。
     */
    private static final String OUTPUT_DIRECTORY = "output";

    /**
     * 状态文件名称。
     */
    private static final String STATUS_FILE = "status.json";

    /**
     * 运行日志文件名称。
     */
    private static final String LOG_FILE = "run.log";

    /**
     * 文件传输临时目录名称。
     */
    private static final String TRANSFER_DIRECTORY = ".transfer";
    /**
     * 算法执行配置。
     */
    private final AlgorithmExecutionProperties properties;

    /**
     * 创建算法执行工作文件路径解析器。
     *
     * @param properties 算法执行配置
     */
    public AlgorithmExecutionPathResolver(AlgorithmExecutionProperties properties) {
        this.properties = properties;
    }

    /**
     * 获取算法执行对应的本地工作目录。
     *
     * @param executionId 执行日志主键
     * @return 本地工作目录
     */
    public Path resolveWorkDirectory(Long executionId) {
        Path scriptRoot = properties.getScriptRoot().toAbsolutePath().normalize();
        Path workDirectory = scriptRoot
                .resolve(String.valueOf(executionId))
                .normalize();
        if (!workDirectory.startsWith(scriptRoot)) {
            throw new IllegalArgumentException("算法执行目录超出受控根目录");
        }
        return workDirectory;
    }

    /**
     * 获取算法输入文件目录。
     *
     * @param executionId 执行日志主键
     * @return 算法输入文件目录
     */
    public Path resolveInputDirectory(Long executionId) {
        return resolveWorkDirectory(executionId).resolve(INPUT_DIRECTORY);
    }

    /**
     * 获取算法输出文件目录。
     *
     * @param executionId 执行日志主键
     * @return 算法输出文件目录
     */
    public Path resolveOutputDirectory(Long executionId) {
        return resolveWorkDirectory(executionId).resolve(OUTPUT_DIRECTORY);
    }

    /**
     * 获取算法状态文件本地路径。
     *
     * @param executionId 执行日志主键
     * @return 算法状态文件本地路径
     */
    public Path resolveStatusPath(Long executionId) {
        return resolveWorkDirectory(executionId).resolve(STATUS_FILE);
    }

    /**
     * 获取算法运行日志文件本地路径。
     *
     * @param executionId 执行日志主键
     * @return 算法运行日志文件本地路径
     */
    public Path resolveLogPath(Long executionId) {
        return resolveWorkDirectory(executionId).resolve(LOG_FILE);
    }

    /**
     * 获取算法归档上传和下载使用的本地临时目录。
     *
     * @param executionId 执行日志主键
     * @return 文件传输临时目录
     */
    public Path resolveTransferDirectory(Long executionId) {
        Path scriptRoot = properties.getScriptRoot().toAbsolutePath().normalize();
        Path transferDirectory = scriptRoot.resolve(TRANSFER_DIRECTORY)
                .resolve(String.valueOf(executionId)).normalize();
        if (!transferDirectory.startsWith(scriptRoot.resolve(TRANSFER_DIRECTORY).normalize())) {
            throw new IllegalArgumentException("算法文件传输目录超出受控根目录");
        }
        return transferDirectory;
    }
}
