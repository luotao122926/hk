package com.hk.algorithm.service;

import com.hk.algorithm.component.AlgorithmBusinessHandlerRegistry;
import com.hk.algorithm.component.AlgorithmBusinessHandlers;
import com.hk.algorithm.component.AlgorithmFileHandler;
import com.hk.algorithm.config.AlgorithmExecutionProperties;
import com.hk.algorithm.domain.AlgorithmExecutionConfig;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmExecutionStatus;
import com.hk.algorithm.domain.enums.AlgorithmFileScene;
import com.hk.algorithm.domain.enums.AlgorithmMessageScene;
import com.hk.algorithm.domain.enums.AlgorithmResultCode;
import com.hk.algorithm.domain.model.AlgorithmDataContext;
import com.hk.algorithm.domain.model.AlgorithmMessage;
import com.hk.algorithm.domain.model.AlgorithmProcessContext;
import com.hk.algorithm.domain.model.AlgorithmProcessSpec;
import com.hk.algorithm.domain.model.AlgorithmStatusFile;
import com.hk.algorithm.support.AlgorithmExecutionSlotSupport;
import com.hk.algorithm.support.AlgorithmProcessRegistry;
import com.hk.algorithm.support.AlgorithmWorkerIdentity;
import com.hk.common.core.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 统一管理算法任务领取、进程调度、终止和执行结果收口。
 *
 * @author hk
 * @date 2026-07-29 16:03:31
 */
@Slf4j
@Service
public final class AlgorithmExecutionCoordinator {

    /**
     * 算法执行配置。
     */
    private final AlgorithmExecutionProperties properties;

    /**
     * 当前执行节点标识提供器。
     */
    private final AlgorithmWorkerIdentity workerIdentity;

    /**
     * 算法业务组件注册中心。
     */
    private final AlgorithmBusinessHandlerRegistry componentRegistry;

    /**
     * 算法进程启动线程池。
     */
    private final ThreadPoolTaskExecutor launcherExecutor;

    /**
     * 算法执行标准服务。
     */
    private final IAlgorithmExecutionService executionService;

    /**
     * 当前节点算法进程注册表。
     */
    private final AlgorithmProcessRegistry processRegistry;

    /**
     * 算法执行配置服务。
     */
    private final IAlgorithmExecutionConfigService executionConfigService;

    /**
     * Redis算法执行槽位工具。
     */
    private final AlgorithmExecutionSlotSupport slotSupport;

    /**
     * 算法任务领取事务模板。
     */
    private final TransactionTemplate transactionTemplate;

