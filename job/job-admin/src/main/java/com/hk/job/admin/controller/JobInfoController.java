package com.hk.job.admin.controller;

import com.hk.common.core.utils.DateUtils;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.security.auth.utils.SecurityUtils;
import com.hk.job.admin.convert.JobInfoConvert;
import com.hk.job.admin.domain.JobGroup;
import com.hk.job.admin.domain.JobInfo;
import com.hk.job.admin.domain.dto.JobInfoDTO;
import com.hk.job.admin.mapper.JobGroupMapper;
import com.hk.job.admin.scheduler.exception.JobException;
import com.hk.job.admin.scheduler.misfire.MisfireStrategyEnum;
import com.hk.job.admin.scheduler.route.ExecutorRouteStrategyEnum;
import com.hk.job.admin.scheduler.type.ScheduleTypeEnum;
import com.hk.job.admin.service.IJobService;
import com.hk.job.admin.util.I18nUtil;
import com.hk.job.core.constant.ExecutorBlockStrategyEnum;
import com.hk.job.core.glue.GlueTypeEnum;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 任务信息管理控制器。
 *
 * @author hk
 * @date 2026-09-14 00:00:00
 */
@RestController
@RequestMapping("/jobinfo")
public class JobInfoController extends BaseController {
    private static Logger logger = LoggerFactory.getLogger(JobInfoController.class);

    @Resource
    private JobGroupMapper jobGroupMapper;
    @Resource
    private IJobService jobService;
    @Resource
    private JobInfoConvert jobInfoConvert;

    @RequestMapping
    public AjaxResult<Map<String, Object>> index(HttpServletRequest request, Model model, @RequestParam(value = "jobGroup", required = false, defaultValue = "-1") int jobGroup) {

        // 枚举-字典
        model.addAttribute("ExecutorRouteStrategyEnum", ExecutorRouteStrategyEnum.values());        // 路由策略-列表
        model.addAttribute("GlueTypeEnum", GlueTypeEnum.values());                                // Glue类型-字典
        model.addAttribute("ExecutorBlockStrategyEnum", ExecutorBlockStrategyEnum.values());        // 阻塞处理策略-字典
        model.addAttribute("ScheduleTypeEnum", ScheduleTypeEnum.values());                        // 调度类型
        model.addAttribute("MisfireStrategyEnum", MisfireStrategyEnum.values());                    // 调度过期策略

        // 执行器列表
        List<JobGroup> jobGroupListTotal = jobGroupMapper.findAll();

        // filter group
        List<JobGroup> jobGroupList = jobGroupListTotal;
        if (StringUtils.isEmpty(jobGroupList)) {
            throw new JobException(I18nUtil.getString("jobgroup_empty"));
        }

        // parse jobGroup
        if (!(StringUtils.isNotEmpty(jobGroupList)
                && jobGroupList.stream().map(JobGroup::getId).toList().contains(jobGroup))) {
            jobGroup = -1;
        }

        model.addAttribute("JobGroupList", jobGroupList);
        model.addAttribute("jobGroup", jobGroup);

        return AjaxResult.ok(Map.of("frontend", "/hk/job/", "page", "jobs"));
    }

    @PostMapping({"/pageList", "/list"})
    @ResponseBody
    public TableDataInfo pageList(@RequestBody JobInfoDTO query) {

        // page
        return jobService.pageList(query);
    }

    @PostMapping("/insert")
    @ResponseBody
    public AjaxResult<String> add(@RequestBody JobInfoDTO request) {
        // opt
        return jobService.add(request, SecurityUtils.getUsername());
    }

    @PostMapping("/update")
    @ResponseBody
    public AjaxResult<String> update(@RequestBody JobInfoDTO request) {
        // opt
        return jobService.update(request, SecurityUtils.getUsername());
    }

    @RequestMapping("/delete")
    @ResponseBody
    public AjaxResult<String> delete(HttpServletRequest request, @RequestParam("ids[]") List<Integer> ids) {

        // valid
        if (StringUtils.isEmpty(ids) || ids.size() != 1) {
            return AjaxResult.fail(I18nUtil.getString("system_please_choose") + I18nUtil.getString("system_one") + I18nUtil.getString("system_data"));
        }

        // invoke
        return jobService.remove(ids.get(0), SecurityUtils.getUsername());
    }

    @RequestMapping("/stop")
    @ResponseBody
    public AjaxResult<String> pause(HttpServletRequest request, @RequestParam("ids[]") List<Integer> ids) {

        // valid
        if (StringUtils.isEmpty(ids) || ids.size() != 1) {
            return AjaxResult.fail(I18nUtil.getString("system_please_choose") + I18nUtil.getString("system_one") + I18nUtil.getString("system_data"));
        }

        // invoke
        return jobService.stop(ids.get(0), SecurityUtils.getUsername());
    }

    @RequestMapping("/start")
    @ResponseBody
    public AjaxResult<String> start(HttpServletRequest request, @RequestParam("ids[]") List<Integer> ids) {

        // valid
        if (StringUtils.isEmpty(ids) || ids.size() != 1) {
            return AjaxResult.fail(I18nUtil.getString("system_please_choose") + I18nUtil.getString("system_one") + I18nUtil.getString("system_data"));
        }

        // invoke
        return jobService.start(ids.get(0), SecurityUtils.getUsername());
    }

    @RequestMapping("/trigger")
    @ResponseBody
    public AjaxResult<String> triggerJob(HttpServletRequest request,
                                         @RequestParam("id") int id,
                                         @RequestParam("executorParam") String executorParam,
                                         @RequestParam("addressList") String addressList) {
        return jobService.trigger(SecurityUtils.getUsername(), id, executorParam, addressList);
    }

    @RequestMapping("/nextTriggerTime")
    @ResponseBody
    public AjaxResult<List<String>> nextTriggerTime(@RequestParam("scheduleType") String scheduleType,
                                                    @RequestParam("scheduleConf") String scheduleConf) {

        // valid
        if (StringUtils.isBlank(scheduleType) || StringUtils.isBlank(scheduleConf)) {
            return AjaxResult.ok(new ArrayList<>());
        }

        // param
        JobInfoDTO query = new JobInfoDTO();
        query.setScheduleType(scheduleType);
        query.setScheduleConf(scheduleConf);
        JobInfo paramJobInfo = jobInfoConvert.toEntity(query);

        // generate
        List<String> result = new ArrayList<>();
        try {
            Date lastTime = new Date();
            for (int i = 0; i < 5; i++) {

                // generate next trigger time
                ScheduleTypeEnum scheduleTypeEnum = ScheduleTypeEnum.match(paramJobInfo.getScheduleType(), ScheduleTypeEnum.NONE);
                lastTime = scheduleTypeEnum.getScheduleType().generateNextTriggerTime(paramJobInfo, lastTime);

                // collect data
                if (lastTime != null) {
                    result.add(DateUtils.formatDateTime(lastTime));
                } else {
                    break;
                }
            }
        } catch (Exception e) {
            logger.error(">>>>>>>>>>> nextTriggerTime error. scheduleType = {}, scheduleConf= {}, error:{} ", scheduleType, scheduleConf, e.getMessage());
            return AjaxResult.fail((I18nUtil.getString("schedule_type") + I18nUtil.getString("system_invalid")) + e.getMessage());
        }
        return AjaxResult.ok(result);

    }

}
