package com.hk.job.admin.scheduler.thread;

import com.hk.common.core.utils.concurrent.CyclicThread;
import com.hk.common.core.utils.DateUtils;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.job.admin.domain.JobLog;
import com.hk.job.admin.scheduler.config.JobAdminBootstrap;
import com.hk.job.admin.util.I18nUtil;
import com.hk.job.core.context.JobContext;
import com.hk.job.core.openapi.admin.dto.CallbackData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;
import java.util.List;
import java.util.concurrent.*;

/**
 * job complate, for callback and result-lost
 *
 * @author xuxueli 2015-9-1 18:05:56
 */
public class JobCompleteHelper {
    private static final Logger logger = LoggerFactory.getLogger(JobCompleteHelper.class);

    // ---------------------- monitor ----------------------

    private ThreadPoolExecutor callbackThreadPool = null;
    private CyclicThread jobMonitorThread;

    /**
     * start
     */
    public void start() {

        // 1、callbackThreadPool
        callbackThreadPool = new ThreadPoolExecutor(
                2,
                20,
                30L,
                TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(3000),
                new ThreadFactory() {
                    @Override
                    public Thread newThread(Runnable r) {
                        return new Thread(r, "job, admin JobLosedMonitorHelper-callbackThreadPool-" + r.hashCode());
                    }
                },
                new RejectedExecutionHandler() {
                    @Override
                    public void rejectedExecution(Runnable r, ThreadPoolExecutor executor) {
                        r.run();
                        logger.warn(">>>>>>>>>>> job, callback too fast, match threadpool rejected handler(run now).");
                    }
                });


        // 2、jobMonitorThread
        jobMonitorThread = new CyclicThread("JobCompleteHelper#jobMonitorThread", true, new Runnable() {
            @Override
            public void run() {
                // 任务结果丢失处理：调度记录停留在 "运行中" 状态超过10min，且对应执行器心跳注册失败不在线，则将本地调度主动标记失败；
                Date losedTime = DateUtils.addMinutes(new Date(), -10);
                List<Long> losedJobIds = JobAdminBootstrap.getInstance().getJobLogMapper().findLostJobIds(losedTime);

                if (losedJobIds != null && losedJobIds.size() > 0) {
                    for (Long logId : losedJobIds) {

                        JobLog jobLog = new JobLog();
                        jobLog.setId(logId);

                        jobLog.setHandleTime(new Date());
                        jobLog.setHandleCode(JobContext.HANDLE_CODE_FAIL);
                        jobLog.setHandleMsg(I18nUtil.getString("joblog_lost_fail"));

                        JobAdminBootstrap.getInstance().getJobCompleter().complete(jobLog);
                    }

                }
            }
        }, 60 * 1000L, true);
        jobMonitorThread.start();

    }

    /**
     * stop
     */
    public void stop() {

        // 1、callbackThreadPool
        callbackThreadPool.shutdownNow();

        // 2、jobMonitorThread
        jobMonitorThread.stop();
    }


    // ---------------------- helper ----------------------

    /**
     * callback
     *
     * @param callbackParamList callback param
     * @return callback result
     */
    public AjaxResult<String> callback(List<CallbackData> callbackParamList) {

        callbackThreadPool.execute(new Runnable() {
            @Override
            public void run() {
                for (CallbackData callbackRequest : callbackParamList) {
                    AjaxResult<String> callbackResult = doCallback(callbackRequest);
                    logger.debug(">>>>>>>>> JobApiController.callback {}, callbackRequest={}, callbackResult={}",
                            (callbackResult.isSuccess() ? "success" : "fail"), callbackRequest, callbackResult);
                }
            }
        });

        return AjaxResult.ok();
    }

    private AjaxResult<String> doCallback(CallbackData handleCallbackParam) {
        // valid log item
        JobLog log = JobAdminBootstrap.getInstance().getJobLogMapper().load(handleCallbackParam.getLogId());
        if (log == null) {
            return AjaxResult.fail("log item not found.");
        }
        if (log.getHandleCode() > 0) {
            return AjaxResult.fail("log repeate callback.");     // avoid repeat callback, trigger child job etc
        }

        // handle msg
        StringBuffer handleMsg = new StringBuffer();
        if (log.getHandleMsg() != null) {
            handleMsg.append(log.getHandleMsg()).append("<br>");
        }
        if (handleCallbackParam.getHandleMsg() != null) {
            handleMsg.append(handleCallbackParam.getHandleMsg());
        }

        // success, save log
        log.setHandleTime(new Date());
        log.setHandleCode(handleCallbackParam.getHandleCode());
        log.setHandleMsg(handleMsg.toString());
        JobAdminBootstrap.getInstance().getJobCompleter().complete(log);

        return AjaxResult.ok();
    }


}
