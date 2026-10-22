package com.hk.job.core.log;

import com.hk.common.core.utils.DateUtils;
import com.hk.common.core.utils.StringUtils;
import com.hk.job.core.openapi.executor.dto.LogData;
import com.hk.job.core.util.JobFileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

/**
 * store trigger log in each log-file
 *
 * @author xuxueli 2016-3-12 19:25:12
 */
public class JobFileAppender {
    private static final Logger logger = LoggerFactory.getLogger(JobFileAppender.class);

    /**
     * log base path
     * <p>
     * strut like:
     * ---/
     * ---/gluesource/10_1514171108000.js
     * ---/callbacklogs/hk-job-callback-1761412677119.log
     * ---/2017-12-25/639.log
     * ---/2017-12-25/821.log
     *
     */
    private static String logBasePath;
    private static String glueSrcPath;
    private static String callbackLogPath;

    /**
     * init log path
     */
    public static void initLogPath(String logPath) throws IOException {
        // init
        if (StringUtils.isBlank(logPath)) {
            throw new RuntimeException("hk-job logPath cannot be empty");
        }
        logBasePath = logPath.trim();

        // mk base dir
        File logPathDir = new File(logBasePath);
        JobFileUtils.createDirectories(logPathDir);
        logBasePath = logPathDir.getPath();

        // mk glue dir
        File glueBaseDir = new File(logPathDir, "gluesource");
        JobFileUtils.createDirectories(glueBaseDir);
        glueSrcPath = glueBaseDir.getPath();

        // mk callback log dir
        File callbackBaseDir = new File(logPathDir, "callbacklogs");
        JobFileUtils.createDirectories(callbackBaseDir);
        callbackLogPath = callbackBaseDir.getPath();
    }

    public static String getLogPath() {
        return logBasePath;
    }

    public static String getGlueSrcPath() {
        return glueSrcPath;
    }

    public static String getCallbackLogPath() {
        return callbackLogPath;
    }

    /**
     * log filename, like "logPath/yyyy-MM-dd/9999.log"
     *
     * @param logId log id
     * @return log file name
     */
    public static String makeLogFileName(Date triggerDate, long logId) {

        // "filePath/yyyy-MM-dd"
        File logFilePath = new File(getLogPath(), DateUtils.formatDate(triggerDate));
        try {
            JobFileUtils.createDirectories(logFilePath);
        } catch (IOException e) {
            throw new RuntimeException("JobFileAppender makeLogFileName error, logFilePath:" + logFilePath.getPath(), e);
        }

        // filePath/yyyy-MM-dd/9999.log
        return logFilePath.getPath()
                .concat(File.separator)
                .concat(String.valueOf(logId))
                .concat(".log");
    }

    /**
     * append log
     *
     * @param logFileName log file name
     * @param appendLog   append log
     */
    public static void appendLog(String logFileName, String appendLog) {

        // valid
        if (StringUtils.isBlank(logFileName) || appendLog == null) {
            return;
        }

        // append log
        try {
            JobFileUtils.writeLines(logFileName, List.of(appendLog), true);
        } catch (IOException e) {
            throw new RuntimeException("JobFileAppender appendLog error, logFileName:" + logFileName, e);
        }
    }

    /**
     * support read log-file
     *
     * @param logFileName log file name
     * @param fromLineNum from line num
     * @return log content
     */
    public static LogData readLog(String logFileName, final int fromLineNum) {

        // valid
        if (StringUtils.isBlank(logFileName)) {
            return new LogData(fromLineNum, 0, "readLog fail, logFile not found", true);
        }
        if (!JobFileUtils.exists(logFileName)) {
            return new LogData(fromLineNum, 0, "readLog fail, logFile not exists", true);
        }

        // read data
        StringBuilder logContentBuilder = new StringBuilder();
        // num: [from, to], start as 1
        AtomicInteger toLineNum = new AtomicInteger(0);
        AtomicInteger currentLineNum = new AtomicInteger(0);
        // do read
        try {
            JobFileUtils.readLines(logFileName, new Consumer<>() {
                @Override
                public void accept(String line) {
                    // refresh line num
                    currentLineNum.incrementAndGet();

                    // valid
                    if (currentLineNum.get() < fromLineNum) {
                        return;
                    }

                    // collect line data
                    toLineNum.set(currentLineNum.get());
                    logContentBuilder.append(line).append(System.lineSeparator());      // [from, to], start as 1
                }
            });
        } catch (IOException e) {
            logger.error("JobFileAppender readLog error, logFileName:{}, fromLineNum:{}", logFileName, fromLineNum, e);
        }

        // result
        return new LogData(fromLineNum, toLineNum.get(), logContentBuilder.toString(), false);
    }

}
