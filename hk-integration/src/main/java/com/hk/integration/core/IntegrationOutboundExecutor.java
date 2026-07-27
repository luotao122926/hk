package com.hk.integration.core;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.integration.auth.IntegrationAuthService;
import com.hk.integration.enums.IntegrationAuthStatus;
import com.hk.integration.enums.IntegrationDirection;
import com.hk.integration.enums.IntegrationLogStatus;
import com.hk.integration.enums.IntegrationPageType;
import com.hk.integration.enums.IntegrationPullTaskStatus;
import com.hk.integration.model.IntegrationApiDefinition;
import com.hk.integration.model.IntegrationAuthDefinition;
import com.hk.integration.model.IntegrationHandleResult;
import com.hk.integration.model.IntegrationLogRecord;
import com.hk.integration.model.IntegrationOutboundContext;
import com.hk.integration.model.IntegrationPageRequest;
import com.hk.integration.model.IntegrationPageResult;
import com.hk.integration.model.IntegrationPullTaskResult;
import com.hk.integration.model.IntegrationStagingHandleResult;
import com.hk.integration.spi.IntegrationApiDefinitionRepository;
import com.hk.integration.spi.IntegrationAuthRepository;
import com.hk.integration.spi.IntegrationLogRepository;
import com.hk.integration.spi.IntegrationOutboundHandler;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 主动访问第三方接口执行器。
 *
 * @author hk
 * @date 2026-07-27 00:00:00
 */
public class IntegrationOutboundExecutor {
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
     * 第三方接口异步拉取任务执行器。
     */
    private final ExecutorService pullTaskExecutor = Executors.newCachedThreadPool();

    /**
     * 第三方接口异步拉取任务结果缓存。
     */
    private final ConcurrentHashMap<String, IntegrationPullTaskResult> pullTaskResultMap = new ConcurrentHashMap<>();

