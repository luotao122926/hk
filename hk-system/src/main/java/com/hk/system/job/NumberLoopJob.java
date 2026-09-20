package com.hk.system.job;

import com.hk.job.core.context.JobHelper;
import com.hk.job.core.handler.annotation.Job;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 数字循环 Job 功能验证任务。
 *
 * @author hk
 * @date 2026-09-17 00:00:00
 */
@Slf4j
@Component
public class NumberLoopJob {

    /**
     * 每秒依次打印一到十，并同步写入 Job 执行日志。
     *
     * @throws InterruptedException 任务线程被中断时抛出
     */
    @Job("numberLoopJobHandler")
    public void execute() throws InterruptedException {
        for (int number = 1; number <= 10; number++) {
            log.info("Job 数字循环任务，当前数字：{}", number);
            JobHelper.log("Job 数字循环任务，当前数字：{}", number);
            Thread.sleep(1000L);
        }
    }
}
