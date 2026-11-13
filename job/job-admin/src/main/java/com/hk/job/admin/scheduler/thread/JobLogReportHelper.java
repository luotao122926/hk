package com.hk.job.admin.scheduler.thread;

import com.hk.common.core.utils.concurrent.CyclicThread;
import com.hk.job.admin.domain.JobLogReport;
import com.hk.job.admin.scheduler.config.JobAdminBootstrap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * job log report helper
 *
 * @author xuxueli 2019-11-22
 */
public class JobLogReportHelper {
    private static final Logger logger = LoggerFactory.getLogger(JobLogReportHelper.class);

    private CyclicThread logReportThread;
    private AtomicLong lastCleanLogTime;

    /**
     * start
     */
    public void start() {

        /**
         * last clean log time  （ Thread-safe concurrent reading and writing ）
         */
        lastCleanLogTime = new AtomicLong(0);

        // log report thread
        logReportThread = new CyclicThread("JobLogReportHelper#logReportThread", true, new Runnable() {
            @Override
            public void run() {

                // 1、log-report refresh: refresh log report in 3 days
                for (int i = 0; i < 3; i++) {

                    // today
                    Calendar itemDay = Calendar.getInstance();
                    itemDay.add(Calendar.DAY_OF_MONTH, -i);
                    itemDay.set(Calendar.HOUR_OF_DAY, 0);
                    itemDay.set(Calendar.MINUTE, 0);
                    itemDay.set(Calendar.SECOND, 0);
                    itemDay.set(Calendar.MILLISECOND, 0);

                    Date todayFrom = itemDay.getTime();

                    itemDay.set(Calendar.HOUR_OF_DAY, 23);
                    itemDay.set(Calendar.MINUTE, 59);
                    itemDay.set(Calendar.SECOND, 59);
                    itemDay.set(Calendar.MILLISECOND, 999);

                    Date todayTo = itemDay.getTime();

                    // refresh log-report every minute
                    JobLogReport jobLogReport = new JobLogReport();
                    jobLogReport.setTriggerDay(todayFrom);
                    jobLogReport.setRunningCount(0);
                    jobLogReport.setSucCount(0);
                    jobLogReport.setFailCount(0);
                    jobLogReport.setUpdateTime(new Date());

                    // fill count-data
                    Map<String, Object> triggerCountMap = JobAdminBootstrap.getInstance().getJobLogMapper().findLogReport(todayFrom, todayTo);
                    if (triggerCountMap != null && !triggerCountMap.isEmpty()) {
                        int triggerDayCount = triggerCountMap.containsKey("triggerDayCount") ? Integer.parseInt(String.valueOf(triggerCountMap.get("triggerDayCount"))) : 0;
                        int triggerDayCountRunning = triggerCountMap.containsKey("triggerDayCountRunning") ? Integer.parseInt(String.valueOf(triggerCountMap.get("triggerDayCountRunning"))) : 0;
                        int triggerDayCountSuc = triggerCountMap.containsKey("triggerDayCountSuc") ? Integer.parseInt(String.valueOf(triggerCountMap.get("triggerDayCountSuc"))) : 0;
                        int triggerDayCountFail = triggerDayCount - triggerDayCountRunning - triggerDayCountSuc;

                        jobLogReport.setRunningCount(triggerDayCountRunning);
                        jobLogReport.setSucCount(triggerDayCountSuc);
                        jobLogReport.setFailCount(triggerDayCountFail);
                    }

                    // do refresh:
                    JobAdminBootstrap.getInstance().getJobLogReportMapper().saveOrUpdate(jobLogReport);      // 0-fail; 1-save suc; 2-update suc;
                }

                // 2、log-clean: switch open & once each day
                if (JobAdminBootstrap.getInstance().getLogretentiondays() > 0
                        && System.currentTimeMillis() - lastCleanLogTime.longValue() > 24 * 60 * 60 * 1000) {

                    // expire-time
                    Calendar expiredDay = Calendar.getInstance();
                    expiredDay.add(Calendar.DAY_OF_MONTH, -1 * JobAdminBootstrap.getInstance().getLogretentiondays());
                    expiredDay.set(Calendar.HOUR_OF_DAY, 0);
                    expiredDay.set(Calendar.MINUTE, 0);
                    expiredDay.set(Calendar.SECOND, 0);
                    expiredDay.set(Calendar.MILLISECOND, 0);
                    Date clearBeforeTime = expiredDay.getTime();

                    // clean expired log
                    List<Long> logIds = null;
                    do {
                        logIds = JobAdminBootstrap.getInstance().getJobLogMapper().findClearLogIds(0, 0, clearBeforeTime, 0, 1000);
                        if (logIds != null && !logIds.isEmpty()) {
                            JobAdminBootstrap.getInstance().getJobLogMapper().clearLog(logIds);
                        }
                    } while (logIds != null && !logIds.isEmpty());

                    // update clean time
                    lastCleanLogTime.set(System.currentTimeMillis());
                }

            }
        }, 60 * 1000L, true);
        logReportThread.start();

    }

    /**
     * stop
     */
    public void stop() {
        logReportThread.stop();
    }

}
