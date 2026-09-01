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
 * 算法工作空间管理服务，统一创建和清理受控的输入、输出及状态目录。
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
                workDirectory.resolve("input"),
                workDirectory.resolve("output"),
                workDirectory.resolve("status.json"),
                workDirectory.resolve("run.log"));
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
