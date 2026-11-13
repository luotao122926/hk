package com.hk.job.admin.scheduler.openapi.impl;

import com.hk.common.core.utils.concurrent.TokenBucket;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.job.admin.domain.dto.JobInfoDTO;
import com.hk.job.admin.service.IJobService;
import com.hk.job.core.openapi.admin.AdminJobBiz;
import com.hk.job.core.openapi.admin.dto.JobAddRequest;
import com.hk.job.core.openapi.admin.dto.JobOperateRequest;
import com.hk.job.core.openapi.admin.dto.JobTriggerRequest;
import com.hk.job.core.openapi.admin.dto.JobUpdateRequest;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * OpenAPI 管理服务，使用系统级用户上下文委托调度服务。
 *
 * @author hk
 * @date 2026-09-14 00:00:00
 */
@Service
public class AdminJobBizImpl implements AdminJobBiz {

    /**
     * OpenAPI 调用使用的系统操作人名称。
     */
    private static final String OPENAPI_OPERATOR = "openapi";
    /**
     * OpenAPI 请求限流器。
     */
    private final TokenBucket tokenBucket = TokenBucket.create(100, Duration.ofSeconds(30));
    @Resource
    private IJobService jobService;

    @Override
    public AjaxResult<String> addJob(JobAddRequest request) {

        // rate limit
        if (!tokenBucket.tryAcquire(1, Duration.ofMillis(1000L))) {
            return new AjaxResult<>(502, "Too many requests, please try again later.");
        }

        // convert JobAddRequest to JobInfo
        JobInfoDTO jobInfo = new JobInfoDTO();
        jobInfo.setJobGroup(request.getJobGroup());
        jobInfo.setName(request.getName());
        jobInfo.setAuthor(request.getAuthor());
        jobInfo.setAlarmEmail(request.getAlarmEmail());
        jobInfo.setScheduleType(request.getScheduleType());
        jobInfo.setScheduleConf(request.getScheduleConf());
        jobInfo.setMisfireStrategy(request.getMisfireStrategy());
        jobInfo.setExecutorRouteStrategy(request.getExecutorRouteStrategy());
        jobInfo.setExecutorHandler(request.getExecutorHandler());
        jobInfo.setExecutorParam(request.getExecutorParam());
        jobInfo.setExecutorBlockStrategy(request.getExecutorBlockStrategy());
        jobInfo.setExecutorTimeout(request.getExecutorTimeout());
        jobInfo.setExecutorFailRetryCount(request.getExecutorFailRetryCount());
        jobInfo.setGlueType(request.getGlueType());
        jobInfo.setGlueSource(request.getGlueSource());
        jobInfo.setGlueRemark(request.getGlueRemark());
        jobInfo.setChildJobId(null);

        // add job
        return toProtocolResponse(jobService.add(jobInfo, OPENAPI_OPERATOR));
    }

    @Override
    public AjaxResult<String> updateJob(JobUpdateRequest request) {

        // rate limit
        if (!tokenBucket.tryAcquire(1, Duration.ofMillis(1000L))) {
            return new AjaxResult<>(502, "Too many requests, please try again later.");
        }

        // convert JobUpdateRequest to JobInfo
        JobInfoDTO jobInfo = new JobInfoDTO();
        jobInfo.setId((long) request.getId());
        jobInfo.setJobGroup(0);
        jobInfo.setName(request.getName());
        jobInfo.setAuthor(request.getAuthor());
        jobInfo.setAlarmEmail(request.getAlarmEmail());
        jobInfo.setScheduleType(request.getScheduleType());
        jobInfo.setScheduleConf(request.getScheduleConf());
        jobInfo.setMisfireStrategy(request.getMisfireStrategy());
        jobInfo.setExecutorRouteStrategy(request.getExecutorRouteStrategy());
        jobInfo.setExecutorHandler(request.getExecutorHandler());
        jobInfo.setExecutorParam(request.getExecutorParam());
        jobInfo.setExecutorBlockStrategy(request.getExecutorBlockStrategy());
        jobInfo.setExecutorTimeout(request.getExecutorTimeout());
        jobInfo.setExecutorFailRetryCount(request.getExecutorFailRetryCount());
        jobInfo.setGlueType(request.getGlueType());
        jobInfo.setGlueSource(request.getGlueSource());
        jobInfo.setGlueRemark(request.getGlueRemark());
        jobInfo.setChildJobId(null);

        // update job
        return toProtocolResponse(jobService.update(jobInfo, OPENAPI_OPERATOR));
    }

    @Override
    public AjaxResult<String> removeJob(JobOperateRequest request) {

        // rate limit
        if (!tokenBucket.tryAcquire(1, Duration.ofMillis(1000L))) {
            return new AjaxResult<>(502, "Too many requests, please try again later.");
        }

        return toProtocolResponse(jobService.remove(request.getId(), OPENAPI_OPERATOR));
    }

    @Override
    public AjaxResult<String> startJob(JobOperateRequest request) {

        // rate limit
        if (!tokenBucket.tryAcquire(1, Duration.ofMillis(1000L))) {
            return new AjaxResult<>(502, "Too many requests, please try again later.");
        }

        return toProtocolResponse(jobService.start(request.getId(), OPENAPI_OPERATOR));
    }

    @Override
    public AjaxResult<String> stopJob(JobOperateRequest request) {

        // rate limit
        if (!tokenBucket.tryAcquire(1, Duration.ofMillis(1000L))) {
            return new AjaxResult<>(502, "Too many requests, please try again later.");
        }

        return toProtocolResponse(jobService.stop(request.getId(), OPENAPI_OPERATOR));
    }

    @Override
    public AjaxResult<String> triggerJob(JobTriggerRequest request) {

        // rate limit
        if (!tokenBucket.tryAcquire(1, Duration.ofMillis(1000L))) {
            return new AjaxResult<>(502, "Too many requests, please try again later.");
        }

        return toProtocolResponse(jobService.trigger(
                OPENAPI_OPERATOR,
                request.getId(),
                request.getExecutorParam(),
                request.getAddressList()));
    }

    /**
     * 将平台统一响应转换为 HK-JOB OpenAPI 协议响应。
     *
     * @param result 平台统一响应
     * @param <T>    响应数据类型
     * @return HK-JOB 协议响应
     */
    private <T> AjaxResult<T> toProtocolResponse(AjaxResult<T> result) {
        return new AjaxResult<>(result.getCode(), result.getMsg(), result.getData());
    }

}
