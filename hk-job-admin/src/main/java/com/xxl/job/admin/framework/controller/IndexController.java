package com.xxl.job.admin.framework.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.security.annotation.ApiWhitelist;
import com.hk.common.security.annotation.RequiresLogin;
import com.xxl.job.admin.business.service.IXxlJobService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.Map;

/**
 * Job 服务基础接口。
 *
 * <p>旧版控制台通过 Freemarker 返回 AdminLTE 页面；页面现已迁移到
 * {@code hk-ui-next/apps/job}，此控制器只保留平台需要的 JSON 数据接口，
 * 不再承担页面壳、菜单拼装或模板渲染。</p>
 */
@RestController
public class IndexController extends BaseController {

    @Resource
    private IXxlJobService jobService;

    /**
     * 服务探活及前端入口信息。
     *
     * @return 服务状态
     */
    @GetMapping("/")
    @RequiresLogin
    public AjaxResult<Map<String, Object>> index() {
        return AjaxResult.ok(Map.of("service", "job", "frontend", "/hk/job/", "status", "UP"));
    }

    /**
     * 查询调度概览统计，供任务管理页面按需展示。
     *
     * @return 调度统计
     */
    @GetMapping("/dashboard")
    @RequiresLogin
    public AjaxResult<Map<String, Object>> dashboard() {
        return AjaxResult.ok(jobService.dashboardInfo());
    }

    /**
     * 查询指定时间范围的调度趋势。
     *
     * @param startDate 开始时间
     * @param endDate   结束时间
     * @return 趋势数据
     */
    @GetMapping("/chartInfo")
    @RequiresLogin
    public AjaxResult<Map<String, Object>> chartInfo(@RequestParam Date startDate,
                                                     @RequestParam Date endDate) {
        return jobService.chartInfo(startDate, endDate);
    }

    /**
     * 提供前端帮助入口的 JSON 提示，不再返回模板视图。
     *
     * @return 帮助信息
     */
    @GetMapping("/help")
    @RequiresLogin
    public AjaxResult<Map<String, String>> help() {
        return AjaxResult.ok(Map.of("message", "请通过 HK 平台任务管理菜单使用 Job 服务"));
    }

    /**
     * 统一异常探活入口，避免旧模板错误页参与请求链路。
     *
     * @return 错误页替代信息
     */
    @GetMapping("/errorpage")
    @ApiWhitelist
    public AjaxResult<Map<String, String>> errorPage() {
        return AjaxResult.fail("请求处理失败");
    }
}
