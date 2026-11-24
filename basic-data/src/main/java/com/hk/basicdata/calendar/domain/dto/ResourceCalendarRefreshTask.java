package com.hk.basicdata.calendar.domain.dto;

import java.util.List;

/**
 * Redis 队列中的资源池日历刷新任务，增量快照用于从历史可用时间扣除本次异常。
 *
 * @param fullRefresh 是否为计划周期或手动触发的全量覆盖
 * @param affectedRules 新增或修改后异常规则的快照
 * @param operator 提交任务的操作人
 * @param dataSourceKey 提交任务的数据源标识，为空时使用默认数据源
 * @author hk
 * @date 2026-11-19 10:00:00
 */
public record ResourceCalendarRefreshTask(boolean fullRefresh, List<ExceptionCalendarDTO> affectedRules,
        String operator, String dataSourceKey) {
}
