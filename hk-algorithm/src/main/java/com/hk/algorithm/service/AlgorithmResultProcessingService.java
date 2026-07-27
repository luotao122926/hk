package com.hk.algorithm.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.hk.algorithm.domain.AlgorithmBusinessProcessLog;
import com.hk.algorithm.domain.AlgorithmExecutionArtifact;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmBusinessProcessStatus;
import com.hk.algorithm.domain.model.AlgorithmCompletionEvent;
import com.hk.algorithm.domain.model.AlgorithmParseResult;
import com.hk.algorithm.extension.AlgorithmResultHandler;
import com.hk.algorithm.extension.AlgorithmResultHandlerRegistry;
import com.hk.algorithm.mapper.AlgorithmBusinessProcessLogMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.time.LocalDateTime;

/**
 * 算法输出文件业务解析服务。
 *
 * @author hk
 * @date 2026-07-27 20:20:00
 */
@Slf4j
@Service
public class AlgorithmResultProcessingService {
    /**
     * 算法执行状态服务。
     */
    private final AlgorithmExecutionStateService stateService;
    /**
     * 算法文件制品服务。
     */
    private final AlgorithmArtifactService artifactService;
    /**
     * 算法结果处理器注册中心。
     */
    private final AlgorithmResultHandlerRegistry handlerRegistry;
    /**
     * 业务解析日志数据访问接口。
     */
    private final AlgorithmBusinessProcessLogMapper processLogMapper;
    /**
     * 算法解析提醒服务。
     */
    private final AlgorithmNotifyService notifyService;

    /**
     * 创建算法输出业务解析服务。
     *
     * @param stateService 算法执行状态服务
     * @param artifactService 算法文件制品服务
     * @param handlerRegistry 算法结果处理器注册中心
     * @param processLogMapper 业务解析日志数据访问接口
     * @param notifyService 算法解析提醒服务
     */
    public AlgorithmResultProcessingService(AlgorithmExecutionStateService stateService,
                                            AlgorithmArtifactService artifactService,
                                            AlgorithmResultHandlerRegistry handlerRegistry,
                                            AlgorithmBusinessProcessLogMapper processLogMapper,
                                            AlgorithmNotifyService notifyService) {
        this.stateService = stateService;
        this.artifactService = artifactService;
        this.handlerRegistry = handlerRegistry;
        this.processLogMapper = processLogMapper;
        this.notifyService = notifyService;
    }

    /**
     * 根据完成事件中的输出文件制品主键执行幂等业务解析。
     *
     * @param event 算法完成事件
     */
    public void process(AlgorithmCompletionEvent event) {
        AlgorithmExecutionLog execution = stateService.getRequired(event.getExecutionId());
        AlgorithmResultHandler handler = handlerRegistry.find(execution.getAlgorithmCode(), execution.getBusinessType())
                .orElse(null);
        String handlerCode = handler == null ? "UNREGISTERED" : handler.getHandlerCode();
        if (alreadyProcessed(execution.getExecutionId(), handlerCode)) {
            return;
        }
        AlgorithmBusinessProcessLog processLog = createProcessingLog(execution.getExecutionId(), handlerCode);
        try {
            processLogMapper.insert(processLog);
        } catch (DuplicateKeyException exception) {
            return;
        }
        AlgorithmParseResult parseResult;
        try {
            if (handler == null) {
                throw new IllegalStateException("未注册匹配的算法业务结果处理器");
            }
            AlgorithmExecutionArtifact outputArtifact = artifactService.getRequired(event.getOutputArtifactId());
            try (InputStream inputStream = artifactService.openStream(outputArtifact)) {
                parseResult = handler.handle(execution, inputStream);
            }
            if (parseResult == null) {
                parseResult = new AlgorithmParseResult(true, "算法业务结果解析完成");
            }
            updateProcessLog(processLog, parseResult.isSuccess(), parseResult.getMessage());
        } catch (Exception exception) {
            parseResult = new AlgorithmParseResult(false, trimError(exception.getMessage()));
            updateProcessLog(processLog, false, parseResult.getMessage());
            log.warn("算法输出业务解析失败，executionId={}", execution.getExecutionId(), exception);
        }
        notifyService.notifyParseResult(execution, parseResult);
    }

    /**
     * 判断相同执行任务和处理器是否已有解析日志。
     *
     * @param executionId 执行日志主键
     * @param handlerCode 业务处理器编码
     * @return 是否已有解析日志
     */
    private boolean alreadyProcessed(Long executionId, String handlerCode) {
        return processLogMapper.selectCount(new LambdaQueryWrapper<AlgorithmBusinessProcessLog>()
                .eq(AlgorithmBusinessProcessLog::getExecutionId, executionId)
                .eq(AlgorithmBusinessProcessLog::getHandlerCode, handlerCode)) > 0;
    }

    /**
     * 创建业务解析中的日志记录。
     *
     * @param executionId 执行日志主键
     * @param handlerCode 业务处理器编码
     * @return 业务解析日志
     */
    private AlgorithmBusinessProcessLog createProcessingLog(Long executionId, String handlerCode) {
        AlgorithmBusinessProcessLog processLog = new AlgorithmBusinessProcessLog();
        processLog.setExecutionId(executionId);
        processLog.setHandlerCode(handlerCode);
        processLog.setProcessStatus(AlgorithmBusinessProcessStatus.PROCESSING.name());
        processLog.setStartTime(LocalDateTime.now());
        return processLog;
    }

    /**
     * 更新业务解析日志的最终结果。
     *
     * @param processLog 业务解析日志
     * @param success 业务解析是否成功
     * @param message 业务解析结果说明
     */
    private void updateProcessLog(AlgorithmBusinessProcessLog processLog, boolean success, String message) {
        processLogMapper.update(null, new LambdaUpdateWrapper<AlgorithmBusinessProcessLog>()
                .eq(AlgorithmBusinessProcessLog::getProcessId, processLog.getProcessId())
                .set(AlgorithmBusinessProcessLog::getProcessStatus, success
                        ? AlgorithmBusinessProcessStatus.SUCCESS.name()
                        : AlgorithmBusinessProcessStatus.FAILED.name())
                .set(AlgorithmBusinessProcessLog::getCompleteTime, LocalDateTime.now())
                .set(AlgorithmBusinessProcessLog::getErrorMessage, success ? null : trimError(message))
                .setSql("update_time = now()"));
    }

    /**
     * 截断过长的业务解析异常说明。
     *
     * @param message 原始异常说明
     * @return 截断后的异常说明
     */
    private String trimError(String message) {
        if (message == null) {
            return null;
        }
        return message.length() > 2000 ? message.substring(0, 2000) : message;
    }
}
