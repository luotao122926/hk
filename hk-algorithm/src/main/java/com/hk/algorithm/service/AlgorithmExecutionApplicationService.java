package com.hk.algorithm.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.algorithm.component.AlgorithmBusinessComponentRegistry;
import com.hk.algorithm.component.AlgorithmBusinessComponents;
import com.hk.algorithm.component.AlgorithmDataHandler;
import com.hk.algorithm.component.AlgorithmFileHandler;
import com.hk.algorithm.config.AlgorithmExecutionProperties;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmFileScene;
import com.hk.algorithm.domain.enums.AlgorithmExecutionStatus;
import com.hk.algorithm.domain.enums.AlgorithmMessageScene;
import com.hk.algorithm.domain.model.AlgorithmFileContext;
import com.hk.algorithm.domain.model.AlgorithmMessage;
import com.hk.algorithm.domain.model.AlgorithmMessageContext;
import com.hk.algorithm.domain.model.AlgorithmProcessContext;
import com.hk.algorithm.domain.model.AlgorithmProcessSpec;
import com.hk.algorithm.domain.model.AlgorithmSubmitRequest;
import com.hk.algorithm.domain.model.AlgorithmSubmitResult;
import com.hk.algorithm.support.AlgorithmProcessRegistry;
import com.hk.common.core.exception.ServiceException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 算法执行公共应用服务，统一处理多业务类型的提交、进程启动和终止流程。
 *
 * @author hk
 * @date 2026-07-31 10:00:00
 */
@Service
public class AlgorithmExecutionApplicationService {

    /**
     * 算法业务组件注册中心。
     */
    private final AlgorithmBusinessComponentRegistry componentRegistry;

    /**
     * JSON数据转换器。
     */
    private final ObjectMapper objectMapper;

    /**
     * 业务请求参数校验器。
     */
    private final Validator validator;

    /**
     * 算法执行配置。
     */
    private final AlgorithmExecutionProperties properties;

    /**
     * 算法执行标准服务。
     */
    private final IAlgorithmExecutionService executionService;

    /**
     * 算法执行统一协调器。
     */
    private final ObjectProvider<AlgorithmExecutionCoordinator> executionCoordinatorProvider;

    /**
     * 当前节点算法进程注册表。
     */
    private final AlgorithmProcessRegistry processRegistry;

    /**
     * 创建算法执行公共应用服务。
     *
     * @param componentRegistry 算法业务组件注册中心
     * @param objectMapper JSON数据转换器
     * @param validator 业务请求参数校验器
     * @param properties 算法执行配置
     * @param executionService 算法执行标准服务
     * @param executionCoordinatorProvider 算法执行统一协调器延迟提供器
     * @param processRegistry 当前节点算法进程注册表
     */
    public AlgorithmExecutionApplicationService(AlgorithmBusinessComponentRegistry componentRegistry,
                                                ObjectMapper objectMapper,
                                                Validator validator,
                                                AlgorithmExecutionProperties properties,
                                                IAlgorithmExecutionService executionService,
                                                ObjectProvider<AlgorithmExecutionCoordinator>
                                                        executionCoordinatorProvider,
                                                AlgorithmProcessRegistry processRegistry) {
        this.componentRegistry = componentRegistry;
        this.objectMapper = objectMapper;
        this.validator = validator;
        this.properties = properties;
        this.executionService = executionService;
        this.executionCoordinatorProvider = executionCoordinatorProvider;
        this.processRegistry = processRegistry;
    }

