package com.hk.job.admin.scheduler.type;

import com.hk.job.admin.domain.JobInfo;

import java.util.Date;

/**
 * Schedule Type
 *
 * @author xuxueli 2020-10-29
 */
public abstract class ScheduleType {

    /**
     * generate next trigger time
     *
     * @param jobInfo       job info
     * @param fromTime      from time
     */
    public abstract Date generateNextTriggerTime(JobInfo jobInfo, Date fromTime) throws Exception;

}
