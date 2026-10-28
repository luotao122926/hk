package com.hk.job.admin.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 任务 GLUE 变更日志实体。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
@Getter
@Setter
@TableName("job_logglue")
public class JobLogGlue {

    /**
     * GLUE 日志标识。
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 任务标识。
     */
    private int jobId;

    /**
     * 任务名称快照。
     */
    private String jobName;

    /**
     * GLUE 类型。
     */
    private String glueType;

    /**
     * GLUE 源代码。
     */
    private String glueSource;

    /**
     * GLUE 备注。
     */
    private String glueRemark;

    /**
     * 创建时间。
     */
    private Date addTime;

    /**
     * 更新时间。
     */
    private Date updateTime;

}
