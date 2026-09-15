package com.xxl.job.admin.business.scheduler.openapi.impl;

import com.hk.common.core.web.domain.AjaxResult;
import com.xxl.job.admin.business.model.XxlJobInfo;
import com.xxl.job.admin.business.service.IXxlJobService;
import com.xxl.job.core.openapi.admin.AdminJobBiz;
import com.xxl.job.core.openapi.admin.dto.JobAddRequest;
import com.xxl.job.core.openapi.admin.dto.JobOperateRequest;
import com.xxl.job.core.openapi.admin.dto.JobTriggerRequest;
import com.xxl.job.core.openapi.admin.dto.JobUpdateRequest;
import com.xxl.tool.concurrent.TokenBucket;
import com.xxl.tool.response.Response;
import com.xxl.tool.response.ResponseCode;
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

    @Resource
	private IXxlJobService xxlJobService;

    /**
     * OpenAPI 调用使用的系统操作人名称。
     */
    private static final String OPENAPI_OPERATOR = "openapi";

    /**
     * OpenAPI 请求限流器。
     */
    private final TokenBucket tokenBucket = TokenBucket.create(100, Duration.ofSeconds(30));

    @Override
    public Response<String> addJob(JobAddRequest request) {

        // rate limit
        if (!tokenBucket.tryAcquire(1, Duration.ofMillis(1000L))) {
            return Response.of(ResponseCode.CODE_502.getCode(), "Too many requests, please try again later.");
        }

        // convert JobAddRequest to XxlJobInfo
        XxlJobInfo jobInfo = new XxlJobInfo();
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
        return toProtocolResponse(xxlJobService.add(jobInfo, OPENAPI_OPERATOR));
    }

    @Override
    public Response<String> updateJob(JobUpdateRequest request) {

        // rate limit
        if (!tokenBucket.tryAcquire(1, Duration.ofMillis(1000L))) {
            return Response.of(ResponseCode.CODE_502.getCode(), "Too many requests, please try again later.");
        }

        // convert JobUpdateRequest to XxlJobInfo
        XxlJobInfo jobInfo = new XxlJobInfo();
        jobInfo.setId(request.getId());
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
        return toProtocolResponse(xxlJobService.update(jobInfo, OPENAPI_OPERATOR));
    }

    @Override
    public Response<String> removeJob(JobOperateRequest request) {

        // rate limit
        if (!tokenBucket.tryAcquire(1, Duration.ofMillis(1000L))) {
            return Response.of(ResponseCode.CODE_502.getCode(), "Too many requests, please try again later.");
        }

        return toProtocolResponse(xxlJobService.remove(request.getId(), OPENAPI_OPERATOR));
    }

    @Override
    public Response<String> startJob(JobOperateRequest request) {

        // rate limit
        if (!tokenBucket.tryAcquire(1, Duration.ofMillis(1000L))) {
            return Response.of(ResponseCode.CODE_502.getCode(), "Too many requests, please try again later.");
        }

        return toProtocolResponse(xxlJobService.start(request.getId(), OPENAPI_OPERATOR));
    }

    @Override
    public Response<String> stopJob(JobOperateRequest request) {

        // rate limit
        if (!tokenBucket.tryAcquire(1, Duration.ofMillis(1000L))) {
            return Response.of(ResponseCode.CODE_502.getCode(), "Too many requests, please try again later.");
        }

        return toProtocolResponse(xxlJobService.stop(request.getId(), OPENAPI_OPERATOR));
    }

    @Override
    public Response<String> triggerJob(JobTriggerRequest request) {

        // rate limit
        if (!tokenBucket.tryAcquire(1, Duration.ofMillis(1000L))) {
            return Response.of(ResponseCode.CODE_502.getCode(), "Too many requests, please try again later.");
        }

        return toProtocolResponse(xxlJobService.trigger(
                OPENAPI_OPERATOR,
                request.getId(),
                request.getExecutorParam(),
                request.getAddressList()));
    }

    /**
     * 将平台统一响应转换为 XXL-JOB OpenAPI 协议响应。
     *
     * @param result 平台统一响应
     * @param <T> 响应数据类型
     * @return XXL-JOB 协议响应
     */
    private <T> Response<T> toProtocolResponse(AjaxResult<T> result) {
        return Response.of(result.getCode(), result.getMsg(), result.getData());
    }

}
