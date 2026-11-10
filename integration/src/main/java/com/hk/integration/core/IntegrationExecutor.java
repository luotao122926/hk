package com.hk.integration.core;

import com.hk.common.core.trace.TraceContext;

import com.hk.integration.auth.IntegrationAuthService;
import com.hk.integration.domain.IntegrationApiDefinition;
import com.hk.integration.domain.IntegrationAuthDefinition;
import com.hk.integration.domain.IntegrationLogRecord;
import com.hk.integration.enums.IntegrationAuthType;
import com.hk.integration.enums.IntegrationDirection;
import com.hk.integration.enums.IntegrationOperationType;
import com.hk.integration.enums.IntegrationStatus;
import com.hk.integration.model.context.IntegrationInboundContext;
import com.hk.integration.model.context.IntegrationOutboundContext;
import com.hk.integration.model.request.IntegrationOutboundRequest;
import com.hk.integration.model.response.IntegrationHandleResult;
import com.hk.integration.model.response.IntegrationPageResult;
import com.hk.integration.model.response.IntegrationPullTaskResult;
import com.hk.integration.service.IntegrationApiDefinitionService;
import com.hk.integration.service.IntegrationAuthDefinitionService;
import com.hk.integration.service.IntegrationLogRecordService;
import com.hk.integration.spi.IntegrationInboundHandler;
import com.hk.integration.spi.IntegrationOutboundHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;

/**
 * 第三方接口统一执行器。
 *
 * @author hk
 * @date 2026-08-27 12:00:00
 */
public class IntegrationExecutor {

    /**
     * 日志记录器。
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(IntegrationExecutor.class);

    /**
     * 异步任务结果保留毫秒数。
     */
    private static final long TASK_RETENTION_MILLIS = 30L * 60L * 1000L;

    /**
     * 最大异步任务结果数量。
     */
    private static final int MAX_TASK_RESULT_COUNT = 1000;

    private final IntegrationApiDefinitionService apiDefinitionService;

    private final IntegrationAuthDefinitionService authDefinitionService;

    private final IntegrationLogRecordService logRecordService;

    private final IntegrationAuthService authService;

    private final IntegrationStrategyRegistry strategyRegistry;

    private final IntegrationStagingDispatcher stagingDispatcher;

    /**
     * 第三方接口异步拉取任务执行器。
     */
    private final Executor pullTaskExecutor;

    /**
     * JSON 处理器。
     */
    private final ObjectMapper objectMapper;

    /**
     * 第三方接口异步拉取任务结果缓存。
     */
    private final ConcurrentHashMap<String, IntegrationPullTaskResult> pullTaskResultMap = new ConcurrentHashMap<>();

    /**
     * 第三方接口异步拉取任务创建时间缓存。
     */
    private final ConcurrentHashMap<String, Long> pullTaskCreateTimeMap = new ConcurrentHashMap<>();

    /**
     * 创建主动访问第三方接口执行器。
     *
     * @param apiDefinitionService  第三方接口定义服务
     * @param authDefinitionService 第三方接口鉴权配置服务
     * @param logRecordService      第三方接口访问日志服务
     * @param authService           第三方接口独立鉴权服务
     * @param strategyRegistry      策略注册中心
     * @param stagingDispatcher     第三方接口中间表调度器
     * @param pullTaskExecutor      异步拉取任务执行器
     * @param objectMapper          JSON 处理器
     */
    public IntegrationExecutor(
            IntegrationApiDefinitionService apiDefinitionService,
            IntegrationAuthDefinitionService authDefinitionService,
            IntegrationLogRecordService logRecordService,
            IntegrationAuthService authService,
            IntegrationStrategyRegistry strategyRegistry,
            IntegrationStagingDispatcher stagingDispatcher,
            Executor pullTaskExecutor,
            ObjectMapper objectMapper) {
        this.apiDefinitionService = apiDefinitionService;
        this.authDefinitionService = authDefinitionService;
        this.logRecordService = logRecordService;
        this.authService = authService;
        this.strategyRegistry = strategyRegistry;
        this.stagingDispatcher = stagingDispatcher;
        this.pullTaskExecutor = pullTaskExecutor;
        this.objectMapper = objectMapper;
    }

    /**
     * 执行第三方对内接入。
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
    public IntegrationHandleResult executeInbound(
            String channelCode,
            String apiCode,
            String requestBody,
            Map<String, String> headers,
            Map<String, String> queries,
            String requestMethod,
            String requestPath,
            String callerIp) {
        LocalDateTime startTime = LocalDateTime.now();
        IntegrationLogRecord logRecord = createInboundLogRecord(
                channelCode, apiCode, requestBody, callerIp, startTime);
        try {
            IntegrationApiDefinition definition = requireDefinition(
                    channelCode,
                    apiCode,
                    IntegrationDirection.INBOUND,
                    null,
                    "未配置第三方对内接入接口：" + channelCode + ":" + apiCode);
            logRecord.setRequestMethod(definition.getRequestMethod());
            logRecord.setRequestPath(definition.getRequestPath());
            IntegrationAuthDefinition authDefinition = findAuthDefinition(channelCode, IntegrationDirection.INBOUND);
            if (isAuthRequired(authDefinition)) {
                String authError = authService.verifyInbound(
                        authDefinition, headers, queries, requestBody, requestMethod, requestPath);
                if (authError != null) {
                    logRecord.setAuthStatus(IntegrationStatus.FAILED);
                    logRecord.setAuthErrorMsg(authError);
                    throw new IllegalArgumentException(authError);
                }
            }
            logRecord.setAuthStatus(resolveAuthStatus(authDefinition));
            IntegrationInboundHandler handler = requireInboundHandler(channelCode, apiCode);
            IntegrationHandleResult result = executeInboundHandler(
                    handler, definition, requestBody, headers, callerIp);
            fillInboundResult(logRecord, result);
            logRecord.setStatus(resolveStatus(result).name());
            return result;
        } catch (RuntimeException exception) {
            logRecord.setStatus(IntegrationStatus.FAILED.name());
            logRecord.setErrorMsg(exception.getClass().getSimpleName());
            throw exception;
        } finally {
            finishLog(logRecord, startTime);
        }
    }

    /**
     * 执行对内接入业务处理器。
     *
     * @param handler     对内接入处理器
     * @param definition  接口定义
     * @param requestBody 请求报文
     * @param headers     请求头参数
     * @param callerIp    调用方 IP 地址
     * @return 处理结果
     */
    private IntegrationHandleResult executeInboundHandler(
            IntegrationInboundHandler handler,
            IntegrationApiDefinition definition,
            String requestBody,
            Map<String, String> headers,
            String callerIp) {
        if (handler.getDataHandler() != null) {
            return stagingDispatcher.dispatchInbound(definition, requestBody, handler.getDataHandler());
        }
        IntegrationInboundContext context = new IntegrationInboundContext();
        context.setApiDefinition(definition);
        context.setRequestBody(requestBody);
        context.setHeaders(headers);
        context.setCallerIp(callerIp);
        return handler.handle(context);
    }

