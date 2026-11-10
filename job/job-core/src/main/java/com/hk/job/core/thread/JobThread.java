package com.hk.job.core.thread;

import com.hk.common.core.trace.TraceContext;

import com.hk.common.core.web.domain.AjaxResult;
import com.hk.job.core.context.JobContext;
import com.hk.job.core.context.JobHelper;
import com.hk.job.core.executor.JobExecutor;
import com.hk.job.core.handler.IJobHandler;
import com.hk.job.core.log.JobFileAppender;
import com.hk.job.core.openapi.admin.dto.CallbackData;
import com.hk.job.core.openapi.executor.dto.TriggerRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Date;
import java.util.Set;
import java.util.concurrent.*;


/**
 * handler thread
 *
 * @author xuxueli 2016-1-16 19:52:47
 */
public class JobThread extends Thread {
    private static final Logger logger = LoggerFactory.getLogger(JobThread.class);

    private final int jobId;
    private final IJobHandler handler;
    private final LinkedBlockingQueue<TriggerRequest> triggerQueue;
    private final Set<Long> triggerLogIdSet;                        // avoid repeat trigger for the same TRIGGER_LOG_ID

    private volatile boolean toStop = false;                        // thread stop flag
    private String stopReason;

    private boolean running = false;                                // if running job
    private int idleTimes = 0;                                        // idle times


    public JobThread(int jobId, IJobHandler handler) {
        this.jobId = jobId;
        this.handler = handler;
        this.triggerQueue = new LinkedBlockingQueue<>();
        this.triggerLogIdSet = ConcurrentHashMap.newKeySet();        // Collections.synchronizedSet(new HashSet<Long>());

        // assign job thread name
        this.setName("job, JobThread-" + jobId + "-" + System.currentTimeMillis());
    }

    public IJobHandler getHandler() {
        return handler;
    }

    /**
     * new trigger to queue
     */
    public AjaxResult<String> pushTriggerQueue(TriggerRequest triggerParam) {
        // avoid repeat
        if (!triggerLogIdSet.add(triggerParam.getLogId())) {
            logger.info(">>>>>>>>>>> repeat trigger job, logId:{}", triggerParam.getLogId());
            return new AjaxResult<>(JobContext.HANDLE_CODE_FAIL, "repeat trigger job, logId:" + triggerParam.getLogId());
        }

        // push trigger queue
        triggerQueue.add(triggerParam);
        return AjaxResult.ok();
    }

    /**
     * kill job thread
     */
    public void toStop(String stopReason) {
        /**
         * Thread.interrupt只支持终止线程的阻塞状态(wait、join、sleep)，
         * 在阻塞出抛出InterruptedException异常,但是并不会终止运行的线程本身；
         * 所以需要注意，此处彻底销毁本线程，需要通过共享变量方式；
         */
        this.toStop = true;
        this.stopReason = stopReason;
    }

    /**
     * is running job
     */
    public boolean isRunningOrHasQueue() {
        return running || !triggerQueue.isEmpty();
    }

