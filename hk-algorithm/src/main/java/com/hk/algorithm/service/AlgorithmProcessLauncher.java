package com.hk.algorithm.service;

import com.hk.algorithm.config.AlgorithmExecutionProperties;
import com.hk.algorithm.domain.AlgorithmExecutionArtifact;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.model.ClaimedAlgorithmExecution;
import com.hk.algorithm.support.AlgorithmProcessRegistry;
import com.hk.common.core.exception.ServiceException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 算法进程启动服务。
 *
 * @author hk
 * @date 2026-07-27 18:30:00
 */
@Service
public class AlgorithmProcessLauncher {
    /**
     * 算法执行配置。
     */
    private final AlgorithmExecutionProperties properties;
    /**
     * 算法文件制品服务。
     */
    private final AlgorithmArtifactService artifactService;
    /**
     * 算法执行状态迁移服务。
     */
    private final AlgorithmExecutionStateService stateService;
    /**
     * 当前节点算法进程注册表。
     */
    private final AlgorithmProcessRegistry processRegistry;
    /**
     * 算法执行完成处理器提供器。
     */
    private final ObjectProvider<AlgorithmExecutionFinalizer> finalizerProvider;

    /**
     * 创建算法进程启动服务。
     *
     * @param properties 算法执行配置
     * @param artifactService 算法文件制品服务
     * @param stateService 算法执行状态迁移服务
     * @param processRegistry 当前节点算法进程注册表
     * @param finalizerProvider 算法执行完成处理器提供器
     */
    public AlgorithmProcessLauncher(AlgorithmExecutionProperties properties,
                                    AlgorithmArtifactService artifactService,
                                    AlgorithmExecutionStateService stateService,
                                    AlgorithmProcessRegistry processRegistry,
                                    ObjectProvider<AlgorithmExecutionFinalizer> finalizerProvider) {
        this.properties = properties;
        this.artifactService = artifactService;
        this.stateService = stateService;
        this.processRegistry = processRegistry;
        this.finalizerProvider = finalizerProvider;
    }

    /**
     * 启动已领取任务对应的算法进程并立即返回。
     *
     * @param claimedExecution 已领取算法执行任务
     */
    public void launch(ClaimedAlgorithmExecution claimedExecution) {
        AlgorithmExecutionLog execution = claimedExecution.getExecution();
        try {
            AlgorithmExecutionProperties.Definition definition =
                    properties.getRequiredDefinition(execution.getAlgorithmCode());
            Path workDirectory = properties.getWorkRoot()
                    .resolve(String.valueOf(execution.getExecutionId()))
                    .resolve(claimedExecution.getClaimToken())
                    .toAbsolutePath().normalize();
            Files.createDirectories(workDirectory);
            AlgorithmExecutionArtifact inputArtifact = artifactService.getRequired(execution.getInputArtifactId());
            Path inputPath = artifactService.materializeToLocal(inputArtifact, workDirectory.resolve("input.json"));
            Path outputPath = workDirectory.resolve(definition.getOutputFileName());
            Path statusPath = workDirectory.resolve(definition.getStatusFileName());
            Path logPath = workDirectory.resolve(definition.getLogFileName());
            List<String> command = buildCommand(definition, inputPath, outputPath, statusPath, logPath,
                    execution, claimedExecution.getClaimToken());
            ProcessBuilder processBuilder = new ProcessBuilder(command);
            processBuilder.directory(workDirectory.toFile());
            processBuilder.redirectErrorStream(true);
            processBuilder.redirectOutput(logPath.toFile());
            Process process = processBuilder.start();
            boolean updated = stateService.markProcessStarted(execution.getExecutionId(),
                    claimedExecution.getClaimToken(), process.pid(), statusPath.toString(), outputPath.toString(),
                    logPath.toString());
            if (!updated) {
                process.destroyForcibly();
                throw new ServiceException("算法执行状态已变化，拒绝登记新进程");
            }
            processRegistry.register(execution.getExecutionId(), process);
        } catch (Exception exception) {
            AlgorithmExecutionFinalizer finalizer = finalizerProvider.getIfAvailable();
            if (finalizer != null) {
                finalizer.finalizeAbnormal(execution.getExecutionId(), claimedExecution.getClaimToken(),
                        "算法进程启动失败: " + exception.getMessage());
            }
        }
    }

    /**
     * 根据当前操作系统构造算法命令参数列表。
     *
     * @param definition 算法定义
     * @param inputPath 输入文件路径
     * @param outputPath 输出文件路径
     * @param statusPath 状态文件路径
     * @param logPath 运行日志路径
     * @param execution 算法执行日志
     * @param claimToken 领取隔离令牌
     * @return 算法命令参数列表
     */
    private List<String> buildCommand(AlgorithmExecutionProperties.Definition definition,
                                      Path inputPath,
                                      Path outputPath,
                                      Path statusPath,
                                      Path logPath,
                                      AlgorithmExecutionLog execution,
                                      String claimToken) {
        boolean windows = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
        List<String> template = windows ? definition.getWindowsCommand() : definition.getLinuxCommand();
        if (template == null || template.isEmpty()) {
            throw new ServiceException("当前操作系统未配置算法命令: " + execution.getAlgorithmCode());
        }
        Map<String, String> variables = Map.of(
                "{input}", inputPath.toString(),
                "{output}", outputPath.toString(),
                "{status}", statusPath.toString(),
                "{log}", logPath.toString(),
                "{executionId}", String.valueOf(execution.getExecutionId()),
                "{claimToken}", claimToken);
        List<String> command = new ArrayList<>();
        for (String argument : template) {
            String resolved = argument;
            for (Map.Entry<String, String> variable : variables.entrySet()) {
                resolved = resolved.replace(variable.getKey(), variable.getValue());
            }
            command.add(resolved);
        }
        command.set(0, resolveExecutable(command.get(0)));
        return command;
    }

    /**
     * 解析并校验算法命令的可执行文件。
     *
     * @param command 命令模板中的首个参数
     * @return 可执行文件或受控系统命令
     */
    private String resolveExecutable(String command) {
        if (command.startsWith("system:")) {
            String systemCommand = command.substring("system:".length());
            if (systemCommand.isBlank() || systemCommand.contains("/") || systemCommand.contains("\\")) {
                throw new ServiceException("系统命令格式非法: " + command);
            }
            return systemCommand;
        }
        Path scriptRoot = properties.getScriptRoot().toAbsolutePath().normalize();
        Path executable = scriptRoot.resolve(command).normalize();
        if (!executable.startsWith(scriptRoot) || !Files.isRegularFile(executable)) {
            throw new ServiceException("算法可执行文件不存在或超出受控目录: " + executable);
        }
        if (!System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win")) {
            executable.toFile().setExecutable(true);
        }
        return executable.toString();
    }
}