    /**
     * 创建主动访问第三方接口执行器。
     *
     * @param apiDefinitionRepository 接口定义仓储
     * @param authRepository 鉴权配置仓储
     * @param logRepository 日志仓储
     * @param authService 鉴权服务
     * @param strategyRegistry 策略注册中心
     * @param objectMapper JSON 处理器
     */
    public IntegrationOutboundExecutor(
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
     * 执行主动访问第三方接口。
     *
     * @param channelCode 第三方系统编码
     * @param apiCode 第三方接口编码
     * @param request 分页请求
     * @return 汇总处理结果
     */
    public IntegrationHandleResult execute(String channelCode, String apiCode, IntegrationPageRequest request) {
        IntegrationApiDefinition definition = apiDefinitionRepository
                .findByCode(channelCode, apiCode, IntegrationDirection.OUTBOUND)
                .orElseThrow(() -> new IllegalArgumentException("未配置主动访问第三方接口：" + channelCode + ":" + apiCode));
        if (!definition.isEnabled()) {
            throw new IllegalArgumentException("主动访问第三方接口未启用：" + channelCode + ":" + apiCode);
        }
        IntegrationOutboundHandler handler = strategyRegistry.findOutboundHandler(channelCode, apiCode)
                .orElseThrow(() -> new IllegalArgumentException("未注册主动访问第三方接口处理器：" + channelCode + ":" + apiCode));
        IntegrationAuthDefinition authDefinition = authRepository.findByChannel(channelCode, IntegrationDirection.OUTBOUND).orElse(null);
        if (isNonPagedApi(definition)) {
            return executeNonPagedApi(definition, handler, authDefinition, request);
        }
        return executePagedApi(definition, handler, authDefinition, request);
    }

    /**
     * 执行非分页主动访问接口。
     *
     * @param definition 接口定义
     * @param handler 主动访问处理器
     * @param authDefinition 鉴权定义
     * @param request 分页请求
     * @return 汇总处理结果
     */
    private IntegrationHandleResult executeNonPagedApi(
            IntegrationApiDefinition definition,
            IntegrationOutboundHandler handler,
            IntegrationAuthDefinition authDefinition,
            IntegrationPageRequest request) {
        IntegrationPageResult<?> pageResult = executePage(definition, handler, authDefinition, createNonPagedRequest(request));
        return buildSinglePageSummary(definition, pageResult);
    }

    /**
     * 执行分页主动访问接口。
     *
     * @param definition 接口定义
     * @param handler 主动访问处理器
     * @param authDefinition 鉴权定义
     * @param request 分页请求
     * @return 汇总处理结果
     */
    private IntegrationHandleResult executePagedApi(
            IntegrationApiDefinition definition,
            IntegrationOutboundHandler handler,
            IntegrationAuthDefinition authDefinition,
            IntegrationPageRequest request) {
        IntegrationHandleResult summary = new IntegrationHandleResult();
        IntegrationPageRequest currentRequest = request == null ? new IntegrationPageRequest() : copyRequest(request);
        boolean continuePull;
        do {
            IntegrationPageResult<?> pageResult = executePage(definition, handler, authDefinition, currentRequest);
            fillSummary(summary, definition, pageResult);
            continuePull = shouldContinuePull(currentRequest, pageResult);
            prepareNextPage(currentRequest, pageResult);
        } while (continuePull);
        summary.setMessage("主动访问分页接口完成");
        return summary;
    }

    /**
     * 根据单页访问结果构建汇总结果。
     *
     * @param definition 接口定义
     * @param pageResult 单次访问结果
     * @return 汇总处理结果
     */
    private IntegrationHandleResult buildSinglePageSummary(
            IntegrationApiDefinition definition,
            IntegrationPageResult<?> pageResult) {
        IntegrationHandleResult summary = new IntegrationHandleResult();
        fillSummary(summary, definition, pageResult);
        summary.setMessage("主动访问非分页接口完成");
        return summary;
    }

    /**
     * 填充主动访问汇总结果。
     *
     * @param summary 汇总处理结果
     * @param definition 接口定义
     * @param pageResult 单次访问结果
     */
    private void fillSummary(IntegrationHandleResult summary, IntegrationApiDefinition definition, IntegrationPageResult<?> pageResult) {
        int size = countRecords(pageResult);
        IntegrationStagingHandleResult stagingResult = stagingDispatcher.dispatchOutbound(definition, pageResult).orElse(null);
        summary.setRequestCount(summary.getRequestCount() + resolveRequestCount(size, stagingResult));
        summary.setSuccessCount(summary.getSuccessCount() + resolveSuccessCount(size, stagingResult));
        summary.setFailCount(summary.getFailCount() + resolveFailCount(stagingResult));
    }

    /**
     * 判断接口是否为非分页主动访问接口。
     *
     * @param definition 接口定义
     * @return 是否为非分页接口
     */
    private boolean isNonPagedApi(IntegrationApiDefinition definition) {
        return definition.getPageType() == null || IntegrationPageType.NONE == definition.getPageType();
    }

    /**
     * 创建非分页请求参数。
     *
     * @param request 原始分页请求
     * @return 非分页请求参数
     */
    private IntegrationPageRequest createNonPagedRequest(IntegrationPageRequest request) {
        IntegrationPageRequest nonPagedRequest = request == null ? new IntegrationPageRequest() : copyRequest(request);
        nonPagedRequest.setPageNo(null);
        nonPagedRequest.setPageSize(null);
        nonPagedRequest.setCursor(null);
        nonPagedRequest.setPullAll(false);
        return nonPagedRequest;
    }

    /**
     * 判断是否继续拉取下一页。
     *
     * @param request 当前分页请求
     * @param pageResult 当前分页结果
     * @return 是否继续拉取下一页
     */
    private boolean shouldContinuePull(IntegrationPageRequest request, IntegrationPageResult<?> pageResult) {
        return Boolean.TRUE.equals(request.getPullAll()) && pageResult != null && Boolean.TRUE.equals(pageResult.getHasNext());
    }

    /**
     * 准备下一页请求参数。
     *
     * @param request 当前分页请求
     * @param pageResult 当前分页结果
     */
    private void prepareNextPage(IntegrationPageRequest request, IntegrationPageResult<?> pageResult) {
        request.setPageNo(request.getPageNo() == null ? 2 : request.getPageNo() + 1);
        request.setCursor(pageResult == null ? null : pageResult.getNextCursor());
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
     * 异步拉取指定第三方系统下全部主动访问接口数据。
     *
     * @param channelCode 第三方系统编码
     * @param request 分页请求
     * @return 第三方接口异步拉取任务结果
     */
    public IntegrationPullTaskResult executeAllAsync(String channelCode, IntegrationPageRequest request) {
        List<IntegrationApiDefinition> definitions = apiDefinitionRepository.findOutboundApis(channelCode);
        IntegrationPullTaskResult taskResult = createTaskResult(channelCode, definitions);
        pullTaskResultMap.put(taskResult.getTaskId(), taskResult);
        CompletableFuture.runAsync(() -> executeAll(taskResult, definitions, request), pullTaskExecutor);
        return taskResult;
    }

    /**
     * 查询第三方接口异步拉取任务结果。
     *
     * @param taskId 异步拉取任务标识
     * @return 第三方接口异步拉取任务结果
     */
    public Optional<IntegrationPullTaskResult> findPullTaskResult(String taskId) {
        return Optional.ofNullable(pullTaskResultMap.get(taskId));
    }

    /**
     * 顺序执行指定第三方系统下全部主动访问接口数据拉取。
     *
     * @param taskResult 第三方接口异步拉取任务结果
     * @param definitions 主动访问接口定义列表
     * @param request 分页请求
     */
    private void executeAll(
            IntegrationPullTaskResult taskResult,
            List<IntegrationApiDefinition> definitions,
            IntegrationPageRequest request) {
        taskResult.setStatus(IntegrationPullTaskStatus.RUNNING);
        taskResult.setStartTime(LocalDateTime.now());
        try {
            for (IntegrationApiDefinition definition : definitions) {
                taskResult.setCurrentApiCode(definition.getApiCode());
                IntegrationPullTaskResult.IntegrationPullApiResult apiResult = executeOneApi(definition, copyRequest(request));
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
            taskResult.setStatus(taskResult.getFailApiCount() > 0 ? IntegrationPullTaskStatus.FAILED : IntegrationPullTaskStatus.SUCCESS);
        } catch (RuntimeException exception) {
            taskResult.setStatus(IntegrationPullTaskStatus.FAILED);
            taskResult.setErrorMessage(exception.getMessage());
        } finally {
            taskResult.setCurrentApiCode(null);
            taskResult.setEndTime(LocalDateTime.now());
        }
    }

    /**
     * 执行单个主动访问接口数据拉取。
     *
     * @param definition 主动访问接口定义
     * @param request 分页请求
     * @return 第三方单接口拉取结果
     */
    private IntegrationPullTaskResult.IntegrationPullApiResult executeOneApi(
            IntegrationApiDefinition definition,
            IntegrationPageRequest request) {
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
        taskResult.setStatus(IntegrationPullTaskStatus.PENDING);
        taskResult.setTotalApiCount(definitions.size());
        return taskResult;
    }

    /**
     * 复制分页请求，避免不同接口之间互相污染分页游标。
     *
     * @param request 原始分页请求
     * @return 复制后的分页请求
     */
    private IntegrationPageRequest copyRequest(IntegrationPageRequest request) {
        if (request == null) {
            return null;
        }
        IntegrationPageRequest copy = new IntegrationPageRequest();
        copy.setPageNo(request.getPageNo());
        copy.setPageSize(request.getPageSize());
        copy.setCursor(request.getCursor());
        copy.setStartTime(request.getStartTime());
        copy.setEndTime(request.getEndTime());
        copy.setPullAll(request.getPullAll());
        return copy;
    }

    /**
     * 执行单页主动访问。
     *
     * @param definition 接口定义
     * @param handler 主动访问处理器
     * @param authDefinition 鉴权定义
     * @param request 分页请求
     * @return 单页访问结果
     */
    private IntegrationPageResult<?> executePage(
            IntegrationApiDefinition definition,
            IntegrationOutboundHandler handler,
            IntegrationAuthDefinition authDefinition,
            IntegrationPageRequest request) {
        LocalDateTime startTime = LocalDateTime.now();
        IntegrationLogRecord logRecord = createLogRecord(definition, request, startTime);
        try {
            IntegrationOutboundContext context = new IntegrationOutboundContext();
            context.setApiDefinition(definition);
            context.setPageRequest(request);
            context.setAuthHeaders(authService.buildOutboundHeaders(authDefinition));
            context.setAuthQueries(authService.buildOutboundQueries(authDefinition));
            logRecord.setAuthStatus(authDefinition == null ? IntegrationAuthStatus.SKIP : IntegrationAuthStatus.SUCCESS);
            IntegrationPageResult<?> result = handler.pull(context);
            fillResult(logRecord, result);
            logRecord.setStatus(IntegrationLogStatus.SUCCESS);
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
     * 创建主动访问日志记录。
     *
     * @param definition 接口定义
     * @param request 分页请求
     * @param startTime 开始时间
     * @return 日志记录
     */
    private IntegrationLogRecord createLogRecord(
            IntegrationApiDefinition definition,
            IntegrationPageRequest request,
            LocalDateTime startTime) {
        IntegrationLogRecord record = new IntegrationLogRecord();
        record.setTraceId(UUID.randomUUID().toString());
        record.setChannelCode(definition.getChannelCode());
        record.setApiCode(definition.getApiCode());
        record.setDirection(IntegrationDirection.OUTBOUND);
        record.setRequestMethod(definition.getRequestMethod());
        record.setRequestPath(definition.getRequestPath());
        record.setPageNo(request.getPageNo());
        record.setPageSize(request.getPageSize());
        record.setCursorValue(request.getCursor());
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
        record.setResponseBody(toJson(result));
    }

    /**
     * 解析当前页请求数据数量。
     *
     * @param pageSize 当前页数据数量
     * @param stagingResult 中间表处理结果
     * @return 请求数据数量
     */
    private int resolveRequestCount(int pageSize, IntegrationStagingHandleResult stagingResult) {
        return stagingResult == null ? pageSize : stagingResult.getTotalCount();
    }

    /**
     * 解析当前页成功数据数量。
     *
     * @param pageSize 当前页数据数量
     * @param stagingResult 中间表处理结果
     * @return 成功数据数量
     */
    private int resolveSuccessCount(int pageSize, IntegrationStagingHandleResult stagingResult) {
        return stagingResult == null ? pageSize : stagingResult.getSuccessCount();
    }

    /**
     * 解析当前页失败数据数量。
     *
     * @param stagingResult 中间表处理结果
     * @return 失败数据数量
     */
    private int resolveFailCount(IntegrationStagingHandleResult stagingResult) {
        return stagingResult == null ? 0 : stagingResult.getFailCount();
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
     * 将对象转换为 JSON 字符串。
     *
     * @param value 待转换对象
     * @return JSON 字符串
     */
    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception exception) {
            return null;
        }
    }
}