    @Override
    public void run() {

        // invoke init-method, only once
        try {
            handler.init();
        } catch (Throwable e) {
            logger.error(e.getMessage(), e);
        }

        // invoke job, listen schedule-center
        while (!toStop) {
            running = false;
            idleTimes++;

            try (TraceContext.Scope ignored = TraceContext.open(TraceContext.generate())) {
                TriggerRequest triggerParam = null;
                try {
                    // to check toStop signal, we need cycle, so we cannot use queue.take(), instead of poll(timeout)
                    triggerParam = triggerQueue.poll(3L, TimeUnit.SECONDS);
                    if (triggerParam != null) {
                        running = true;
                        idleTimes = 0;
                        triggerLogIdSet.remove(triggerParam.getLogId());

                        // log filename, like "logPath/yyyy-MM-dd/9999.log"
                        String logFileName = JobFileAppender.makeLogFileName(new Date(triggerParam.getLogDateTime()), triggerParam.getLogId());
                        JobContext jobContext = new JobContext(
                                triggerParam.getJobId(),
                                triggerParam.getExecutorParams(),
                                triggerParam.getLogId(),
                                triggerParam.getLogDateTime(),
                                logFileName,
                                triggerParam.getBroadcastIndex(),
                                triggerParam.getBroadcastTotal());

                        // init job context
                        JobContext.setJobContext(jobContext);

                        // execute
                        JobHelper.log("<br>----------- job job execute start -----------<br>----------- Param:" + jobContext.getJobParam());

                        if (triggerParam.getExecutorTimeout() > 0) {
                            // limit timeout
                            Thread futureThread = null;
                            try {
                                FutureTask<Boolean> futureTask = new FutureTask<>(new Callable<>() {
                                    @Override
                                    public Boolean call() throws Exception {

                                        // init job context
                                        JobContext.setJobContext(jobContext);

                                        handler.execute();
                                        return true;
                                    }
                                });
                                futureThread = new Thread(TraceContext.wrap(futureTask));
                                futureThread.setName("job, JobThread-future-" + jobId + "-" + System.currentTimeMillis());
                                futureThread.start();

                                Boolean tempResult = futureTask.get(triggerParam.getExecutorTimeout(), TimeUnit.SECONDS);
                            } catch (TimeoutException e) {

                                JobHelper.log("<br>----------- job job execute timeout");
                                JobHelper.log(e);

                                // handle result
                                JobHelper.handleTimeout("job execute timeout ");
                            } finally {
                                assert futureThread != null;
                                futureThread.interrupt();
                            }
                        } else {
                            // just execute
                            handler.execute();
                        }

                        // valid execute handle data
                        if (JobContext.getJobContext().getHandleCode() <= 0) {
                            JobHelper.handleFail("job handle result lost.");
                        } else {
                            String tempHandleMsg = JobContext.getJobContext().getHandleMsg();
                            tempHandleMsg = (tempHandleMsg != null && tempHandleMsg.length() > 50000)
                                    ? tempHandleMsg.substring(0, 50000).concat("...")
                                    : tempHandleMsg;
                            JobContext.getJobContext().setHandleMsg(tempHandleMsg);
                        }
                        JobHelper.log("<br>----------- job job execute end(finish) -----------<br>----------- Result: handleCode="
                                + JobContext.getJobContext().getHandleCode()
                                + ", handleMsg = "
                                + JobContext.getJobContext().getHandleMsg()
                        );

                    } else {
                        if (idleTimes > 30) {
                            if (triggerQueue.isEmpty()) {    // avoid concurrent trigger causes jobId-lost
                                JobExecutor.getInstance().removeJobThread(jobId, "excutor idle times over limit.");
                            }
                        }
                    }
                } catch (Throwable e) {
                    if (toStop) {
                        JobHelper.log("<br>----------- JobThread toStop, stopReason:" + stopReason);
                    }

                    // handle result
                    StringWriter stringWriter = new StringWriter();
                    e.printStackTrace(new PrintWriter(stringWriter));
                    String errorMsg = stringWriter.toString();

                    JobHelper.handleFail(errorMsg);

                    JobHelper.log("<br>----------- JobThread Exception:" + errorMsg + "<br>----------- job job execute end(error) -----------");
                } finally {
                    if (triggerParam != null) {
                        // callback handler info
                        if (!toStop) {
                            // common
                            JobExecutor.getInstance().getTriggerCallbackThreadHelper().pushCallBack(new CallbackData(
                                    triggerParam.getLogId(),
                                    triggerParam.getLogDateTime(),
                                    JobContext.getJobContext().getHandleCode(),
                                    JobContext.getJobContext().getHandleMsg())
                            );
                        } else {
                            // is killed
                            JobExecutor.getInstance().getTriggerCallbackThreadHelper().pushCallBack(new CallbackData(
                                    triggerParam.getLogId(),
                                    triggerParam.getLogDateTime(),
                                    JobContext.HANDLE_CODE_FAIL,
                                    stopReason + " [job running, killed]")
                            );
                        }
                    }
                }
            }
        }

        // callback trigger request in queue
        while (triggerQueue != null && !triggerQueue.isEmpty()) {
            TriggerRequest triggerParam = triggerQueue.poll();
            if (triggerParam != null) {
                // is killed
                JobExecutor.getInstance().getTriggerCallbackThreadHelper().pushCallBack(new CallbackData(
                        triggerParam.getLogId(),
                        triggerParam.getLogDateTime(),
                        JobContext.HANDLE_CODE_FAIL,
                        stopReason + " [job not executed, in the job queue, killed.]")
                );
            }
        }

        // invoke destroy-method, only once
        try {
            handler.destroy();
        } catch (Throwable e) {
            logger.error(e.getMessage(), e);
        }

        logger.info(">>>>>>>>>>> job JobThread stoped, hashCode:{}", Thread.currentThread());
    }
}
