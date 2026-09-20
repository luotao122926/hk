package com.hk.job.admin.scheduler.type.strategy;

import com.hk.job.admin.domain.JobInfo;
import com.hk.job.admin.scheduler.cron.CronExpression;
import com.hk.job.admin.scheduler.type.ScheduleType;

import java.util.Date;

public class CronScheduleType extends ScheduleType {

    @Override
    public Date generateNextTriggerTime(JobInfo jobInfo, Date fromTime) throws Exception {
        // generate next trigger time, with cron
        return new CronExpression(jobInfo.getScheduleConf()).getNextValidTimeAfter(fromTime);
    }

}