    /**
     * 按请求业务类型提交新的算法执行任务。
     *
     * @param request 算法执行提交请求
     * @return 算法提交结果
     */
    public AlgorithmSubmitResult submit(AlgorithmSubmitRequest<JsonNode> request) {
        AlgorithmBusinessComponents components = componentRegistry.getRequired(request.getBusinessType());
        JsonNode payload = bindAndValidate(request.getBusinessData(), components.dataHandler());
        AlgorithmExecutionProperties.BusinessPolicy policy =
                properties.getRequiredBusinessPolicy(request.getBusinessType().getCode());
        AlgorithmExecutionProperties.Definition definition =
                properties.getRequiredDefinition(policy.getAlgorithmCode());
        AlgorithmExecutionLog execution = createExecution(request, policy, definition);
        AlgorithmMessage message = new AlgorithmMessage();
        message.setExecutionId(execution.getExecutionId());
        message.setScene(AlgorithmMessageScene.SUBMITTED);
        message.setPayload(payload);
        try {
            components.messageHandler().send(AlgorithmMessageContext.builder()
                    .execution(execution)
                    .message(message)
                    .build());
        } catch (RuntimeException exception) {
            executionService.completeAssemblyFailure(execution.getExecutionId(), trim(exception.getMessage()));
            throw exception;
        }
        return new AlgorithmSubmitResult(execution.getExecutionId(), execution.getExecutionStatus());
    }

    /**
     * 终止尚未完成的算法执行任务。
     *
     * @param executionId 执行日志主键
     * @return 是否成功修改执行状态
     */
    public boolean terminate(Long executionId) {
        return executionCoordinatorProvider.getObject().terminate(executionId);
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
        AlgorithmFileHandler fileHandler = components.fileHandler();
        fileHandler.download(AlgorithmFileContext.builder()
                .execution(execution)
                .scene(AlgorithmFileScene.INPUT)
                .build());
        AlgorithmExecutionProperties.Definition definition = definition(execution);
        Path workDirectory = fileHandler.resolveWorkDirectory(execution);
        Path inputDirectory = fileHandler.resolveInputDirectory(execution);
        Path outputDirectory = fileHandler.resolveOutputDirectory(execution);
        Path statusPath = fileHandler.resolveStatusPath(execution);
        Path logPath = fileHandler.resolveLogPath(execution);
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
     * 创建当前业务类型的新执行日志。
     *
     * @param request 算法执行提交请求
     * @param policy 业务类型执行策略
     * @param definition 算法运行定义
     * @return 已保存的算法执行日志
     */
    private AlgorithmExecutionLog createExecution(
            AlgorithmSubmitRequest<JsonNode> request,
            AlgorithmExecutionProperties.BusinessPolicy policy,
            AlgorithmExecutionProperties.Definition definition) {
        AlgorithmExecutionLog execution = new AlgorithmExecutionLog();
        execution.setExecutionId(IdWorker.getId());
        execution.setAlgorithmCode(policy.getAlgorithmCode());
        execution.setBusinessType(request.getBusinessType().getCode());
        execution.setExecutionStatus(AlgorithmExecutionStatus.CREATED.name());
        execution.setTimeoutSeconds(definition.getTimeoutSeconds());
        execution.setVersion(0);
        execution.setProgress(0);
        executionService.create(execution);
        return execution;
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
        if (!executionService.markProcessStarted(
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

    /**
     * 按业务数据处理器声明的类型绑定并校验请求数据。
     *
     * @param businessData 原始业务请求数据
     * @param dataHandler 当前业务数据处理器
     * @param <P> 业务请求数据类型
     * @return 重新序列化后的已校验请求数据
     */
    private <P> JsonNode bindAndValidate(JsonNode businessData,
                                         AlgorithmDataHandler<P> dataHandler) {
        if (businessData == null || businessData.isNull()) {
            throw new ServiceException("算法业务数据不能为空");
        }
        try {
            P request = objectMapper.convertValue(businessData, dataHandler.getRequestType());
            Set<ConstraintViolation<P>> violations = validator.validate(request);
            if (!violations.isEmpty()) {
                String message = violations.stream()
                        .map(item -> item.getPropertyPath() + " " + item.getMessage())
                        .sorted()
                        .collect(Collectors.joining("; "));
                throw new ServiceException("算法业务数据校验失败: " + message);
            }
            return objectMapper.valueToTree(request);
        } catch (IllegalArgumentException exception) {
            throw new ServiceException("算法业务数据类型转换失败: " + exception.getMessage());
        }
    }

    /**
     * 截断执行日志允许记录的异常说明。
     *
     * @param message 原始异常说明
     * @return 截断后的异常说明
     */
    private String trim(String message) {
        return message == null || message.length() <= 2000 ? message : message.substring(0, 2000);
    }
}
