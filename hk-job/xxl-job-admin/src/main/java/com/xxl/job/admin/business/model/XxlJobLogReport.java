package com.xxl.job.admin.business.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Setter
@Getter
@TableName("xxl_job_log_report")

public class XxlJobLogReport {

	@TableId(value = "id", type = IdType.AUTO)
    private int id;

    private Date triggerDay;

    private int runningCount;

    private int sucCount;

    private int failCount;

    private Date updateTime;

}
