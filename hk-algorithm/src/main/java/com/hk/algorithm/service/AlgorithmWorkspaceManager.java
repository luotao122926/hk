package com.hk.algorithm.service;

import com.hk.algorithm.domain.AlgorithmExecutionConfig;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.model.AlgorithmWorkspace;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.file.utils.FileArchiveUtils;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 算法工作空间管理服务，负责创建和清理默认的受控工作空间。
 * 业务扩展可覆盖工作空间解析规则，以适配不同算法的目录布局。
 *
 * @author hk
 * @date 2026-09-01 10:00:00
 */
@Service
public class AlgorithmWorkspaceManager {

    /**
     * 根据执行配置创建工作空间描述。
     *
     * @param execution 执行日志
     * @param config 执行配置
     * @return 算法工作空间
     */
    public AlgorithmWorkspace resolve(AlgorithmExecutionLog execution,
                                      AlgorithmExecutionConfig config) {
        return resolve(execution, config, "input", "output", "status.json", "run.log");
    }

    /**
     * 按指定目录和文件名称创建业务工作空间。
     *
     * @param execution 执行日志
     * @param config 执行配置
     * @param inputDirectoryName 输入目录名称
     * @param outputDirectoryName 输出目录名称
     * @param statusFileName 状态文件名称
     * @param logFileName 运行日志名称
     * @return 算法工作空间
     */
    public AlgorithmWorkspace resolve(AlgorithmExecutionLog execution,
                                      AlgorithmExecutionConfig config,
                                      String inputDirectoryName,
                                      String outputDirectoryName,
                                      String statusFileName,
                                      String logFileName) {
        if (config.getAlgorithmRoot() == null || config.getAlgorithmRoot().isBlank()) {
            throw new ServiceException("算法执行配置缺少算法根目录: " + config.getConfigId());
        }
        Path root = Path.of(config.getAlgorithmRoot()).toAbsolutePath().normalize();
        Path workDirectory = root.resolve(String.valueOf(execution.getExecutionId())).normalize();
        if (!workDirectory.startsWith(root)) {
            throw new ServiceException("算法执行目录超出受控根目录");
        }
        return new AlgorithmWorkspace(
                workDirectory,
                workDirectory.resolve(inputDirectoryName),
                workDirectory.resolve(outputDirectoryName),
                workDirectory.resolve(statusFileName),
                workDirectory.resolve(logFileName));
    }

    /**
     * 重建干净的算法工作空间。
     *
     * @param workspace 算法工作空间
     * @throws Exception 目录删除或创建失败时抛出
     */
    public void reset(AlgorithmWorkspace workspace) throws Exception {
        FileArchiveUtils.deleteDirectory(workspace.workDirectory());
        Files.createDirectories(workspace.inputDirectory());
        Files.createDirectories(workspace.outputDirectory());
    }

    /**
     * 删除算法工作空间。
     *
     * @param workspace 算法工作空间
     */
    public void delete(AlgorithmWorkspace workspace) {
        try {
            FileArchiveUtils.deleteDirectory(workspace.workDirectory());
        } catch (Exception ignored) {
        }
    }
}