    /**
     * 创建算法执行统一协调器。
     *
     * @param properties                  算法执行配置
     * @param workerIdentity              当前执行节点标识提供器
     * @param componentRegistry           算法业务组件注册中心
     * @param launcherExecutor            算法进程启动线程池
     * @param executionService            算法执行标准服务
     * @param processRegistry             当前节点算法进程注册表
     * @param executionConfigService       算法执行配置服务
     * @param slotSupport                 Redis算法执行槽位工具
     * @param transactionManager          平台事务管理器
     */
    public AlgorithmExecutionCoordinator(AlgorithmExecutionProperties properties,
                                         AlgorithmWorkerIdentity workerIdentity,
                                         AlgorithmBusinessHandlerRegistry componentRegistry,
                                         @Qualifier("algorithmLauncherExecutor")
                                         ThreadPoolTaskExecutor launcherExecutor,
                                         IAlgorithmExecutionService executionService,
                                         AlgorithmProcessRegistry processRegistry,
                                         IAlgorithmExecutionConfigService executionConfigService,
                                         AlgorithmExecutionSlotSupport slotSupport,
                                         PlatformTransactionManager transactionManager) {
        this.properties = properties;
        this.workerIdentity = workerIdentity;
        this.componentRegistry = componentRegistry;
        this.launcherExecutor = launcherExecutor;
        this.executionService = executionService;
        this.processRegistry = processRegistry;
        this.executionConfigService = executionConfigService;
        this.slotSupport = slotSupport;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    /**
     * 在配置的算法并发上限内持续领取并启动等待任务。
     */
    public void dispatchAvailable() {
        for (int index = 0; index < properties.getMaxConcurrent(); index++) {
            AlgorithmExecutionLog execution = claimInTransaction();
            if (execution == null) {
                return;
            }
            submitLaunch(execution);
        }
    }

    /**
     * 终止尚未完成的算法执行，并在进程停止后立即释放并发槽位。
     *
     * @param executionId 执行日志主键
     * @return 是否成功发起终止
     */
    public boolean terminate(Long executionId) {
        AlgorithmExecutionLog execution = executionService.getRequired(executionId);
        AlgorithmExecutionStatus status = AlgorithmExecutionStatus.valueOf(execution.getExecutionStatus());
        if (executionService.isTerminal(status) || status == AlgorithmExecutionStatus.RESULT_PENDING
                || status == AlgorithmExecutionStatus.RESULT_PROCESSING
                || status == AlgorithmExecutionStatus.FINALIZING) {
            return false;
        }
        if (!executionService.requestTermination(executionId)) {
            return false;
        }
        AlgorithmExecutionLog updated = executionService.getRequired(executionId);
        if (AlgorithmExecutionStatus.TERMINATING.name().equals(updated.getExecutionStatus())) {
            if (workerIdentity.getWorkerId().equals(updated.getWorkerId())) {
                processRegistry.terminate(executionId);
                completeAbnormal(executionId, AlgorithmResultCode.CANCELLED, "用户请求终止算法运算");
            }
        } else {
            dispatchAvailable();
        }
        return true;
    }

    /**
     * 根据算法终态状态文件完成执行收口。
     *
     * @param executionId 执行日志主键
     * @param statusFile  算法状态文件内容
     * @param resultCode  归一化算法结果编码
     */
    public void completeFromStatus(Long executionId,
                                   AlgorithmStatusFile statusFile,
                                   AlgorithmResultCode resultCode) {
        completeExecution(executionId, statusFile, resultCode, statusFile.getMessage(), false);
    }

    /**
     * 使用指定结果编码完成异常算法执行收口。
     *
     * @param executionId  执行日志主键
     * @param resultCode   归一化算法结果编码
     * @param errorMessage 异常说明
     */
    public void completeAbnormal(Long executionId,
                                 AlgorithmResultCode resultCode,
                                 String errorMessage) {
        completeExecution(executionId, null, resultCode, errorMessage, false);
    }

    /**
     * 仅在数据库执行租约持续过期时抢占并完成异常收口。
     *
     * @param executionId  执行日志主键
     * @param errorMessage 异常说明
     */
    public void completeExpired(Long executionId, String errorMessage) {
        boolean terminating = AlgorithmExecutionStatus.TERMINATING.name()
                .equals(executionService.getRequired(executionId).getExecutionStatus());
        completeExecution(executionId, null,
                terminating ? AlgorithmResultCode.CANCELLED : AlgorithmResultCode.ABNORMAL_END,
                terminating ? "用户请求终止算法运算" : errorMessage, true);
    }

    /**
     * 在短事务中领取执行日志，并在事务异常时补偿释放Redis槽位。
     *
     * @return 已领取执行日志，无可执行任务或无容量时返回空
     */
    private AlgorithmExecutionLog claimInTransaction() {
        AtomicReference<AlgorithmExecutionLog> acquired = new AtomicReference<>();
        try {
            return transactionTemplate.execute(status -> claimNext(acquired));
        } catch (RuntimeException exception) {
            release(acquired.get());
            throw exception;
        }
    }

    /**
     * 锁定最早等待任务，原子占领Redis槽位并更新执行状态。
     *
     * @param acquired 保存已经占领Redis槽位的执行日志
     * @return 已领取执行日志，无任务或无容量时返回空
     */
    private AlgorithmExecutionLog claimNext(AtomicReference<AlgorithmExecutionLog> acquired) {
        AlgorithmExecutionLog execution = executionService.selectEligibleForUpdate();
        if (execution == null) {
            return null;
        }
        String workerId = workerIdentity.getWorkerId();
        if (!slotSupport.tryAcquire(execution.getExecutionId(), workerId, properties.getMaxConcurrent())) {
            return null;
        }
        execution.setWorkerId(workerId);
        acquired.set(execution);
        LocalDateTime leaseExpireTime = LocalDateTime.now().plusSeconds(properties.getLeaseSeconds());
        boolean claimed = executionService.claim(execution.getExecutionId(), workerId, leaseExpireTime);
        if (!claimed) {
            release(execution);
            acquired.set(null);
            return null;
        }
        execution.setExecutionStatus(AlgorithmExecutionStatus.RUNNING.name());
        execution.setLeaseExpireTime(leaseExpireTime);
        return execution;
    }

    /**
     * 将已领取任务提交到进程启动线程池。
     *
     * @param execution 已领取执行日志
     */
    private void submitLaunch(AlgorithmExecutionLog execution) {
        try {
            launcherExecutor.execute(() -> launch(execution));
        } catch (RejectedExecutionException exception) {
            completeAbnormal(execution.getExecutionId(),
                    AlgorithmResultCode.ABNORMAL_END, "算法进程启动线程池已满");
        }
    }

    /**
     * 调用对应业务进程处理器启动算法，并统一收口启动异常。
     *
     * @param execution 已领取执行日志
     */
    private void launch(AlgorithmExecutionLog execution) {
        try {
            startExecution(execution, componentRegistry.getRequired(execution));
        } catch (Exception exception) {
            completeAbnormal(execution.getExecutionId(), AlgorithmResultCode.ABNORMAL_END,
                    "算法进程启动失败: " + exception.getMessage());
        }
    }

    /**
     * 下载算法输入、构建进程启动说明并启动已领取的算法任务。
     *
     * @param execution 已领取算法执行日志
     * @param handlers  当前业务类型的完整处理器集合
     * @throws Exception 文件下载、命令构建或进程启动失败时抛出
     */
    private void startExecution(AlgorithmExecutionLog execution,
                                AlgorithmBusinessHandlers handlers) throws Exception {
        AlgorithmFileHandler fileHandler = handlers.fileHandler();
        fileHandler.download(AlgorithmDataContext.builder()
                .execution(execution)
                .scene(AlgorithmFileScene.INPUT)
                .build());
        AlgorithmExecutionConfig config = executionConfigService.getRequired(execution);
        Path workDirectory = fileHandler.resolveWorkDirectory(execution);
        Path inputDirectory = fileHandler.resolveInputDirectory(execution);
        Path outputDirectory = fileHandler.resolveOutputDirectory(execution);
        Path statusPath = fileHandler.resolveStatusPath(execution);
        Path logPath = fileHandler.resolveLogPath(execution);
        Files.createDirectories(outputDirectory);
        AlgorithmProcessSpec processSpec = handlers.processHandler().buildProcess(
                AlgorithmProcessContext.builder()
                        .execution(execution)
                        .config(config)
                        .inputDirectory(inputDirectory)
                        .outputDirectory(outputDirectory)
                        .statusPath(statusPath)
                        .logPath(logPath)
                        .build());
        startProcess(execution, processSpec, workDirectory, logPath);
    }

    /**
     * 根据结构化启动说明创建进程并登记运行信息。
     *
     * @param execution     算法执行日志
     * @param processSpec   结构化进程启动说明
     * @param workDirectory 算法工作目录
     * @param logPath       算法日志文件路径
     * @throws Exception 进程创建或状态登记失败时抛出
     */
    private void startProcess(AlgorithmExecutionLog execution,
                              AlgorithmProcessSpec processSpec,
                              Path workDirectory,
                              Path logPath) throws Exception {
        if (processSpec == null || processSpec.command() == null
                || processSpec.command().isEmpty()) {
            throw new ServiceException("算法进程启动说明缺少命令参数");
        }
        List<String> command = new ArrayList<>(processSpec.command());
        command.set(0, resolveExecutable(command.get(0)));
        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.directory(workDirectory.toFile());
        if (processSpec.environment() != null) {
            processBuilder.environment().putAll(processSpec.environment());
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
     * 抢占收口权、上传交接归档并发布算法完成消息。
     *
     * @param executionId 执行日志主键
     * @param statusFile  算法状态文件内容
     * @param resultCode  归一化算法结果编码
     * @param message     结果说明
     * @param expired     是否要求数据库执行租约保持过期
     */
    private void completeExecution(Long executionId,
                                   AlgorithmStatusFile statusFile,
                                   AlgorithmResultCode resultCode,
                                   String message,
                                   boolean expired) {
        boolean terminating = AlgorithmExecutionStatus.TERMINATING.name()
                .equals(executionService.getRequired(executionId).getExecutionStatus());
        if (!(expired ? executionService.beginFinalizingExpired(executionId)
                : executionService.beginFinalizing(executionId))) {
            return;
        }
        if (terminating) {
            resultCode = AlgorithmResultCode.CANCELLED;
            message = "用户请求终止算法运算";
        }
        AlgorithmExecutionLog execution = executionService.getRequired(executionId);
        if (statusFile != null) {
            execution.setProgress(statusFile.getProgress());
        }
        execution.setErrorMessage(trim(message));
        try {
            componentRegistry.getRequired(execution).fileHandler().upload(
                    AlgorithmDataContext.builder()
                            .execution(execution)
                            .scene(AlgorithmFileScene.HANDOFF)
                            .resultCode(resultCode.name())
                            .build());
            if (!executionService.markResultPending(execution)) {
                throw new IllegalStateException("算法执行日志结果待处理状态更新失败: " + executionId);
            }
            sendCompleted(executionService.getRequired(executionId), resultCode);
        } catch (Exception exception) {
            executionService.completeFinalizingFailure(executionId,
                    trim("算法执行交接归档失败: " + exception.getMessage()));
            log.error("算法执行收口失败，executionId={}", executionId, exception);
        } finally {
            release(execution);
            processRegistry.remove(executionId);
            dispatchAvailable();
        }
    }

    /**
     * 发送算法进程完成消息，交由输出消费链处理业务数据。
     *
     * @param execution  算法执行日志
     * @param resultCode 算法结果编码
     */
    private void sendCompleted(AlgorithmExecutionLog execution, AlgorithmResultCode resultCode) {
        AlgorithmMessage message = new AlgorithmMessage();
        message.setExecutionId(execution.getExecutionId());
        message.setScene(AlgorithmMessageScene.COMPLETED);
        message.setResultCode(resultCode.name());
        componentRegistry.getRequired(execution).messageHandler().send(execution, message);
    }

    /**
     * 幂等释放执行日志持有的Redis算法槽位。
     *
     * @param execution 算法执行日志
     */
    private void release(AlgorithmExecutionLog execution) {
        if (execution != null) {
            slotSupport.release(execution.getExecutionId(), execution.getWorkerId());
        }
    }

    /**
     * 截断执行日志允许记录的结果说明。
     *
     * @param message 原始说明
     * @return 截断后的说明
     */
    private String trim(String message) {
        return message == null || message.length() <= 2000 ? message : message.substring(0, 2000);
    }
}
