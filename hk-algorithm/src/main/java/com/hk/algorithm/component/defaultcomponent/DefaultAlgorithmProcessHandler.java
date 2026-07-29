package com.hk.algorithm.component.defaultcomponent;

import com.hk.algorithm.component.AlgorithmProcessHandler;
import com.hk.algorithm.config.AlgorithmExecutionProperties;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import com.hk.algorithm.domain.enums.AlgorithmFileScene;
import com.hk.algorithm.domain.enums.AlgorithmResultCode;
import com.hk.algorithm.domain.model.AlgorithmFileContext;
import com.hk.algorithm.domain.model.AlgorithmProcessContext;
import com.hk.algorithm.domain.model.AlgorithmProcessSpec;
import com.hk.algorithm.domain.model.ClaimedAlgorithmExecution;
import com.hk.algorithm.service.AlgorithmExecutionFinalizer;
import com.hk.algorithm.service.AlgorithmExecutionStateService;
import com.hk.algorithm.strategy.defaultstrategy.TemplateAlgorithmCommandBuilder;
import com.hk.algorithm.support.AlgorithmExecutionPathResolver;
import com.hk.algorithm.support.AlgorithmProcessRegistry;
import com.hk.common.core.exception.ServiceException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * AP 业务算法进程处理器，负责下载输入并启动或终止本地算法进程。
 *
 * @author hk
 * @date 2026-07-29 12:15:00
 */
@Component
public class DefaultAlgorithmProcessHandler implements AlgorithmProcessHandler {

    /**
     * 算法执行配置。
     */
    private final AlgorithmExecutionProperties properties;

    /**
     * AP 业务文件处理器。
     */
    private final DefaultAlgorithmFileHandler fileHandler;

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
     * AP 算法命令构建器。
     */
    private final TemplateAlgorithmCommandBuilder commandBuilder;

    /**
     * 算法执行收口服务提供器。
     */
    private final ObjectProvider<AlgorithmExecutionFinalizer> finalizerProvider;

    /**
     * 创建 AP 业务算法进程处理器。
     *
     * @param properties 算法执行配置
     * @param fileHandler AP 业务文件处理器
     * @param stateService 算法执行状态服务
     * @param processRegistry 当前节点进程注册表
     * @param pathResolver 算法执行路径解析器
     * @param commandBuilder AP 算法命令构建器
     * @param finalizerProvider 算法执行收口服务提供器
     */
    public DefaultAlgorithmProcessHandler(AlgorithmExecutionProperties properties,
                                          DefaultAlgorithmFileHandler fileHandler,
                                          AlgorithmExecutionStateService stateService,
                                          AlgorithmProcessRegistry processRegistry,
                                          AlgorithmExecutionPathResolver pathResolver,
                                          TemplateAlgorithmCommandBuilder commandBuilder,
                                          ObjectProvider<AlgorithmExecutionFinalizer> finalizerProvider) {
        this.properties = properties;
        this.fileHandler = fileHandler;
        this.stateService = stateService;
        this.processRegistry = processRegistry;
        this.pathResolver = pathResolver;
        this.commandBuilder = commandBuilder;
        this.finalizerProvider = finalizerProvider;
    }

    /**
     * 获取当前处理器支持的业务类型。
     *
     * @return AP 业务类型
     */
    @Override
    public AlgorithmBusinessType getBusinessType() {
        return AlgorithmBusinessType.AP;
    }

    /**
     * 启动已领取的 AP 算法进程并立即返回。
     *
     * @param claimedExecution 已领取算法执行任务
     */
    @Override
    public void start(ClaimedAlgorithmExecution claimedExecution) {
        AlgorithmExecutionLog execution = claimedExecution.getExecution();
        try {
            fileHandler.download(AlgorithmFileContext.builder()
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
            AlgorithmProcessSpec processSpec = commandBuilder.build(AlgorithmProcessContext.builder()
                    .execution(execution)
                    .definition(definition)
                    .workDirectory(workDirectory)
                    .inputDirectory(inputDirectory)
                    .outputDirectory(outputDirectory)
                    .statusPath(statusPath)
                    .logPath(logPath)
                    .build());
            List<String> command = new ArrayList<>(processSpec.getCommand());
            command.set(0, resolveExecutable(command.get(0)));
            ProcessBuilder processBuilder = new ProcessBuilder(command);
            processBuilder.directory(workDirectory.toFile());
            processBuilder.environment().putAll(processSpec.getEnvironment());
            processBuilder.redirectErrorStream(true);
            processBuilder.redirectOutput(logPath.toFile());
            Process process = processBuilder.start();
            if (!stateService.markProcessStarted(execution.getExecutionId(), execution.getWorkerId(), process.pid())) {
                process.destroyForcibly();
                throw new ServiceException("算法执行状态已变化，拒绝登记新进程");
            }
            processRegistry.register(execution.getExecutionId(), process);
        } catch (Exception exception) {
            AlgorithmExecutionFinalizer finalizer = finalizerProvider.getIfAvailable();
            if (finalizer != null) {
                finalizer.finalizeAbnormal(execution.getExecutionId(),
                        AlgorithmResultCode.ABNORMAL_END, "算法进程启动失败: " + exception.getMessage());
            }
        }
    }

    /**
     * 终止当前节点持有的 AP 算法进程。
     *
     * @param executionId 执行日志主键
     */
    @Override
    public void terminate(Long executionId) {
        processRegistry.terminate(executionId);
    }

    /**
     * 获取执行日志对应的算法运行定义。
     *
     * @param execution 算法执行日志
     * @return 算法运行定义
     */
    private AlgorithmExecutionProperties.Definition definition(AlgorithmExecutionLog execution) {
        String algorithmCode = properties.getRequiredBusinessPolicy(execution.getBusinessType()).getAlgorithmCode();
        return properties.getRequiredDefinition(algorithmCode);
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
