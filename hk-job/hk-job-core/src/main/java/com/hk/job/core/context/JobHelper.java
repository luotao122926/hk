package com.hk.job.core.context;

import com.hk.job.core.log.JobFileAppender;
import com.xxl.tool.core.DateTool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.helpers.FormattingTuple;
import org.slf4j.helpers.MessageFormatter;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Date;

/**
 * helper for hk-job
 *
 * @author xuxueli 2020-11-05
 */
public class JobHelper {

    // ---------------------- job info ----------------------

    /**
     * current JobId
     *
     * @return jobId
     */
    public static long getJobId() {
        JobContext jobContext = JobContext.getJobContext();
        if (jobContext == null) {
            return -1;
        }

        return jobContext.getJobId();
    }

    /**
     * current JobParam
     *
     * @return jobParam
     */
    public static String getJobParam() {
        JobContext jobContext = JobContext.getJobContext();
        if (jobContext == null) {
            return null;
        }

        return jobContext.getJobParam();
    }

    // ---------------------- log info ----------------------

    /**
     * current job log time
     *
     * @return logDateTime
     */
    public static long getLogId() {
        JobContext jobContext = JobContext.getJobContext();
        if (jobContext == null) {
            return -1;
        }

        return jobContext.getLogId();
    }

    /**
     * current job log time
     *
     * @return logDateTime
     */
    public static long getLogDateTime() {
        JobContext jobContext = JobContext.getJobContext();
        if (jobContext == null) {
            return -1;
        }

        return jobContext.getLogDateTime();
    }

    /**
     * current job log filename
     *
     * @return logFileName
     */
    public static String getLogFileName() {
        JobContext jobContext = JobContext.getJobContext();
        if (jobContext == null) {
            return null;
        }

        return jobContext.getLogFileName();
    }

    // ---------------------- shard info ----------------------

    /**
     * current ShardIndex
     *
     * @return shardIndex
     */
    public static int getShardIndex() {
        JobContext jobContext = JobContext.getJobContext();
        if (jobContext == null) {
            return -1;
        }

        return jobContext.getShardIndex();
    }

    /**
     * current ShardTotal
     *
     * @return shardTotal
     */
    public static int getShardTotal() {
        JobContext jobContext = JobContext.getJobContext();
        if (jobContext == null) {
            return -1;
        }

        return jobContext.getShardTotal();
    }

    // ---------------------- tool for log ----------------------

    private static final Logger logger = LoggerFactory.getLogger("hk-job logger");

    /**
     * append log with pattern
     *
     * @param appendLogPattern  like "aaa {} bbb {} ccc"
     * @param appendLogArguments    like "111, true"
     */
    public static boolean log(String appendLogPattern, Object ... appendLogArguments) {

        FormattingTuple ft = MessageFormatter.arrayFormat(appendLogPattern, appendLogArguments);
        String appendLog = ft.getMessage();

        StackTraceElement callInfo = new Throwable().getStackTrace()[1];
        return logDetail(callInfo, appendLog);
    }

    /**
     * append exception stack
     *
     * @param e exception to log
     * return true if log success
     */
    public static boolean log(Throwable e) {

        StringWriter stringWriter = new StringWriter();
        e.printStackTrace(new PrintWriter(stringWriter));
        String appendLog = stringWriter.toString();

        StackTraceElement callInfo = new Throwable().getStackTrace()[1];
        return logDetail(callInfo, appendLog);
    }

    /**
     * append log
     *
     * @param callInfo      call info
     * @param appendLog     append log
     */
    private static boolean logDetail(StackTraceElement callInfo, String appendLog) {
        JobContext jobContext = JobContext.getJobContext();
        if (jobContext == null) {
            return false;
        }

        String formatAppendLog = DateTool.formatDateTime(new Date()) + " " +
                "[" + callInfo.getClassName() + "#" + callInfo.getMethodName() + "]" + "-" +
                "[" + callInfo.getLineNumber() + "]" + "-" +
                "[" + Thread.currentThread().getName() + "]" + " " +
                (appendLog != null ? appendLog : "");

        // appendlog
        String logFileName = jobContext.getLogFileName();

        if (logFileName!=null && !logFileName.trim().isEmpty()) {
            JobFileAppender.appendLog(logFileName, formatAppendLog);
            return true;
        } else {
            logger.info(">>>>>>>>>>> {}", formatAppendLog);
            return false;
        }
    }

    // ---------------------- tool for handleResult ----------------------

    /**
     * handle success
     *
     * @return true if handle success
     */
    public static boolean handleSuccess(){
        return handleResult(JobContext.HANDLE_CODE_SUCCESS, null);
    }

    /**
     * handle success with log msg
     *
     * @param handleMsg log msg
     * @return true if handle success
     */
    public static boolean handleSuccess(String handleMsg) {
        return handleResult(JobContext.HANDLE_CODE_SUCCESS, handleMsg);
    }

    /**
     * handle fail
     *
     * @return true if handle fail
     */
    public static boolean handleFail(){
        return handleResult(JobContext.HANDLE_CODE_FAIL, null);
    }

    /**
     * handle fail with log msg
     *
     * @param handleMsg log msg
     * @return true if handle fail
     */
    public static boolean handleFail(String handleMsg) {
        return handleResult(JobContext.HANDLE_CODE_FAIL, handleMsg);
    }

    /**
     * handle timeout
     *
     * @return true if handle timeout
     */
    public static boolean handleTimeout(){
        return handleResult(JobContext.HANDLE_CODE_TIMEOUT, null);
    }

    /**
     * handle timeout with log msg
     *
     * @param handleMsg log msg
     * @return true if handle timeout
     */
    public static boolean handleTimeout(String handleMsg){
        return handleResult(JobContext.HANDLE_CODE_TIMEOUT, handleMsg);
    }

    /**
     * handle result
     *
     * @param handleCode
     *
     *      200 : success
     *      500 : fail
     *      502 : timeout
     *
     * @param handleMsg log msg
     * @return true if handle success
     */
    public static boolean handleResult(int handleCode, String handleMsg) {
        JobContext jobContext = JobContext.getJobContext();
        if (jobContext == null) {
            return false;
        }

        jobContext.setHandleCode(handleCode);
        if (handleMsg != null) {
            jobContext.setHandleMsg(handleMsg);
        }
        return true;
    }


}
