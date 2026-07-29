package com.hk.algorithm.component.defaultcomponent;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.algorithm.component.AlgorithmMessageHandler;
import com.hk.algorithm.config.AlgorithmExecutionProperties;
import com.hk.algorithm.constant.AlgorithmMessageConstants;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import com.hk.algorithm.domain.enums.AlgorithmExecutionStatus;
import com.hk.algorithm.domain.enums.AlgorithmFileScene;
import com.hk.algorithm.domain.enums.AlgorithmMessagePromptType;
import com.hk.algorithm.domain.enums.AlgorithmMessageScene;
import com.hk.algorithm.domain.enums.AlgorithmResultCode;
import com.hk.algorithm.domain.model.AlgorithmFileContext;
import com.hk.algorithm.domain.model.AlgorithmMessage;
import com.hk.algorithm.domain.model.AlgorithmMessageContext;
import com.hk.algorithm.domain.model.AlgorithmNotifyPayload;
import com.hk.algorithm.domain.model.AlgorithmParseResult;
import com.hk.algorithm.service.AlgorithmExecutionCoordinator;
import com.hk.algorithm.service.AlgorithmExecutionStateService;
import com.hk.common.core.domain.R;
import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.gateway.MessagePublisher;
import com.hk.message.core.model.MessageCommand;
import com.hk.system.api.RemoteMessageService;
import com.hk.system.api.domain.SysMessageOutboxDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * AP 业务算法消息处理器，统一负责生命周期消息发送、消费、唤醒和系统提示。
 *
 * @author hk
 * @date 2026-07-29 12:25:00
 */
@Slf4j
@Component
public class DefaultAlgorithmMessageHandler implements AlgorithmMessageHandler {

    /**
     * 统一消息发布器。
     */
    private final MessagePublisher messagePublisher;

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
     * 算法调度协调器提供器。
     */
    private final ObjectProvider<AlgorithmExecutionCoordinator> coordinatorProvider;

    /**
     * 系统消息远程服务。
     */
    private final RemoteMessageService remoteMessageService;

    /**
     * JSON 数据转换器。
     */
    private final ObjectMapper objectMapper;

