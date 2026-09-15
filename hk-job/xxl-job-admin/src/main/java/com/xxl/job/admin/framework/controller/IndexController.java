package com.xxl.job.admin.framework.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.security.annotation.ApiWhitelist;
import com.hk.common.security.annotation.RequiresLogin;
import com.xxl.job.admin.business.service.IXxlJobService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.Map;

/**
 * Job 服务基础 JSON 接口。页面由 hk-ui-next/apps/job 提供，不再渲染 Freemarker 模板。
 */
@RestController
public class IndexController extends BaseController {
    @Resource
    private IXxlJobService jobService;

    /** @return 服务状态与前端入口 */
    @GetMapping("/")
    @RequiresLogin
    public AjaxResult<Map<String, Object>> index() {
        return AjaxResult.ok(Map.of("service", "job", "frontend", "/hk/job/", "status", "UP"));
    }

    /** @return 调度概览统计 */
    @GetMapping("/dashboard")
    @RequiresLogin
    public AjaxResult<Map<String, Object>> dashboard() {
        return AjaxResult.ok(jobService.dashboardInfo());
    }

    /** @return 指定时间范围的趋势数据 */
    @GetMapping("/chartInfo")
    @RequiresLogin
    public AjaxResult<Map<String, Object>> chartInfo(@RequestParam Date startDate, @RequestParam Date endDate) {
        return jobService.chartInfo(startDate, endDate);
    }

    /** @return 前端帮助提示 */
    @GetMapping("/help")
    @RequiresLogin
    public AjaxResult<Map<String, String>> help() {
        return AjaxResult.ok(Map.of("message", "请通过 HK 平台任务管理菜单使用 Job 服务"));
    }

    /** @return 统一 JSON 错误响应 */
    @GetMapping("/errorpage")
    @ApiWhitelist
    public AjaxResult<Map<String, String>> errorPage() {
        return AjaxResult.fail("请求处理失败");
    }
}
