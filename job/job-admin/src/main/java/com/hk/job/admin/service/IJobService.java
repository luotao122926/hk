package com.hk.job.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.job.admin.domain.JobInfo;
import com.hk.job.admin.domain.dto.JobInfoDTO;

import java.util.Date;
import java.util.Map;

/**
 * 调度任务业务服务。
 *
 * @author hk
 * @date 2026-09-14 00:00:00
 */
public interface IJobService extends IService<JobInfo> {

    /**
     * 分页查询任务。
     *
     * @param query 任务查询条件
     * @return 分页任务列表
     */
    TableDataInfo pageList(JobInfoDTO query);

    /**
     * 新增任务。
     *
     * @param request  任务请求信息
     * @param operator 当前操作人用户名
     * @return 操作结果
     */
    AjaxResult<String> add(JobInfoDTO request, String operator);

    /**
     * 更新任务。
     *
     * @param request  任务请求信息
     * @param operator 当前操作人用户名
     * @return 操作结果
     */
    AjaxResult<String> update(JobInfoDTO request, String operator);

    /**
     * 删除任务。
     *
     * @param id       任务标识
     * @param operator 当前操作人用户名
     * @return 操作结果
     */
    AjaxResult<String> remove(int id, String operator);

    /**
     * 启动任务。
     *
     * @param id       任务标识
     * @param operator 当前操作人用户名
     * @return 操作结果
     */
    AjaxResult<String> start(int id, String operator);

    /**
     * 停止任务。
     *
     * @param id       任务标识
     * @param operator 当前操作人用户名
     * @return 操作结果
     */
    AjaxResult<String> stop(int id, String operator);

    /**
     * 触发任务。
     *
     * @param operator      当前操作人用户名
     * @param jobId         任务标识
     * @param executorParam 执行参数
     * @param addressList   执行器地址列表
     * @return 操作结果
     */
    AjaxResult<String> trigger(String operator, int jobId, String executorParam, String addressList);

    /**
     * 查询仪表盘信息。
     *
     * @return 仪表盘统计信息
     */
    Map<String, Object> dashboardInfo();

    /**
     * 查询图表统计信息。
     *
     * @param startDate 开始时间
     * @param endDate   结束时间
     * @return 图表统计结果
     */
    AjaxResult<Map<String, Object>> chartInfo(Date startDate, Date endDate);
}
