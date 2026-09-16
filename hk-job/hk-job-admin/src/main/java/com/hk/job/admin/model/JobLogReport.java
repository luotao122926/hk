package com.hk.job.admin.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Setter
@Getter
@TableName("hk_job_log_report")

public class JobLogReport {

	@TableId(value = "id", type = IdType.AUTO)
    private int id;

    private Date triggerDay;

    private int runningCount;

    private int sucCount;

    private int failCount;

    private Date updateTime;

}
