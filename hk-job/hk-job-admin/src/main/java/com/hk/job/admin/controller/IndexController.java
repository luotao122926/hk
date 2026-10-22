package com.hk.job.admin.controller;

import com.hk.common.core.web.domain.AjaxResult;
import com.hk.job.admin.service.IJobService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.Map;

/**
 * Job 服务基础接口。
 *
 * @author hk
 * @date 2026-09-15 10:20:00
 */
@RestController
public class IndexController {

    @Resource
    private IJobService jobService;

    /**
     * 查询服务状态与前端入口。
     *
     * @return 服务状态与前端入口
     */
    @GetMapping("/")
    public AjaxResult<Map<String, Object>> index() {
        return AjaxResult.ok(Map.of("service", "job", "frontend", "/hk/job/", "status", "UP"));
    }

    /**
     * 查询调度概览统计。
     *
     * @return 调度概览统计
     */
    @GetMapping("/dashboard")
    public AjaxResult<Map<String, Object>> dashboard() {
        return AjaxResult.ok(jobService.dashboardInfo());
    }

    /**
     * 查询指定时间范围的调度趋势。
     *
     * @param startDate 开始时间
     * @param endDate   结束时间
     * @return 调度趋势数据
     */
    @GetMapping("/chartInfo")
    public AjaxResult<Map<String, Object>> chartInfo(@RequestParam Date startDate, @RequestParam Date endDate) {
        return jobService.chartInfo(startDate, endDate);
    }

    /**
     * 查询前端帮助提示。
     *
     * @return 前端帮助提示
     */
    @GetMapping("/help")
    public AjaxResult<Map<String, String>> help() {
        return AjaxResult.ok(Map.of("message", "请通过 HK 平台任务管理菜单使用 Job 服务"));
    }

}
