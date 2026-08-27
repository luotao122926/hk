package com.hk.integration.core;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.integration.auth.IntegrationAuthService;
import com.hk.integration.enums.IntegrationDirection;
import com.hk.integration.enums.IntegrationStatus;
import com.hk.integration.domain.IntegrationApiDefinition;
import com.hk.integration.domain.IntegrationAuthDefinition;
import com.hk.integration.domain.IntegrationLogRecord;
import com.hk.integration.model.context.IntegrationInboundContext;
import com.hk.integration.model.response.IntegrationHandleResult;
import com.hk.integration.service.IntegrationApiDefinitionService;
import com.hk.integration.service.IntegrationAuthDefinitionService;
import com.hk.integration.service.IntegrationLogRecordService;
import com.hk.integration.spi.IntegrationInboundHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
     * 日志记录器。
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(IntegrationInboundExecutor.class);
    /**
     * 第三方接口定义服务。
     */
    private final IntegrationApiDefinitionService apiDefinitionService;

    /**
     * 第三方接口鉴权配置服务。
     */
    private final IntegrationAuthDefinitionService authDefinitionService;

    /**
     * 第三方接口独立鉴权服务。
     */
    private final IntegrationAuthService authService;

    /**
     * 第三方接口访问日志服务。
     */
    private final IntegrationLogRecordService logRecordService;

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
     * @param apiDefinitionService  第三方接口定义服务
     * @param authDefinitionService 第三方接口鉴权配置服务
     * @param authService           第三方接口独立鉴权服务
     * @param logRecordService      第三方接口访问日志服务
     * @param strategyRegistry      策略注册中心
     * @param stagingDispatcher     中间表数据调度器
     * @param objectMapper          JSON 处理器
     */
    public IntegrationInboundExecutor(
            IntegrationApiDefinitionService apiDefinitionService,
            IntegrationAuthDefinitionService authDefinitionService,
            IntegrationAuthService authService,
            IntegrationLogRecordService logRecordService,
            IntegrationStrategyRegistry strategyRegistry,
            IntegrationStagingDispatcher stagingDispatcher,
            ObjectMapper objectMapper) {
        this.apiDefinitionService = apiDefinitionService;
        this.authDefinitionService = authDefinitionService;
        this.authService = authService;
        this.logRecordService = logRecordService;
        this.strategyRegistry = strategyRegistry;
        this.stagingDispatcher = stagingDispatcher;
        this.objectMapper = objectMapper;
    }

    /**
     * 执行第三方对外接入。
     *
     * @param channelCode   第三方系统编码
     * @param apiCode       第三方接口编码
     * @param requestBody   请求报文
     * @param headers       请求头参数
     * @param queries       查询参数
     * @param requestMethod 实际请求方法
     * @param requestPath   实际请求路径
     * @param callerIp      调用方 IP 地址
     * @return 处理结果
     */
    public IntegrationHandleResult execute(
            String channelCode,
            String apiCode,
            String requestBody,
            Map<String, String> headers,
            Map<String, String> queries,
            String requestMethod,
            String requestPath,
            String callerIp) {
        LocalDateTime startTime = LocalDateTime.now();
        IntegrationLogRecord logRecord = createLogRecord(channelCode, apiCode, requestBody, callerIp, startTime);
        try {
            IntegrationApiDefinition definition = apiDefinitionService
                    .findByCode(channelCode, apiCode, IntegrationDirection.INBOUND)
                    .orElseThrow(() -> new IllegalArgumentException("未配置第三方对外接入接口：" + channelCode + ":" + apiCode));
            validateDefinition(definition);
            fillDefinition(logRecord, definition);
            IntegrationAuthDefinition authDefinition = authDefinitionService
                    .findByChannel(channelCode, IntegrationDirection.INBOUND)
                    .orElse(null);
            String authError = authService.verifyInbound(authDefinition, headers, queries,
                    requestBody, requestMethod, requestPath);
            if (authError != null) {
                logRecord.setAuthStatus(IntegrationStatus.FAILED);
                logRecord.setAuthErrorMsg(authError);
                throw new IllegalArgumentException(authError);
            }
            logRecord.setAuthStatus(IntegrationStatus.SUCCESS);
            IntegrationInboundHandler handler = strategyRegistry.findInboundHandler(channelCode, apiCode)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "未注册第三方访问当前服务处理器：" + channelCode + ":" + apiCode));
            IntegrationHandleResult result;
            if (handler.getDataHandler() != null) {
                result = stagingDispatcher.dispatchInbound(definition, requestBody, handler.getDataHandler());
            } else {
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
            logRecord.setStatus(IntegrationStatus.FAILED);
            logRecord.setErrorMsg(exception.getClass().getSimpleName());
            throw exception;
        } finally {
            finishLog(logRecord, startTime);
        }
    }

    /**
     * 创建基础日志记录。
     *
     * @param channelCode 第三方系统编码
     * @param apiCode     第三方接口编码
     * @param requestBody 请求报文
     * @param callerIp    调用方 IP 地址
     * @param startTime   开始时间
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
     * @param record     日志记录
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
    }

    /**
     * 根据处理结果判断日志状态。
     *
     * @param result 处理结果
     * @return 日志状态
     */
    private IntegrationStatus resolveStatus(IntegrationHandleResult result) {
        if (result != null && result.getFailCount() > 0 && result.getSuccessCount() > 0) {
            return IntegrationStatus.PARTIAL_SUCCESS;
        }
        if (result != null && result.getFailCount() > 0) {
            return IntegrationStatus.FAILED;
        }
        return IntegrationStatus.SUCCESS;
    }

    /**
     * 完成并保存日志。
     *
     * @param record    日志记录
     * @param startTime 开始时间
     */
    private void finishLog(IntegrationLogRecord record, LocalDateTime startTime) {
        LocalDateTime endTime = LocalDateTime.now();
        record.setEndTime(endTime);
        record.setDurationMs(Duration.between(startTime, endTime).toMillis());
        try {
            logRecordService.save(record);
        } catch (RuntimeException exception) {
            LOGGER.warn("第三方接口统计日志保存失败，traceId={}，异常类型={}",
                    record.getTraceId(), exception.getClass().getSimpleName());
        }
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
