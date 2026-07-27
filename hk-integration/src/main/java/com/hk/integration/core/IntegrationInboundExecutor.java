package com.hk.integration.core;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.integration.auth.IntegrationAuthService;
import com.hk.integration.enums.IntegrationAuthStatus;
import com.hk.integration.enums.IntegrationDirection;
import com.hk.integration.enums.IntegrationLogStatus;
import com.hk.integration.model.*;
import com.hk.integration.spi.IntegrationApiDefinitionRepository;
import com.hk.integration.spi.IntegrationAuthRepository;
import com.hk.integration.spi.IntegrationInboundHandler;
import com.hk.integration.spi.IntegrationLogRepository;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * 第三方对外接入执行器。
 *
 * @author hk
 * @date 2026-07-27 00:00:00
 */
public class IntegrationInboundExecutor {
    /**
     * 接口定义仓储。
     */
    private final IntegrationApiDefinitionRepository apiDefinitionRepository;

    /**
     * 鉴权配置仓储。
     */
    private final IntegrationAuthRepository authRepository;

    /**
     * 日志仓储。
     */
    private final IntegrationLogRepository logRepository;

    /**
     * 鉴权服务。
     */
    private final IntegrationAuthService authService;

    /**
     * 策略注册中心。
     */
    private final IntegrationStrategyRegistry strategyRegistry;

    /**
     * 第三方接口中间表调度器。
     */
    private final IntegrationStagingDispatcher stagingDispatcher;

    /**
     * JSON 处理器。
     */
    private final ObjectMapper objectMapper;

    /**
     * 创建第三方对外接入执行器。
     *
     * @param apiDefinitionRepository 接口定义仓储
     * @param authRepository 鉴权配置仓储
     * @param logRepository 日志仓储
     * @param authService 鉴权服务
     * @param strategyRegistry 策略注册中心
     * @param objectMapper JSON 处理器
     */
    public IntegrationInboundExecutor(
            IntegrationApiDefinitionRepository apiDefinitionRepository,
            IntegrationAuthRepository authRepository,
            IntegrationLogRepository logRepository,
            IntegrationAuthService authService,
            IntegrationStrategyRegistry strategyRegistry,
            IntegrationStagingDispatcher stagingDispatcher,
            ObjectMapper objectMapper) {
        this.apiDefinitionRepository = apiDefinitionRepository;
        this.authRepository = authRepository;
        this.logRepository = logRepository;
        this.authService = authService;
        this.strategyRegistry = strategyRegistry;
        this.stagingDispatcher = stagingDispatcher;
        this.objectMapper = objectMapper;
    }

    /**
     * 执行第三方对外接入。
     *
     * @param channelCode 第三方系统编码
     * @param apiCode 第三方接口编码
     * @param requestBody 请求报文
     * @param headers 请求头参数
     * @param callerIp 调用方 IP 地址
     * @return 处理结果
     */
    public IntegrationHandleResult execute(
            String channelCode,
            String apiCode,
            String requestBody,
            Map<String, String> headers,
            String callerIp) {
        LocalDateTime startTime = LocalDateTime.now();
        IntegrationLogRecord logRecord = createLogRecord(channelCode, apiCode, requestBody, callerIp, startTime);
        try {
            IntegrationApiDefinition definition = apiDefinitionRepository
                    .findByCode(channelCode, apiCode, IntegrationDirection.INBOUND)
                    .orElseThrow(() -> new IllegalArgumentException("未配置第三方对外接入接口：" + channelCode + ":" + apiCode));
            validateDefinition(definition);
            fillDefinition(logRecord, definition);
            IntegrationAuthDefinition authDefinition = authRepository
                    .findByChannel(channelCode, IntegrationDirection.INBOUND)
                    .orElse(null);
            String authError = authService.verifyInbound(authDefinition, headers);
            if (authError != null) {
                logRecord.setAuthStatus(IntegrationAuthStatus.FAIL);
                logRecord.setAuthErrorMsg(authError);
                throw new IllegalArgumentException(authError);
            }
            logRecord.setAuthStatus(IntegrationAuthStatus.SUCCESS);
            IntegrationHandleResult result;
            if (stagingDispatcher.hasHandler(definition)) {
                result = toHandleResult(stagingDispatcher.dispatchInbound(definition, requestBody)
                        .orElseThrow(() -> new IllegalArgumentException("第三方接口中间表处理器执行失败：" + channelCode + ":" + apiCode)));
            } else {
                IntegrationInboundHandler handler = strategyRegistry.findInboundHandler(channelCode, apiCode)
                        .orElseThrow(() -> new IllegalArgumentException("未注册第三方对外接入处理器：" + channelCode + ":" + apiCode));
                IntegrationInboundContext context = new IntegrationInboundContext();
                context.setApiDefinition(definition);
                context.setRequestBody(requestBody);
                context.setHeaders(headers);
                context.setCallerIp(callerIp);
                result = handler.handle(context);
            }
            fillResult(logRecord, result);
            logRecord.setStatus(resolveStatus(result));
            return result;
        } catch (RuntimeException exception) {
            logRecord.setStatus(IntegrationLogStatus.FAIL);
            logRecord.setErrorMsg(exception.getMessage());
            throw exception;
        } finally {
            finishLog(logRecord, startTime);
        }
    }

