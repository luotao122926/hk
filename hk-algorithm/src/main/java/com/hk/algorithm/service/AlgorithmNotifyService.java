package com.hk.algorithm.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.algorithm.constant.AlgorithmMessageConstants;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmMessagePromptType;
import com.hk.algorithm.domain.model.AlgorithmNotifyPayload;
import com.hk.algorithm.domain.model.AlgorithmParseResult;
import com.hk.common.core.domain.R;
import com.hk.system.api.RemoteMessageService;
import com.hk.system.api.domain.SysMessageOutboxDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 通过 System 服务写入算法业务结果解析提示消息。
 *
 * @author hk
 * @date 2026-07-27 21:00:00
 */
@Slf4j
@Service
public class AlgorithmNotifyService {
    /**
     * 系统消息远程服务。
     */
    private final RemoteMessageService remoteMessageService;
    /**
     * JSON 序列化器。
     */
    private final ObjectMapper objectMapper;

    /**
     * 创建算法解析提示消息服务。
     *
     * @param remoteMessageService 系统消息远程服务
     * @param objectMapper JSON 序列化器
     */
    public AlgorithmNotifyService(RemoteMessageService remoteMessageService,
                                  ObjectMapper objectMapper) {
        this.remoteMessageService = remoteMessageService;
        this.objectMapper = objectMapper;
    }

    /**
     * 根据执行日志中的提醒配置向 System 服务写入系统提示消息。
     *
     * @param execution 算法执行日志
     * @param parseResult 业务解析结果
     */
    public void notifyParseResult(AlgorithmExecutionLog execution, AlgorithmParseResult parseResult) {
        if (!Boolean.TRUE.equals(execution.getNotifyEnabled())) {
            return;
        }
        try {
            AlgorithmMessagePromptType promptType = resolvePromptType(
                    execution.getMessagePromptType(), parseResult.isSuccess());
            AlgorithmNotifyPayload payload = createPayload(execution, parseResult, promptType);
            SysMessageOutboxDTO message = new SysMessageOutboxDTO();
            message.setMessageId("algorithm-parse-" + execution.getExecutionId());
            message.setBusinessType(AlgorithmMessageConstants.NOTIFY_BUSINESS_TYPE);
            message.setTopic(AlgorithmMessageConstants.NOTIFY_TOPIC);
            message.setChannel("MQ");
            message.setPayloadJson(objectMapper.writeValueAsString(payload));
            message.setTitle(payload.getTitle());
            message.setContent(payload.getMessage());
            message.setReceiversJson("[]");
            message.setMaxRetries(0);
            R<Boolean> result = remoteMessageService.saveOutbox(message);
            if (result == null || R.isError(result) || !Boolean.TRUE.equals(result.getData())) {
                throw new IllegalStateException(result == null ? "System 服务未返回结果" : result.getMsg());
            }
        } catch (Exception exception) {
            log.warn("写入算法解析系统提示消息失败，executionId={}", execution.getExecutionId(), exception);
        }
    }

    /**
     * 解析实际系统消息提示类型。
     *
     * @param configuredType 执行日志保存的提示类型
     * @param parseSuccess 业务解析是否成功
     * @return 实际系统消息提示类型
     */
    private AlgorithmMessagePromptType resolvePromptType(String configuredType, boolean parseSuccess) {
        AlgorithmMessagePromptType type = configuredType == null || configuredType.isBlank()
                ? AlgorithmMessagePromptType.AUTO : AlgorithmMessagePromptType.valueOf(configuredType);
        if (type != AlgorithmMessagePromptType.AUTO) {
            return type;
        }
        return parseSuccess ? AlgorithmMessagePromptType.SUCCESS : AlgorithmMessagePromptType.ERROR;
    }

    /**
     * 创建算法解析系统提示消息内容。
     *
     * @param execution 算法执行日志
     * @param parseResult 业务解析结果
     * @param promptType 系统消息提示类型
     * @return 系统提示消息内容
     */
    private AlgorithmNotifyPayload createPayload(AlgorithmExecutionLog execution,
                                                  AlgorithmParseResult parseResult,
                                                  AlgorithmMessagePromptType promptType) {
        AlgorithmNotifyPayload payload = new AlgorithmNotifyPayload();
        payload.setExecutionId(execution.getExecutionId());
        payload.setAlgorithmCode(execution.getAlgorithmCode());
        payload.setAlgorithmResultCode(execution.getAlgorithmResultCode());
        payload.setParseResult(parseResult.isSuccess() ? "SUCCESS" : "FAILED");
        payload.setPromptType(promptType.name());
        payload.setTitle(parseResult.isSuccess() ? "算法结果解析完成" : "算法结果解析失败");
        payload.setMessage(parseResult.getMessage());
        payload.setOutputArtifactId(execution.getOutputArtifactId());
        payload.setCompletedAt(LocalDateTime.now());
        return payload;
    }
}