    /**
     * 创建 AP 业务算法消息处理器。
     *
     * @param messagePublisher 统一消息发布器
     * @param properties 算法执行配置
     * @param fileHandler AP 业务文件处理器
     * @param stateService 算法执行状态服务
     * @param coordinatorProvider 算法调度协调器提供器
     * @param remoteMessageService 系统消息远程服务
     * @param objectMapper JSON 数据转换器
     */
    public DefaultAlgorithmMessageHandler(MessagePublisher messagePublisher,
                                          AlgorithmExecutionProperties properties,
                                          DefaultAlgorithmFileHandler fileHandler,
                                          AlgorithmExecutionStateService stateService,
                                          ObjectProvider<AlgorithmExecutionCoordinator> coordinatorProvider,
                                          RemoteMessageService remoteMessageService,
                                          ObjectMapper objectMapper) {
        this.messagePublisher = messagePublisher;
        this.properties = properties;
        this.fileHandler = fileHandler;
        this.stateService = stateService;
        this.coordinatorProvider = coordinatorProvider;
        this.remoteMessageService = remoteMessageService;
        this.objectMapper = objectMapper;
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
     * 发送算法生命周期消息或系统提示消息。
     *
     * @param context 算法消息上下文
     */
    @Override
    public void send(AlgorithmMessageContext context) {
        AlgorithmMessageScene scene = context.getMessage().getScene();
        if (scene == AlgorithmMessageScene.NOTIFY) {
            sendNotify(context);
            return;
        }
        AlgorithmExecutionProperties.BusinessPolicy policy =
                properties.getRequiredBusinessPolicy(context.getExecution().getBusinessType());
        messagePublisher.publish(MessageCommand.builder()
                .messageId(messageId(context.getExecution().getExecutionId(), scene))
                .businessType(AlgorithmMessageConstants.BUSINESS_TYPE)
                .topic(AlgorithmMessageConstants.TOPIC)
                .payload(context.getMessage())
                .channels(new MessageChannelType[]{policy.getMessageChannel()})
                .maxRetries(0)
                .build());
    }

    /**
     * 消费已经获得执行日志状态处理权的算法生命周期消息。
     *
     * @param context 算法消息上下文
     * @throws Exception 文件或业务处理失败时抛出
     */
    @Override
    public void consume(AlgorithmMessageContext context) throws Exception {
        if (context.getMessage().getScene() == AlgorithmMessageScene.SUBMITTED) {
            consumeSubmitted(context);
            return;
        }
        if (context.getMessage().getScene() == AlgorithmMessageScene.COMPLETED) {
            consumeCompleted(context);
            return;
        }
        throw new IllegalArgumentException("不支持直接消费的算法消息场景: "
                + context.getMessage().getScene());
    }

    /**
     * 唤醒同一业务类型中下一条可运行任务。
     *
     * @param context 算法消息上下文
     */
    @Override
    public void wakeup(AlgorithmMessageContext context) {
        AlgorithmExecutionCoordinator coordinator = coordinatorProvider.getIfAvailable();
        if (coordinator != null) {
            coordinator.tryDispatch(context.getExecution().getBusinessType());
        }
    }

    /**
     * 消费提交消息并生成输入归档后进入等待执行状态。
     *
     * @param context 算法消息上下文
     * @throws Exception 输入处理失败时抛出
     */
    private void consumeSubmitted(AlgorithmMessageContext context) throws Exception {
        AlgorithmFileContext fileContext = AlgorithmFileContext.builder()
                .execution(context.getExecution())
                .scene(AlgorithmFileScene.INPUT)
                .businessData(context.getMessage().getPayload())
                .build();
        try {
            fileHandler.prepareInput(fileContext);
            fileHandler.upload(fileContext);
            if (!stateService.queueAfterAssembly(context.getExecution().getExecutionId())) {
                throw new IllegalStateException("算法输入组装状态已变化");
            }
        } finally {
            fileHandler.cleanup(fileContext);
        }
        wakeup(context);
    }

    /**
     * 消费算法进程完成消息并解析、归档输出文件。
     *
     * @param context 算法消息上下文
     */
    private void consumeCompleted(AlgorithmMessageContext context) {
        AlgorithmExecutionLog execution = context.getExecution();
        AlgorithmFileContext handoff = AlgorithmFileContext.builder()
                .execution(execution)
                .scene(AlgorithmFileScene.HANDOFF)
                .resultCode(context.getMessage().getResultCode())
                .build();
        AlgorithmParseResult parseResult;
        AlgorithmExecutionStatus finalStatus;
        try {
            fileHandler.download(handoff);
            parseResult = fileHandler.processOutput(handoff);
            AlgorithmFileContext archive = AlgorithmFileContext.builder()
                    .execution(execution)
                    .scene(AlgorithmFileScene.FINAL_ARCHIVE)
                    .resultCode(context.getMessage().getResultCode())
                    .build();
            fileHandler.upload(archive);
            finalStatus = parseResult.isSuccess()
                    ? resultStatus(context.getMessage().getResultCode()) : AlgorithmExecutionStatus.ABNORMAL;
        } catch (Exception exception) {
            parseResult = new AlgorithmParseResult(false, trim(exception.getMessage()));
            finalStatus = AlgorithmExecutionStatus.ABNORMAL;
            log.warn("算法输出处理失败，executionId={}", execution.getExecutionId(), exception);
        }
        try {
            fileHandler.cleanup(handoff);
        } catch (Exception exception) {
            log.warn("算法临时文件清理失败，executionId={}", execution.getExecutionId(), exception);
        }
        if (!stateService.completeResult(execution.getExecutionId(), finalStatus,
                trim(parseResult.getMessage()), execution.getProgress())) {
            throw new IllegalStateException("算法执行最终状态更新失败: " + execution.getExecutionId());
        }
        AlgorithmMessage notifyMessage = new AlgorithmMessage();
        notifyMessage.setExecutionId(execution.getExecutionId());
        notifyMessage.setScene(AlgorithmMessageScene.NOTIFY);
        notifyMessage.setResultCode(context.getMessage().getResultCode());
        send(AlgorithmMessageContext.builder()
                .execution(stateService.getRequired(execution.getExecutionId()))
                .message(notifyMessage)
                .parseResult(parseResult)
                .build());
    }

    /**
     * 根据配置向 System 服务写入算法处理结果提示。
     *
     * @param context 算法消息上下文
     */
    private void sendNotify(AlgorithmMessageContext context) {
        AlgorithmExecutionProperties.BusinessPolicy policy =
                properties.getRequiredBusinessPolicy(context.getExecution().getBusinessType());
        if (!policy.isNotifyEnabled()) {
            return;
        }
        try {
            AlgorithmParseResult parseResult = context.getParseResult();
            AlgorithmMessagePromptType promptType = resolvePromptType(
                    policy.getMessagePromptType(), parseResult.isSuccess());
            AlgorithmNotifyPayload payload = new AlgorithmNotifyPayload();
            payload.setExecutionId(context.getExecution().getExecutionId());
            payload.setAlgorithmCode(context.getExecution().getAlgorithmCode());
            payload.setAlgorithmResultCode(context.getMessage().getResultCode());
            payload.setParseResult(parseResult.isSuccess() ? "SUCCESS" : "FAILED");
            payload.setPromptType(promptType.name());
            payload.setTitle(parseResult.isSuccess() ? "算法结果解析完成" : "算法结果解析失败");
            payload.setMessage(parseResult.getMessage());
            payload.setCompletedAt(LocalDateTime.now());
            SysMessageOutboxDTO message = new SysMessageOutboxDTO();
            message.setMessageId("algorithm-notify:" + context.getExecution().getExecutionId());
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
            log.warn("写入算法结果系统提示消息失败，executionId={}",
                    context.getExecution().getExecutionId(), exception);
        }
    }

    /**
     * 根据算法结果编码生成最终执行状态。
     *
     * @param resultCode 算法结果编码
     * @return 最终执行状态
     */
    private AlgorithmExecutionStatus resultStatus(String resultCode) {
        if (AlgorithmResultCode.SUCCESS.name().equals(resultCode)) {
            return AlgorithmExecutionStatus.SUCCESS;
        }
        if (AlgorithmResultCode.FAILED.name().equals(resultCode)) {
            return AlgorithmExecutionStatus.FAILED;
        }
        if (AlgorithmResultCode.CANCELLED.name().equals(resultCode)) {
            return AlgorithmExecutionStatus.CANCELLED;
        }
        if (AlgorithmResultCode.TIMEOUT.name().equals(resultCode)) {
            return AlgorithmExecutionStatus.TIMEOUT;
        }
        return AlgorithmExecutionStatus.ABNORMAL;
    }

    /**
     * 解析自动系统消息提示类型。
     *
     * @param configuredType 已配置提示类型
     * @param success 业务处理是否成功
     * @return 实际提示类型
     */
    private AlgorithmMessagePromptType resolvePromptType(AlgorithmMessagePromptType configuredType,
                                                         boolean success) {
        AlgorithmMessagePromptType type = configuredType == null
                ? AlgorithmMessagePromptType.AUTO : configuredType;
        return type == AlgorithmMessagePromptType.AUTO
                ? (success ? AlgorithmMessagePromptType.SUCCESS : AlgorithmMessagePromptType.ERROR) : type;
    }

    /**
     * 生成可重复计算的算法生命周期消息标识。
     *
     * @param executionId 执行日志主键
     * @param scene 消息场景
     * @return 消息唯一标识
     */
    private String messageId(Long executionId, AlgorithmMessageScene scene) {
        return "algorithm:" + executionId + ":" + scene.name();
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
