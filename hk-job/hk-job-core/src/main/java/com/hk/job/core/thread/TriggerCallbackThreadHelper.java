package com.hk.job.core.thread;

import com.hk.job.core.constant.Const;
import com.hk.job.core.context.JobContext;
import com.hk.job.core.context.JobHelper;
import com.hk.job.core.executor.JobExecutor;
import com.hk.job.core.log.JobFileAppender;
import com.hk.job.core.openapi.admin.AdminBiz;
import com.hk.job.core.openapi.admin.dto.CallbackData;
import com.hk.job.core.openapi.admin.dto.CallbackRequest;
import com.hk.common.core.concurrent.CyclicThread;
import com.hk.common.core.concurrent.MessageQueue;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.utils.DigestUtils;
import com.hk.job.core.util.JobFileUtils;
import com.hk.job.core.util.JobJsonUtils;
import com.hk.common.core.web.domain.AjaxResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * Trigger Callback Thread
 *
 * Created by xuxueli on 16/7/22.
 */
public class TriggerCallbackThreadHelper {
    private static final Logger logger = LoggerFactory.getLogger(TriggerCallbackThreadHelper.class);


    /**
     * callback message-queue
     */
    private volatile MessageQueue<CallbackData> callbackMessageQueue;

    /**
     * retry callback-file thread
     */
    private CyclicThread retryCallbackThread;


    /**
     * start
     */
    public void start(final JobExecutor jobExecutor) {

        // valid
        if (jobExecutor.getAdminBizList() == null) {
            logger.warn(">>>>>>>>>>> hk-job, executor callback config fail, adminAddresses is null.");
            return;
        }


        /**
         * 1、callback message-queue
         */
        callbackMessageQueue = new MessageQueue<CallbackData>(
                "TriggerCallbackThreadHelper#callbackMessageQueue",
                messages -> {

                    // do callback
                    doCallback(messages, jobExecutor);
                },
                1,
                50);

        /**
         * 2、retry callback-file thread
         */
        retryCallbackThread = new CyclicThread("TriggerCallbackThreadHelper#retryCallbackThread", true, new Runnable() {
            @Override
            public void run() {

                // valid empty path
                File callbackLogPath = new File(JobFileAppender.getCallbackLogPath());
                if (!callbackLogPath.exists()) {
                    return;
                }
                // valid file type: must be directory
                if (!JobFileUtils.isDirectory(callbackLogPath)) {
                    JobFileUtils.delete(callbackLogPath);
                    return;
                }
                // valid none file
                if (StringUtils.isEmpty(callbackLogPath.listFiles())) {
                    return;
                }

                // load and clear file, do retry
                for (File callbackLogFile: callbackLogPath.listFiles()) {
                    try {
                        // load data
                        String callbackData = JobFileUtils.readString(callbackLogFile.getPath());
                        if (StringUtils.isBlank(callbackData)) {
                            JobFileUtils.delete(callbackLogFile);
                            continue;
                        }

                        // parse callback param
                        List<CallbackData> callbackParamList = JobJsonUtils.fromJsonList(callbackData, CallbackData.class);
                        JobFileUtils.delete(callbackLogFile);

                        // retry callback
                        doCallback(callbackParamList, jobExecutor);
                    } catch (IOException e) {
                        logger.error(">>>>>>>>>>> TriggerCallbackThread retryFailCallbackFile error, callbackLogFile:{}", callbackLogFile.getPath(), e);
                    }
                }

            }
        }, Const.BEAT_TIMEOUT * 1000L, true);
        retryCallbackThread.start();
    }

    /**
     * stop
     */
    public void stop(){
        // 1、stop callbackMessageQueue
        if (callbackMessageQueue != null) {
            callbackMessageQueue.stop();        // attempt wait for callback finish
        }

        // 2、stop retryCallbackThread
        if (callbackMessageQueue != null) {
            retryCallbackThread.stop();
        }
    }


    /**
     * submit callback message
     */
    public void pushCallBack(CallbackData callback){
        if (!callbackMessageQueue.produce(callback)) {
            doCallback(new ArrayList<>(Collections.singletonList(callback)), JobExecutor.getInstance());
        }
        logger.debug(">>>>>>>>>>> hk-job, push callback request, logId:{}", callback.getLogId());
    }


    // ---------------------- do callback ----------------------

    /**
     * do callback, will retry if error
     *
     * @param callbackDataList callback data list
     */
    private void doCallback(List<CallbackData> callbackDataList, final JobExecutor jobExecutor){
        boolean callbackRet = false;

        // callback request, will retry + append-log if fail
        for (AdminBiz adminBiz: jobExecutor.getAdminBizList()) {
            try {
                AjaxResult<String> callbackResult = adminBiz.callback(new CallbackRequest(callbackDataList));
                if (callbackResult!=null && callbackResult.isSuccess()) {
                    appendCallbackResult(callbackDataList, "<br>----------- hk-job job callback finish.");
                    callbackRet = true;
                    break;
                } else {
                    appendCallbackResult(callbackDataList, "<br>----------- hk-job job callback fail, callbackResult:" + callbackResult);
                }
            } catch (Throwable e) {
                appendCallbackResult(callbackDataList, "<br>----------- hk-job job callback error, errorMsg:" + e.getMessage());
            }
        }

        // write callback-file, will retry later
        if (!callbackRet) {
            writeCallbackLog(callbackDataList);
        }
    }

    /**
     * append callback result, to each joblog
     */
    private void appendCallbackResult(List<CallbackData> callbackParamList, String logContent){
        for (CallbackData callbackParam: callbackParamList) {
            String logFileName = JobFileAppender.makeLogFileName(new Date(callbackParam.getLogDateTime()), callbackParam.getLogId());
            JobContext.setJobContext(new JobContext(
                    -1,
                    null,
                    -1,
                    -1,
                    logFileName,
                    -1,
                    -1));
            JobHelper.log(logContent);
        }
    }


    // ---------------------- fail-callback file ----------------------

    /**
     * fail-callback file name
     */
    private static final String failCallbackFileName = JobFileAppender
            .getCallbackLogPath()
            .concat(File.separator)
            .concat("hk-job-callback-{x}")
            .concat(".log");

    /**
     * write fail-callback file, will retry later
     *
     * @param callbackParamList callback param list
     */
    private void writeCallbackLog(List<CallbackData> callbackParamList) {
        // valid
        if (StringUtils.isEmpty(callbackParamList)) {
            return;
        }

        // generate callback data
        String callbackData = JobJsonUtils.toJson(callbackParamList);
        String callbackDataMd5 = DigestUtils.md5Hex(callbackData);


        // create file
        String finalLogFileName = failCallbackFileName.replace("{x}", callbackDataMd5);

        // write callback log
        try {
            JobFileUtils.writeString(finalLogFileName, callbackData);
        } catch (IOException e) {
            logger.error(">>>>>>>>>>> TriggerCallbackThread appendFailCallbackFile error, finalLogFileName:{}", finalLogFileName, e);
        }
    }

}