    /**
     * 创建对内接入日志记录。
     *
     * @param channelCode 第三方系统编码
     * @param apiCode     第三方接口编码
     * @param requestBody 请求报文
     * @param callerIp    调用方 IP 地址
     * @param startTime   开始时间
     * @return 日志记录
     */
    private IntegrationLogRecord createInboundLogRecord(
            String channelCode,
            String apiCode,
            String requestBody,
            String callerIp,
            LocalDateTime startTime) {
        IntegrationLogRecord record = new IntegrationLogRecord();
        record.setTraceId(TraceContext.resolve(TraceContext.current()));
        record.setChannelCode(channelCode);
        record.setApiCode(apiCode);
        record.setDirection(IntegrationDirection.INBOUND);
        record.setRequestCount(countRequestItems(requestBody));
        record.setCallerIp(callerIp);
        record.setStartTime(startTime);
        return record;
    }

    /**
     * 填充对内接入处理结果日志字段。
     *
     * @param record 日志记录
     * @param result 处理结果
     */
    private void fillInboundResult(IntegrationLogRecord record, IntegrationHandleResult result) {
        if (result != null) {
            record.setRequestCount(result.getRequestCount());
            record.setSuccessCount(result.getSuccessCount());
            record.setFailCount(result.getFailCount());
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

    /**
     * 执行主动访问第三方接口。
     *
     * @param channelCode 第三方系统编码
     * @param apiCode     第三方接口编码
     * @param request     分页请求
     * @return 汇总处理结果
     */
    public IntegrationHandleResult execute(String channelCode, String apiCode, IntegrationOutboundRequest request) {
        IntegrationApiDefinition definition = requireDefinition(channelCode, apiCode, IntegrationDirection.OUTBOUND,
                IntegrationOperationType.PULL, "未配置主动获取第三方接口：" + channelCode + ":" + apiCode);
        IntegrationOutboundHandler handler = requireOutboundHandler(
                channelCode, apiCode, IntegrationOperationType.PULL);
        IntegrationAuthDefinition authDefinition = findAuthDefinition(channelCode, IntegrationDirection.OUTBOUND);
        if (!definition.isBatchEnabled()) {
            return executeSinglePull(definition, handler, authDefinition, request);
        }
        return executeBatchPull(definition, handler, authDefinition, request);
    }

    /**
     * 执行单次主动获取第三方接口。
     *
     * @param definition     接口定义
     * @param handler        主动访问处理器
     * @param authDefinition 鉴权定义
     * @param request        主动获取请求
     * @return 汇总处理结果
     */
    private IntegrationHandleResult executeSinglePull(
            IntegrationApiDefinition definition,
            IntegrationOutboundHandler handler,
            IntegrationAuthDefinition authDefinition,
            IntegrationOutboundRequest request) {
        IntegrationOutboundRequest singleRequest = request == null ? new IntegrationOutboundRequest() : copyRequest(request);
        IntegrationOutboundContext context = createPullContext(definition, authDefinition, singleRequest);
        IntegrationPageResult<?> result = executePullOnce(definition, handler, context);
        IntegrationHandleResult summary = new IntegrationHandleResult();
        fillSummary(summary, definition, handler, result);
        summary.setMessage("主动获取第三方接口完成");
        return summary;
    }

    /**
     * 执行分批主动获取第三方接口。
     *
     * @param definition     接口定义
     * @param handler        主动访问处理器
     * @param authDefinition 鉴权定义
     * @param request        主动获取请求
     * @return 汇总处理结果
     */
    private IntegrationHandleResult executeBatchPull(
            IntegrationApiDefinition definition,
            IntegrationOutboundHandler handler,
            IntegrationAuthDefinition authDefinition,
            IntegrationOutboundRequest request) {
        validateBatchConfiguration(definition);
        IntegrationHandleResult summary = new IntegrationHandleResult();
        List<Object> allRecords = new ArrayList<>();
        IntegrationOutboundRequest currentRequest = request == null ? new IntegrationOutboundRequest() : copyRequest(request);
        currentRequest.setPageNo(resolveBatchStartNo(definition));
        currentRequest.setPageSize(resolveBatchSize(definition));
        IntegrationOutboundContext firstContext = createPullContext(definition, authDefinition, currentRequest);
        IntegrationPageResult<?> firstResult = executePullOnce(definition, handler, firstContext);
        appendRecords(allRecords, firstResult);

        int totalBatchCount = handler.resolveTotalBatchCount(firstContext, firstResult);
        if (totalBatchCount > 0) {
            validateBatchCount(totalBatchCount, definition);
            IntegrationPageResult<?> currentResult = firstResult;
            for (int index = 1; index < totalBatchCount; index++) {
                prepareNextBatch(currentRequest, currentResult);
                IntegrationOutboundContext context = createPullContext(definition, authDefinition, currentRequest);
                currentResult = executePullOnce(definition, handler, context);
                appendRecords(allRecords, currentResult);
            }
        } else {
            executePullByNextFlag(allRecords, definition, handler, authDefinition, currentRequest, firstResult);
        }
        fillBatchSummary(summary, definition, handler, allRecords);
        summary.setMessage("主动分批获取第三方接口完成");
        return summary;
    }

    /**
     * 将当前批次数据追加到分批拉取汇总列表。
     *
     * @param allRecords 全部批次数据
     * @param pageResult 当前批次结果
     */
    private void appendRecords(List<Object> allRecords, IntegrationPageResult<?> pageResult) {
        if (pageResult != null && pageResult.getRecords() != null) {
            allRecords.addAll(pageResult.getRecords());
        }
    }

    /**
     * 汇总全部批次数据并统一处理中间表。
     *
     * @param summary    汇总处理结果
     * @param definition 接口定义
     * @param handler    当前服务访问第三方处理器
     * @param allRecords 全部批次数据
     */
    private void fillBatchSummary(
            IntegrationHandleResult summary,
            IntegrationApiDefinition definition,
            IntegrationOutboundHandler handler,
            List<Object> allRecords) {
        IntegrationPageResult<Object> aggregateResult = new IntegrationPageResult<>();
        aggregateResult.setRecords(allRecords);
        aggregateResult.setTotal((long) allRecords.size());
        fillSummary(summary, definition, handler, aggregateResult);
    }

    /**
     * 填充主动访问汇总结果。
     *
     * @param summary    汇总处理结果
     * @param definition 接口定义
     * @param handler    当前服务访问第三方处理器
     * @param pageResult 单次访问结果
     */
    private void fillSummary(
            IntegrationHandleResult summary,
            IntegrationApiDefinition definition,
            IntegrationOutboundHandler handler,
            IntegrationPageResult<?> pageResult) {
        int size = countRecords(pageResult);
        IntegrationHandleResult stagingResult = handler.getDataHandler() == null
                ? null
                : stagingDispatcher.dispatchOutbound(definition, pageResult, handler.getDataHandler());
        summary.setRequestCount(summary.getRequestCount() + resolveRequestCount(size, stagingResult));
        summary.setSuccessCount(summary.getSuccessCount() + resolveSuccessCount(size, stagingResult));
        summary.setFailCount(summary.getFailCount() + resolveFailCount(stagingResult));
    }

    /**
     * 准备下一批主动获取请求参数。
     *
     * @param request    当前分批请求
     * @param pageResult 当前批次结果
     */
    private void prepareNextBatch(IntegrationOutboundRequest request, IntegrationPageResult<?> pageResult) {
        request.setPageNo(request.getPageNo() == null ? 2 : request.getPageNo() + 1);
        request.setCursor(pageResult == null ? null : pageResult.getNextCursor());
    }

    /**
     * 在处理器无法提前确定总次数时依据下一批标记继续获取。
     *
     * @param definition     接口定义
     * @param handler        主动获取处理器
     * @param authDefinition 鉴权定义
     * @param request        当前分批请求
     * @param firstResult    首次请求结果
     */
    private void executePullByNextFlag(
            List<Object> allRecords,
            IntegrationApiDefinition definition,
            IntegrationOutboundHandler handler,
            IntegrationAuthDefinition authDefinition,
            IntegrationOutboundRequest request,
            IntegrationPageResult<?> firstResult) {
        IntegrationPageResult<?> currentResult = firstResult;
        int batchCount = 1;
        int maxBatchCount = resolveMaxBatchCount(definition);
        while (currentResult != null && Boolean.TRUE.equals(currentResult.getHasNext())) {
            if (batchCount >= maxBatchCount) {
                throw new IllegalArgumentException("主动获取批次数超过配置上限：" + maxBatchCount);
            }
            prepareNextBatch(request, currentResult);
            IntegrationOutboundContext context = createPullContext(definition, authDefinition, request);
            currentResult = executePullOnce(definition, handler, context);
            appendRecords(allRecords, currentResult);
            batchCount++;
        }
    }

    /**
     * 校验处理器返回的总批次数。
     *
     * @param totalBatchCount 总批次数
     * @param definition      接口定义
     */
    private void validateBatchCount(int totalBatchCount, IntegrationApiDefinition definition) {
        if (totalBatchCount < 1) {
            throw new IllegalArgumentException("主动访问总批次数必须大于零");
        }
        int maxBatchCount = resolveMaxBatchCount(definition);
        if (totalBatchCount > maxBatchCount) {
            throw new IllegalArgumentException("主动访问批次数超过配置上限：" + maxBatchCount);
        }
    }

    /**
     * 获取有效起始批次序号。
     *
     * @param definition 接口定义
     * @return 起始批次序号
     */
    private int resolveBatchStartNo(IntegrationApiDefinition definition) {
        return definition.getBatchStartNo() == null ? 1 : definition.getBatchStartNo();
    }

    /**
     * 获取有效单批数据数量。
     *
     * @param definition 接口定义
     * @return 单批数据数量
     */
    private int resolveBatchSize(IntegrationApiDefinition definition) {
        if (definition.getBatchSize() == null || definition.getBatchSize() <= 0) {
            throw new IllegalArgumentException("单批数据数量必须大于零");
        }
        return definition.getBatchSize();
    }

    /**
     * 获取有效最大批次数。
     *
     * @param definition 接口定义
     * @return 最大批次数
     */
    private int resolveMaxBatchCount(IntegrationApiDefinition definition) {
        if (definition.getMaxBatchCount() == null || definition.getMaxBatchCount() <= 0) {
            throw new IllegalArgumentException("最大批次数必须大于零");
        }
        return definition.getMaxBatchCount();
    }

    /**
     * 校验分批请求配置。
     *
     * @param definition 接口定义
     */
    private void validateBatchConfiguration(IntegrationApiDefinition definition) {
        resolveBatchSize(definition);
        resolveMaxBatchCount(definition);
        if (definition.getBatchStartNo() == null || definition.getBatchStartNo() < 0) {
            throw new IllegalArgumentException("起始批次序号不能小于零");
        }
        if (definition.getBatchParamPosition() == null) {
            throw new IllegalArgumentException("必须配置分批参数放置位置");
        }
        if (definition.getBatchNoParam() == null || definition.getBatchNoParam().isBlank()) {
            throw new IllegalArgumentException("必须配置批次序号参数名称");
        }
        if (definition.getBatchSizeParam() == null || definition.getBatchSizeParam().isBlank()) {
            throw new IllegalArgumentException("必须配置单批数量参数名称");
        }
    }

    /**
     * 统计分页结果中的数据数量。
     *
     * @param pageResult 分页结果
     * @return 数据数量
     */
    private int countRecords(IntegrationPageResult<?> pageResult) {
        return pageResult == null || pageResult.getRecords() == null ? 0 : pageResult.getRecords().size();
    }

    /**
     * 向第三方接口推送数据。
     *
     * @param channelCode 第三方系统编码
     * @param apiCode     第三方接口编码
     * @param request     推送请求
     * @return 推送汇总结果
     */
    public IntegrationHandleResult push(
            String channelCode,
            String apiCode,
            IntegrationOutboundRequest request) {
        IntegrationApiDefinition definition = apiDefinitionService
                .findByCode(channelCode, apiCode, IntegrationDirection.OUTBOUND, IntegrationOperationType.PUSH)
                .orElseThrow(() -> new IllegalArgumentException("未配置主动推送第三方接口：" + channelCode + ":" + apiCode));
        if (!definition.isEnabled()) {
            throw new IllegalArgumentException("主动推送第三方接口未启用：" + channelCode + ":" + apiCode);
        }
        IntegrationOutboundHandler handler = strategyRegistry.findOutboundHandler(
                        channelCode, apiCode, IntegrationOperationType.PUSH)
                .orElseThrow(() -> new IllegalArgumentException("未注册主动推送第三方接口处理器：" + channelCode + ":" + apiCode));
        IntegrationAuthDefinition authDefinition = authDefinitionService
                .findByChannel(channelCode, IntegrationDirection.OUTBOUND)
                .orElse(null);
        IntegrationOutboundContext context = createPushContext(definition, authDefinition, request);
        if (!definition.isBatchEnabled()) {
            return executeSinglePush(definition, handler, context);
        }
        return executeBatchPush(definition, handler, context);
    }

    /**
     * 执行不分批推送。
     *
     * @param definition 接口定义
     * @param handler    主动推送处理器
     * @param context    推送执行上下文
     * @return 推送汇总结果
     */
    private IntegrationHandleResult executeSinglePush(
            IntegrationApiDefinition definition,
            IntegrationOutboundHandler handler,
            IntegrationOutboundContext context) {
        List<?> records = handler.loadAllPushData(context);
        if (records == null || records.isEmpty()) {
            return createEmptyPushResult();
        }
        IntegrationHandleResult result = executePushOnce(definition, handler, context, records, null);
        return aggregatePushResults(1, List.of(result));
    }

    /**
     * 执行分批推送。
     *
     * @param definition 接口定义
     * @param handler    主动推送处理器
     * @param context    推送执行上下文
     * @return 推送汇总结果
     */
    private IntegrationHandleResult executeBatchPush(
            IntegrationApiDefinition definition,
            IntegrationOutboundHandler handler,
            IntegrationOutboundContext context) {
        validateBatchConfiguration(definition);
        long totalCount = handler.countPushData(context);
        if (totalCount < 0) {
            throw new IllegalArgumentException("待推送数据总数量不能小于零");
        }
        if (totalCount == 0) {
            return createEmptyPushResult();
        }
        int batchSize = resolveBatchSize(definition);
        long calculatedBatchCount = totalCount / batchSize + (totalCount % batchSize == 0 ? 0 : 1);
        int totalBatchCount = Math.toIntExact(calculatedBatchCount);
        validateBatchCount(totalBatchCount, definition);

        List<IntegrationHandleResult> results = new ArrayList<>();
        int startBatchNo = resolveBatchStartNo(definition);
        for (int index = 0; index < totalBatchCount; index++) {
            int batchNo = startBatchNo + index;
            List<?> records = handler.loadPushData(context, batchNo, batchSize);
            if (records == null || records.isEmpty()) {
                break;
            }
            IntegrationHandleResult result = executePushOnce(definition, handler, context, records, batchNo);
            results.add(result);
            if (!result.isSuccess()) {
                break;
            }
        }
        return aggregatePushResults(totalBatchCount, results);
    }

    /**
     * 创建主动推送执行上下文。
     *
     * @param definition     接口定义
     * @param authDefinition 鉴权定义
     * @param request        推送请求
     * @return 推送执行上下文
     */
    private IntegrationOutboundContext createPushContext(
            IntegrationApiDefinition definition,
            IntegrationAuthDefinition authDefinition,
            IntegrationOutboundRequest request) {
        IntegrationOutboundContext context = new IntegrationOutboundContext();
        context.setApiDefinition(definition);
        context.setRequest(request == null ? new IntegrationOutboundRequest() : copyRequest(request));
        context.setAuthDefinition(authDefinition);
        return context;
    }

    /**
     * 单次向第三方接口推送当前批次数据。
     *
     * @param definition 接口定义
     * @param handler    主动推送处理器
     * @param context    推送执行上下文
     * @param records    当前批次数据
     * @param batchNo    当前批次序号
     * @return 单次推送结果
     */
    private IntegrationHandleResult executePushOnce(
            IntegrationApiDefinition definition,
            IntegrationOutboundHandler handler,
            IntegrationOutboundContext context,
            List<?> records,
            Integer batchNo) {
        int batchSize = definition.isBatchEnabled() ? resolveBatchSize(definition) : records.size();
        context.setRecords(records);
        context.setBatchNo(batchNo);
        context.setBatchSize(batchSize);
        context.setAssembledRequest(apiDefinitionService.buildRequest(
                definition,
                context.getRequest().getParameters(),
                records,
                batchNo,
                batchSize));
        authService.applyOutboundAuth(context.getAuthDefinition(), definition, context.getAssembledRequest());

        LocalDateTime startTime = LocalDateTime.now();
        IntegrationLogRecord logRecord = createPushLogRecord(definition, context, startTime);
        try {
            IntegrationHandleResult result = handler.push(context);
            if (result == null) {
                throw new IllegalArgumentException("主动推送处理器返回结果不能为空");
            }
            logRecord.setRequestCount(result.getRequestCount());
            logRecord.setSuccessCount(result.getSuccessCount());
            logRecord.setFailCount(result.getFailCount());
            logRecord.setStatus((result.isSuccess() ? IntegrationStatus.SUCCESS : IntegrationStatus.FAILED).name());
            return result;
        } catch (RuntimeException exception) {
            logRecord.setStatus(IntegrationStatus.FAILED.name());
            logRecord.setErrorMsg(exception.getClass().getSimpleName());
            throw exception;
        } finally {
            finishLog(logRecord, startTime);
        }
    }

    /**
     * 创建主动推送调用日志。
     *
     * @param definition 接口定义
     * @param context    推送执行上下文
     * @param startTime  开始时间
     * @return 主动推送调用日志
     */
    private IntegrationLogRecord createPushLogRecord(
            IntegrationApiDefinition definition,
            IntegrationOutboundContext context,
            LocalDateTime startTime) {
        IntegrationLogRecord record = new IntegrationLogRecord();
        record.setTraceId(TraceContext.resolve(TraceContext.current()));
        record.setChannelCode(definition.getChannelCode());
        record.setApiCode(definition.getApiCode());
        record.setDirection(IntegrationDirection.OUTBOUND);
        record.setRequestMethod(definition.getRequestMethod());
        record.setRequestPath(resolveRequestUrl(definition));
        record.setRequestCount(context.getRecords().size());
        record.setPageNo(context.getBatchNo());
        record.setPageSize(context.getBatchSize());
        record.setAuthStatus(resolveAuthStatus(context.getAuthDefinition()));
        record.setStartTime(startTime);
        return record;
    }

    /**
     * 汇总各批次推送结果。
     *
     * @param totalBatchCount 计划推送批次数
     * @param results         已执行批次结果
     * @return 推送汇总结果
     */
    private IntegrationHandleResult aggregatePushResults(
            int totalBatchCount,
            List<IntegrationHandleResult> results) {
        IntegrationHandleResult aggregate = new IntegrationHandleResult();
        aggregate.setTotalBatchCount(totalBatchCount);
        aggregate.setBatchResults(new ArrayList<>(results));
        for (IntegrationHandleResult result : results) {
            aggregate.setRequestCount(aggregate.getRequestCount() + result.getRequestCount());
            aggregate.setSuccessCount(aggregate.getSuccessCount() + result.getSuccessCount());
            aggregate.setFailCount(aggregate.getFailCount() + result.getFailCount());
            if (result.isSuccess()) {
                aggregate.setSuccessBatchCount(aggregate.getSuccessBatchCount() + 1);
            } else {
                aggregate.setFailBatchCount(aggregate.getFailBatchCount() + 1);
            }
        }
        boolean success = aggregate.getFailBatchCount() == 0 && results.size() == totalBatchCount;
        aggregate.setSuccess(success);
        aggregate.setMessage(success ? "主动推送第三方接口完成" : "主动推送第三方接口未全部完成");
        return aggregate;
    }

    /**
     * 创建无待推送数据的成功结果。
     *
     * @return 空数据推送结果
     */
    private IntegrationHandleResult createEmptyPushResult() {
        IntegrationHandleResult result = new IntegrationHandleResult();
        result.setSuccess(true);
        result.setMessage("没有待推送数据");
        return result;
    }

    /**
     * 异步拉取指定第三方系统下全部主动访问接口数据。
     *
     * @param channelCode 第三方系统编码
     * @param request     分页请求
     * @return 第三方接口异步拉取任务结果
     */
    public IntegrationPullTaskResult executeAllAsync(String channelCode, IntegrationOutboundRequest request) {
        cleanupExpiredTasks();
        if (pullTaskResultMap.size() >= MAX_TASK_RESULT_COUNT) {
            throw new IllegalStateException("异步拉取任务数量已达到上限");
        }
        List<IntegrationApiDefinition> definitions = apiDefinitionService.findOutboundApis(channelCode);
        IntegrationPullTaskResult taskResult = createTaskResult(channelCode, definitions);
        pullTaskResultMap.put(taskResult.getTaskId(), taskResult);
        pullTaskCreateTimeMap.put(taskResult.getTaskId(), System.currentTimeMillis());
        CompletableFuture.runAsync(() -> executeAll(taskResult, definitions, request), pullTaskExecutor);
        return copyTaskResult(taskResult);
    }

    /**
     * 查询第三方接口异步拉取任务结果。
     *
     * @param taskId 异步拉取任务标识
     * @return 第三方接口异步拉取任务结果
     */
    public Optional<IntegrationPullTaskResult> findPullTaskResult(String taskId) {
        cleanupExpiredTasks();
        return Optional.ofNullable(pullTaskResultMap.get(taskId)).map(this::copyTaskResult);
    }

    /**
     * 顺序执行指定第三方系统下全部主动访问接口数据拉取。
     *
     * @param taskResult  第三方接口异步拉取任务结果
     * @param definitions 主动访问接口定义列表
     * @param request     分页请求
     */
    private void executeAll(
            IntegrationPullTaskResult taskResult,
            List<IntegrationApiDefinition> definitions,
            IntegrationOutboundRequest request) {
        synchronized (taskResult) {
            taskResult.setStatus(IntegrationStatus.RUNNING);
            taskResult.setStartTime(LocalDateTime.now());
        }
        try {
            for (IntegrationApiDefinition definition : definitions) {
                synchronized (taskResult) {
                    taskResult.setCurrentApiCode(definition.getApiCode());
                }
                IntegrationPullTaskResult.IntegrationPullApiResult apiResult = executeOneApi(definition, copyRequest(request));
                synchronized (taskResult) {
                    taskResult.getApiResults().add(apiResult);
                    taskResult.setFinishedApiCount(taskResult.getFinishedApiCount() + 1);
                    taskResult.setRequestCount(taskResult.getRequestCount() + apiResult.getRequestCount());
                    taskResult.setSuccessCount(taskResult.getSuccessCount() + apiResult.getSuccessCount());
                    taskResult.setFailCount(taskResult.getFailCount() + apiResult.getFailCount());
                    if (apiResult.isSuccess()) {
                        taskResult.setSuccessApiCount(taskResult.getSuccessApiCount() + 1);
                    } else {
                        taskResult.setFailApiCount(taskResult.getFailApiCount() + 1);
                    }
                }
            }
            synchronized (taskResult) {
                taskResult.setStatus(taskResult.getFailApiCount() > 0
                        ? IntegrationStatus.FAILED
                        : IntegrationStatus.SUCCESS);
            }
        } catch (RuntimeException exception) {
            synchronized (taskResult) {
                taskResult.setStatus(IntegrationStatus.FAILED);
                taskResult.setErrorMessage(exception.getClass().getSimpleName());
            }
        } finally {
            synchronized (taskResult) {
                taskResult.setCurrentApiCode(null);
                taskResult.setEndTime(LocalDateTime.now());
            }
        }
    }

    /**
     * 执行单个主动访问接口数据拉取。
     *
     * @param definition 主动访问接口定义
     * @param request    分页请求
     * @return 第三方单接口拉取结果
     */
    private IntegrationPullTaskResult.IntegrationPullApiResult executeOneApi(
            IntegrationApiDefinition definition,
            IntegrationOutboundRequest request) {
        IntegrationPullTaskResult.IntegrationPullApiResult apiResult = new IntegrationPullTaskResult.IntegrationPullApiResult();
        apiResult.setApiCode(definition.getApiCode());
        apiResult.setApiName(definition.getApiName());
        apiResult.setSortOrder(definition.getSortOrder());
        try {
            IntegrationHandleResult handleResult = execute(definition.getChannelCode(), definition.getApiCode(), request);
            apiResult.setRequestCount(handleResult.getRequestCount());
            apiResult.setSuccessCount(handleResult.getSuccessCount());
            apiResult.setFailCount(handleResult.getFailCount());
            apiResult.setSuccess(handleResult.getFailCount() == 0);
        } catch (RuntimeException exception) {
            apiResult.setSuccess(false);
            apiResult.setFailCount(1);
            apiResult.setErrorMessage(exception.getMessage());
        }
        return apiResult;
    }

    /**
     * 创建第三方接口异步拉取任务结果。
     *
     * @param channelCode 第三方系统编码
     * @param definitions 主动访问接口定义列表
     * @return 第三方接口异步拉取任务结果
     */
    private IntegrationPullTaskResult createTaskResult(String channelCode, List<IntegrationApiDefinition> definitions) {
        IntegrationPullTaskResult taskResult = new IntegrationPullTaskResult();
        taskResult.setTaskId(UUID.randomUUID().toString());
        taskResult.setChannelCode(channelCode);
        taskResult.setStatus(IntegrationStatus.PENDING);
        taskResult.setTotalApiCount(definitions.size());
        return taskResult;
    }

    /**
     * 创建异步拉取任务结果快照。
     *
     * @param source 当前任务结果
     * @return 不再被后台线程修改的任务结果快照
     */
    private IntegrationPullTaskResult copyTaskResult(IntegrationPullTaskResult source) {
        synchronized (source) {
            IntegrationPullTaskResult copy = new IntegrationPullTaskResult();
            copy.setTaskId(source.getTaskId());
            copy.setChannelCode(source.getChannelCode());
            copy.setStatus(source.getStatus());
            copy.setCurrentApiCode(source.getCurrentApiCode());
            copy.setTotalApiCount(source.getTotalApiCount());
            copy.setFinishedApiCount(source.getFinishedApiCount());
            copy.setSuccessApiCount(source.getSuccessApiCount());
            copy.setFailApiCount(source.getFailApiCount());
            copy.setRequestCount(source.getRequestCount());
            copy.setSuccessCount(source.getSuccessCount());
            copy.setFailCount(source.getFailCount());
            copy.setErrorMessage(source.getErrorMessage());
            copy.setStartTime(source.getStartTime());
            copy.setEndTime(source.getEndTime());
            List<IntegrationPullTaskResult.IntegrationPullApiResult> apiResults = new ArrayList<>();
            for (IntegrationPullTaskResult.IntegrationPullApiResult apiResult : source.getApiResults()) {
                apiResults.add(copyApiResult(apiResult));
            }
            copy.setApiResults(apiResults);
            return copy;
        }
    }

    /**
     * 复制单个接口拉取结果。
     *
     * @param source 单个接口拉取结果
     * @return 单个接口拉取结果副本
     */
    private IntegrationPullTaskResult.IntegrationPullApiResult copyApiResult(
            IntegrationPullTaskResult.IntegrationPullApiResult source) {
        IntegrationPullTaskResult.IntegrationPullApiResult copy =
                new IntegrationPullTaskResult.IntegrationPullApiResult();
        copy.setApiCode(source.getApiCode());
        copy.setApiName(source.getApiName());
        copy.setSortOrder(source.getSortOrder());
        copy.setSuccess(source.isSuccess());
        copy.setRequestCount(source.getRequestCount());
        copy.setSuccessCount(source.getSuccessCount());
        copy.setFailCount(source.getFailCount());
        copy.setErrorMessage(source.getErrorMessage());
        return copy;
    }

    /**
     * 清理超过保留时间的异步任务结果。
     */
    private void cleanupExpiredTasks() {
        long expireBefore = System.currentTimeMillis() - TASK_RETENTION_MILLIS;
        pullTaskCreateTimeMap.forEach((taskId, createTime) -> {
            if (createTime < expireBefore) {
                pullTaskCreateTimeMap.remove(taskId, createTime);
                pullTaskResultMap.remove(taskId);
            }
        });
    }

    /**
     * 复制分页请求，避免不同接口之间互相污染分页游标。
     *
     * @param request 原始分页请求
     * @return 复制后的分页请求
     */
    private IntegrationOutboundRequest copyRequest(IntegrationOutboundRequest request) {
        if (request == null) {
            return null;
        }
        IntegrationOutboundRequest copy = new IntegrationOutboundRequest();
        copy.setPageNo(request.getPageNo());
        copy.setPageSize(request.getPageSize());
        copy.setCursor(request.getCursor());
        copy.setStartTime(request.getStartTime());
        copy.setEndTime(request.getEndTime());
        copy.setPullAll(request.getPullAll());
        copy.setParameters(request.getParameters() == null
                ? Collections.emptyMap()
                : new java.util.LinkedHashMap<>(request.getParameters()));
        return copy;
    }

    /**
     * 创建主动获取第三方接口的执行上下文。
     *
     * @param definition     接口定义
     * @param authDefinition 鉴权定义
     * @param request        主动获取请求
     * @return 主动获取执行上下文
     */
    private IntegrationOutboundContext createPullContext(
            IntegrationApiDefinition definition,
            IntegrationAuthDefinition authDefinition,
            IntegrationOutboundRequest request) {
        IntegrationOutboundContext context = new IntegrationOutboundContext();
        context.setApiDefinition(definition);
        context.setRequest(request);
        context.setAuthDefinition(authDefinition);
        context.setAssembledRequest(apiDefinitionService.buildRequest(
                definition,
                request == null ? Collections.emptyMap() : request.getParameters(),
                null,
                definition.isBatchEnabled() && request != null ? request.getPageNo() : null,
                definition.isBatchEnabled() && request != null ? request.getPageSize() : null));
        authService.applyOutboundAuth(authDefinition, definition, context.getAssembledRequest());
        return context;
    }

    /**
     * 执行单次主动获取第三方接口。
     *
     * @param definition 接口定义
     * @param handler    主动获取处理器
     * @param context    主动获取执行上下文
     * @return 单次访问结果
     */
    private IntegrationPageResult<?> executePullOnce(
            IntegrationApiDefinition definition,
            IntegrationOutboundHandler handler,
            IntegrationOutboundContext context) {
        LocalDateTime startTime = LocalDateTime.now();
        IntegrationOutboundRequest request = context.getRequest();
        IntegrationLogRecord logRecord = createLogRecord(definition, request, startTime);
        try {
            logRecord.setAuthStatus(resolveAuthStatus(context.getAuthDefinition()));
            IntegrationPageResult<?> result = handler.pull(context);
            fillResult(logRecord, result);
            logRecord.setStatus(IntegrationStatus.SUCCESS.name());
            return result;
        } catch (RuntimeException exception) {
            logRecord.setStatus(IntegrationStatus.FAILED.name());
            logRecord.setErrorMsg(exception.getClass().getSimpleName());
            throw exception;
        } finally {
            finishLog(logRecord, startTime);
        }
    }

    /**
     * 创建主动访问日志记录。
     *
     * @param definition 接口定义
     * @param request    分页请求
     * @param startTime  开始时间
     * @return 日志记录
     */
    private IntegrationLogRecord createLogRecord(
            IntegrationApiDefinition definition,
            IntegrationOutboundRequest request,
            LocalDateTime startTime) {
        IntegrationLogRecord record = new IntegrationLogRecord();
        record.setTraceId(TraceContext.resolve(TraceContext.current()));
        record.setChannelCode(definition.getChannelCode());
        record.setApiCode(definition.getApiCode());
        record.setDirection(IntegrationDirection.OUTBOUND);
        record.setRequestMethod(definition.getRequestMethod());
        record.setRequestPath(resolveRequestUrl(definition));
        if (request != null) {
            record.setPageNo(request.getPageNo());
            record.setPageSize(request.getPageSize());
        }
        record.setStartTime(startTime);
        return record;
    }

    /**
     * 填充分页结果日志字段。
     *
     * @param record 日志记录
     * @param result 分页结果
     */
    private void fillResult(IntegrationLogRecord record, IntegrationPageResult<?> result) {
        int size = result == null || result.getRecords() == null ? 0 : result.getRecords().size();
        record.setRequestCount(size);
        record.setSuccessCount(size);
        record.setFailCount(0);
        record.setTotalCount(result == null ? null : result.getTotal());
    }

    /**
     * 解析当前页请求数据数量。
     *
     * @param pageSize      当前页数据数量
     * @param stagingResult 中间表处理结果
     * @return 请求数据数量
     */
    private int resolveRequestCount(int pageSize, IntegrationHandleResult stagingResult) {
        return stagingResult == null ? pageSize : stagingResult.getRequestCount();
    }

    /**
     * 解析当前页成功数据数量。
     *
     * @param pageSize      当前页数据数量
     * @param stagingResult 中间表处理结果
     * @return 成功数据数量
     */
    private int resolveSuccessCount(int pageSize, IntegrationHandleResult stagingResult) {
        return stagingResult == null ? pageSize : stagingResult.getSuccessCount();
    }

    /**
     * 解析当前页失败数据数量。
     *
     * @param stagingResult 中间表处理结果
     * @return 失败数据数量
     */
    private int resolveFailCount(IntegrationHandleResult stagingResult) {
        return stagingResult == null ? 0 : stagingResult.getFailCount();
    }

    /**
     * 查询并校验接口定义。
     *
     * @param channelCode    第三方系统编码
     * @param apiCode        第三方接口编码
     * @param direction      接口方向
     * @param operationType  操作类型，对内接口可为空
     * @param missingMessage 缺少配置时的提示信息
     * @return 可用的接口定义
     */
    private IntegrationApiDefinition requireDefinition(
            String channelCode,
            String apiCode,
            IntegrationDirection direction,
            IntegrationOperationType operationType,
            String missingMessage) {
        IntegrationApiDefinition definition = operationType == null
                ? apiDefinitionService.findByCode(channelCode, apiCode, direction).orElseThrow(
                () -> new IllegalArgumentException(missingMessage))
                : apiDefinitionService.findByCode(channelCode, apiCode, direction, operationType).orElseThrow(
                () -> new IllegalArgumentException(missingMessage));
        if (!definition.isEnabled()) {
            throw new IllegalArgumentException("第三方接口未启用：" + channelCode + ":" + apiCode);
        }
        return definition;
    }

    /**
     * 查询接口方向对应的鉴权配置。
     *
     * @param channelCode 第三方系统编码
     * @param direction   接口方向
     * @return 鉴权配置，不存在时返回空
     */
    private IntegrationAuthDefinition findAuthDefinition(
            String channelCode,
            IntegrationDirection direction) {
        return authDefinitionService.findByChannel(channelCode, direction).orElse(null);
    }

    /**
     * 判断当前鉴权配置是否要求校验第三方凭证。
     *
     * @param authDefinition 鉴权配置
     * @return 是否需要校验第三方凭证
     */
    private boolean isAuthRequired(IntegrationAuthDefinition authDefinition) {
        return authDefinition != null
                && authDefinition.isEnabled()
                && authDefinition.getAuthType() != IntegrationAuthType.NONE;
    }

    /**
     * 查询对内接入处理器。
     *
     * @param channelCode 第三方系统编码
     * @param apiCode     第三方接口编码
     * @return 对内接入处理器
     */
    private IntegrationInboundHandler requireInboundHandler(String channelCode, String apiCode) {
        return strategyRegistry.findInboundHandler(channelCode, apiCode)
                .orElseThrow(() -> new IllegalArgumentException(
                        "未注册第三方访问当前服务处理器：" + channelCode + ":" + apiCode));
    }

    /**
     * 查询对外访问处理器。
     *
     * @param channelCode   第三方系统编码
     * @param apiCode       第三方接口编码
     * @param operationType 操作类型
     * @return 对外访问处理器
     */
    private IntegrationOutboundHandler requireOutboundHandler(
            String channelCode,
            String apiCode,
            IntegrationOperationType operationType) {
        return strategyRegistry.findOutboundHandler(channelCode, apiCode, operationType)
                .orElseThrow(() -> new IllegalArgumentException(
                        "未注册第三方接口处理器：" + channelCode + ":" + apiCode + ":" + operationType));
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
     * 根据鉴权配置解析统计日志中的鉴权状态。
     *
     * @param authDefinition 鉴权配置
     * @return 鉴权状态
     */
    private IntegrationStatus resolveAuthStatus(IntegrationAuthDefinition authDefinition) {
        return authDefinition == null
                || !authDefinition.isEnabled()
                || authDefinition.getAuthType() == IntegrationAuthType.NONE
                ? IntegrationStatus.SKIPPED
                : IntegrationStatus.SUCCESS;
    }

    /**
     * 组装不包含查询参数的请求地址。
     *
     * @param definition 接口定义
     * @return 请求地址
     */
    private String resolveRequestUrl(IntegrationApiDefinition definition) {
        String baseUrl = definition.getBaseUrl() == null ? "" : definition.getBaseUrl();
        String requestPath = definition.getRequestPath() == null ? "" : definition.getRequestPath();
        if (baseUrl.endsWith("/") && requestPath.startsWith("/")) {
            return baseUrl + requestPath.substring(1);
        }
        if (!baseUrl.isEmpty() && !baseUrl.endsWith("/")
                && !requestPath.isEmpty() && !requestPath.startsWith("/")) {
            return baseUrl + "/" + requestPath;
        }
        return baseUrl + requestPath;
    }

    /**
     * 完成并保存接口访问日志。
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

}