    /**
     * 创建基础日志记录。
     *
     * @param channelCode 第三方系统编码
     * @param apiCode 第三方接口编码
     * @param requestBody 请求报文
     * @param callerIp 调用方 IP 地址
     * @param startTime 开始时间
     * @return 日志记录
     */
    private IntegrationLogRecord createLogRecord(
            String channelCode,
            String apiCode,
            String requestBody,
            String callerIp,
            LocalDateTime startTime) {
        IntegrationLogRecord record = new IntegrationLogRecord();
        record.setTraceId(UUID.randomUUID().toString());
        record.setChannelCode(channelCode);
        record.setApiCode(apiCode);
        record.setDirection(IntegrationDirection.INBOUND);
        record.setRequestBody(requestBody);
        record.setRequestCount(countRequestItems(requestBody));
        record.setCallerIp(callerIp);
        record.setStartTime(startTime);
        return record;
    }

    /**
     * 校验接口定义是否可用。
     *
     * @param definition 接口定义
     */
    private void validateDefinition(IntegrationApiDefinition definition) {
        if (!definition.isEnabled()) {
            throw new IllegalArgumentException("第三方接口未启用：" + definition.getChannelCode() + ":" + definition.getApiCode());
        }
    }

    /**
     * 填充接口定义日志字段。
     *
     * @param record 日志记录
     * @param definition 接口定义
     */
    private void fillDefinition(IntegrationLogRecord record, IntegrationApiDefinition definition) {
        record.setRequestMethod(definition.getRequestMethod());
        record.setRequestPath(definition.getRequestPath());
    }

    /**
     * 填充处理结果日志字段。
     *
     * @param record 日志记录
     * @param result 处理结果
     */
    private void fillResult(IntegrationLogRecord record, IntegrationHandleResult result) {
        if (result == null) {
            return;
        }
        record.setRequestCount(result.getRequestCount());
        record.setSuccessCount(result.getSuccessCount());
        record.setFailCount(result.getFailCount());
        record.setResponseBody(result.getMessage());
    }

    /**
     * 转换中间表处理结果为接口处理结果。
     *
     * @param stagingResult 中间表处理结果
     * @return 接口处理结果
     */
    private IntegrationHandleResult toHandleResult(IntegrationStagingHandleResult stagingResult) {
        IntegrationHandleResult result = new IntegrationHandleResult();
        result.setRequestCount(stagingResult.getTotalCount());
        result.setSuccessCount(stagingResult.getSuccessCount());
        result.setFailCount(stagingResult.getFailCount());
        result.setMessage(stagingResult.getMessage());
        return result;
    }

    /**
     * 根据处理结果判断日志状态。
     *
     * @param result 处理结果
     * @return 日志状态
     */
    private IntegrationLogStatus resolveStatus(IntegrationHandleResult result) {
        if (result != null && result.getFailCount() > 0 && result.getSuccessCount() > 0) {
            return IntegrationLogStatus.PARTIAL_SUCCESS;
        }
        if (result != null && result.getFailCount() > 0) {
            return IntegrationLogStatus.FAIL;
        }
        return IntegrationLogStatus.SUCCESS;
    }

    /**
     * 完成并保存日志。
     *
     * @param record 日志记录
     * @param startTime 开始时间
     */
    private void finishLog(IntegrationLogRecord record, LocalDateTime startTime) {
        LocalDateTime endTime = LocalDateTime.now();
        record.setEndTime(endTime);
        record.setDurationMs(Duration.between(startTime, endTime).toMillis());
        logRepository.save(record);
    }

    /**
     * 统计请求报文中的数据数量。
     *
     * @param requestBody 请求报文
     * @return 数据数量
     */
    private int countRequestItems(String requestBody) {
        try {
            JsonNode node = objectMapper.readTree(requestBody);
            if (node.isArray()) {
                return node.size();
            }
            if (node.has("records") && node.get("records").isArray()) {
                return node.get("records").size();
            }
            if (node.has("data") && node.get("data").isArray()) {
                return node.get("data").size();
            }
            return 1;
        } catch (Exception exception) {
            return 0;
        }
    }
}
