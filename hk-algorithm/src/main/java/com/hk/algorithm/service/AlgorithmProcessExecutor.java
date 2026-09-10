package com.hk.algorithm.service;

import com.hk.algorithm.domain.AlgorithmExecutionConfig;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.model.AlgorithmExecutionContext;
import com.hk.algorithm.domain.model.AlgorithmProcessSpec;
import com.hk.algorithm.support.AlgorithmProcessRegistry;
import com.hk.common.core.exception.ServiceException;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 算法本地进程执行器，统一负责可执行文件校验、进程启动和进程登记。
 *
 * @author hk
 * @date 2026-09-01 10:00:00
 */
@Service
public class AlgorithmProcessExecutor {

    private final IAlgorithmExecutionService executionService;
    private final AlgorithmProcessRegistry processRegistry;

    /**
     * 创建算法本地进程执行器。
     *
     * @param executionService 算法执行服务
     * @param processRegistry  算法进程注册表
     */
    public AlgorithmProcessExecutor(IAlgorithmExecutionService executionService,
                                    AlgorithmProcessRegistry processRegistry) {
        this.executionService = executionService;
        this.processRegistry = processRegistry;
    }

    /**
     * 根据业务扩展生成的启动说明执行算法进程。
     *
     * @param context     算法执行上下文
     * @param processSpec 进程启动说明
     * @throws Exception 命令校验、进程启动或状态登记失败时抛出
     */
    public void execute(AlgorithmExecutionContext<?> context,
                        AlgorithmProcessSpec processSpec) throws Exception {
        if (processSpec == null || processSpec.command() == null
                || processSpec.command().isEmpty()) {
            throw new ServiceException("算法进程启动说明缺少命令参数");
        }
        AlgorithmExecutionLog execution = context.getExecution();
        List<String> command = new ArrayList<>(processSpec.command());
        command.set(0, resolveExecutable(command.get(0), context.getConfig()));
        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.directory(context.getWorkspace().workDirectory().toFile());
        if (processSpec.environment() != null) {
            processBuilder.environment().putAll(processSpec.environment());
        }
        processBuilder.redirectErrorStream(true);
        processBuilder.redirectOutput(context.getWorkspace().logPath().toFile());
        Process process = processBuilder.start();
        if (!executionService.markProcessStarted(
                execution.getExecutionId(), execution.getWorkerId(), process.pid())) {
            process.destroyForcibly();
            throw new ServiceException("算法执行状态已变化，拒绝登记新进程");
        }
        processRegistry.register(execution.getExecutionId(), process);
    }

    /**
     * 解析并校验业务扩展指定的算法可执行文件。
     *
     * @param command 算法命令首参数
     * @param config  算法执行配置
     * @return 可执行文件完整路径或受控系统命令
     */
    private String resolveExecutable(String command, AlgorithmExecutionConfig config) {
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
        Path algorithmRoot = Path.of(config.getAlgorithmRoot()).toAbsolutePath().normalize();
        Path executable = algorithmRoot.resolve(command).normalize();
        boolean windows = System.getProperty("os.name", "")
                .toLowerCase(Locale.ROOT).contains("win");
        if (windows && !Files.isRegularFile(executable)
                && !command.toLowerCase(Locale.ROOT).endsWith(".exe")) {
            executable = algorithmRoot.resolve(command + ".exe").normalize();
        }
        if (!executable.startsWith(algorithmRoot) || !Files.isRegularFile(executable)) {
            throw new ServiceException("算法可执行文件不存在或超出受控目录: " + executable);
        }
        if (!windows) {
            executable.toFile().setExecutable(true);
        }
        return executable.toString();
    }
}
