package com.hk.job.admin.domain.dto;

import com.hk.common.core.web.domain.BaseQueryDTO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 调度日志报表查询数据传输对象。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
@Getter
@Setter
public class JobLogReportDTO extends BaseQueryDTO {

    /**
     * 统计开始日期。
     */
    private Date triggerDayFrom;

    /**
     * 统计结束日期。
     */
    private Date triggerDayTo;
}
