package com.hk.job.admin.scheduler.type.strategy;

import com.hk.job.admin.domain.JobInfo;
import com.hk.job.admin.scheduler.type.ScheduleType;

import java.util.Date;

public class NoneScheduleType extends ScheduleType {

    @Override
    public Date generateNextTriggerTime(JobInfo jobInfo, Date fromTime) throws Exception {
        // generate none trigger-time
        return null;
    }

}
