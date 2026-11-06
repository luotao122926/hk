package com.hk.job.admin.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 任务 GLUE 变更日志视图对象。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
@Getter
@Setter
public class JobLogGlueVO {

    /**
     * GLUE 日志标识。
     */
    private Long id;

    /**
     * 任务标识。
     */
    private Integer jobId;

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
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 创建者。
     */
    private String createBy;

    /**
     * 更新者。
     */
    private String updateBy;

    /**
     * 数据状态编码。
     */
    private String status;

    /**
     * 标准实体备注。
     */
    private String remark;

}
