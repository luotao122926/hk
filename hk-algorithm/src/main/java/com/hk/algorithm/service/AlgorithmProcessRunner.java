package com.hk.algorithm.service;

import com.hk.algorithm.component.AlgorithmBusinessComponents;
import com.hk.algorithm.config.AlgorithmExecutionProperties;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmFileScene;
import com.hk.algorithm.domain.model.AlgorithmFileContext;
import com.hk.algorithm.domain.model.AlgorithmProcessContext;
import com.hk.algorithm.domain.model.AlgorithmProcessSpec;
import com.hk.algorithm.support.AlgorithmExecutionPathResolver;
import com.hk.algorithm.support.AlgorithmProcessRegistry;
import com.hk.common.core.exception.ServiceException;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 算法进程公共运行器，统一负责输入准备、进程启动和运行信息登记。
 *
 * @author hk
 * @date 2026-07-29 20:10:00
 */
@Service
public class AlgorithmProcessRunner {

    /**
     * 算法执行配置。
     */
    private final AlgorithmExecutionProperties properties;

    /**
     * 算法执行状态服务。
     */
    private final AlgorithmExecutionStateService stateService;

    /**
     * 当前节点进程注册表。
     */
    private final AlgorithmProcessRegistry processRegistry;

    /**
     * 算法执行路径解析器。
     */
    private final AlgorithmExecutionPathResolver pathResolver;

    /**
     * 创建算法进程公共运行器。
     *
     * @param properties 算法执行配置
     * @param stateService 算法执行状态服务
     * @param processRegistry 当前节点进程注册表
     * @param pathResolver 算法执行路径解析器
     */
    public AlgorithmProcessRunner(AlgorithmExecutionProperties properties,
                                  AlgorithmExecutionStateService stateService,
                                  AlgorithmProcessRegistry processRegistry,
                                  AlgorithmExecutionPathResolver pathResolver) {
        this.properties = properties;
        this.stateService = stateService;
        this.processRegistry = processRegistry;
        this.pathResolver = pathResolver;
    }

    /**
     * 使用业务组件准备输入、构建命令并启动算法进程。
     *
     * @param execution 已领取算法执行日志
     * @param components 当前业务类型的完整能力集合
     * @throws Exception 文件下载、命令构建或进程启动失败时抛出
     */
    public void start(AlgorithmExecutionLog execution,
                      AlgorithmBusinessComponents components) throws Exception {
        components.fileHandler().download(AlgorithmFileContext.builder()
                .execution(execution)
                .scene(AlgorithmFileScene.INPUT)
                .build());
        AlgorithmExecutionProperties.Definition definition = definition(execution);
        Path workDirectory = pathResolver.resolveWorkDirectory(execution.getExecutionId());
        Path inputDirectory = pathResolver.resolveInputDirectory(execution.getExecutionId());
        Path outputDirectory = pathResolver.resolveOutputDirectory(execution.getExecutionId());
        Path statusPath = pathResolver.resolveStatusPath(execution.getExecutionId());
        Path logPath = pathResolver.resolveLogPath(execution.getExecutionId());
        Files.createDirectories(outputDirectory);
        AlgorithmProcessSpec processSpec = components.processHandler().buildProcess(
                AlgorithmProcessContext.builder()
                        .execution(execution)
                        .definition(definition)
                        .workDirectory(workDirectory)
                        .inputDirectory(inputDirectory)
                        .outputDirectory(outputDirectory)
                        .statusPath(statusPath)
                        .logPath(logPath)
                        .build());
        startProcess(execution, processSpec, workDirectory, logPath);
    }

    /**
     * 获取执行日志对应的算法运行定义。
     *
     * @param execution 算法执行日志
     * @return 算法运行定义
     */
    private AlgorithmExecutionProperties.Definition definition(AlgorithmExecutionLog execution) {
        String algorithmCode = properties.getRequiredBusinessPolicy(
                execution.getBusinessType()).getAlgorithmCode();
        return properties.getRequiredDefinition(algorithmCode);
    }

    /**
     * 根据结构化启动说明创建进程并登记运行信息。
     *
     * @param execution 算法执行日志
     * @param processSpec 结构化进程启动说明
     * @param workDirectory 算法工作目录
     * @param logPath 算法日志文件路径
     * @throws Exception 进程创建或状态登记失败时抛出
     */
    private void startProcess(AlgorithmExecutionLog execution,
                              AlgorithmProcessSpec processSpec,
                              Path workDirectory,
                              Path logPath) throws Exception {
        if (processSpec == null || processSpec.getCommand() == null
                || processSpec.getCommand().isEmpty()) {
            throw new ServiceException("算法进程启动说明缺少命令参数");
        }
        List<String> command = new ArrayList<>(processSpec.getCommand());
        command.set(0, resolveExecutable(command.get(0)));
        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.directory(workDirectory.toFile());
        if (processSpec.getEnvironment() != null) {
            processBuilder.environment().putAll(processSpec.getEnvironment());
        }
        processBuilder.redirectErrorStream(true);
        processBuilder.redirectOutput(logPath.toFile());
        Process process = processBuilder.start();
        if (!stateService.markProcessStarted(
                execution.getExecutionId(), execution.getWorkerId(), process.pid())) {
            process.destroyForcibly();
            throw new ServiceException("算法执行状态已变化，拒绝登记新进程");
        }
        processRegistry.register(execution.getExecutionId(), process);
    }

    /**
     * 解析并校验算法命令的可执行文件。
     *
     * @param command 命令模板中的首个参数
     * @return 可执行文件或受控系统命令
     */
    private String resolveExecutable(String command) {
        if (command == null || command.isBlank()) {
            throw new ServiceException("算法进程可执行命令不能为空");
        }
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
