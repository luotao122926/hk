package com.hk.job.admin.controller;

import com.hk.common.core.utils.DateUtils;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.job.admin.convert.JobInfoConvert;
import com.hk.job.admin.domain.JobGroup;
import com.hk.job.admin.domain.JobInfo;
import com.hk.job.admin.domain.JobLog;
import com.hk.job.admin.domain.dto.JobLogDTO;
import com.hk.job.admin.domain.vo.JobLogVO;
import com.hk.job.admin.mapper.JobGroupMapper;
import com.hk.job.admin.mapper.JobInfoMapper;
import com.hk.job.admin.mapper.JobLogMapper;
import com.hk.job.admin.scheduler.config.JobAdminBootstrap;
import com.hk.job.admin.scheduler.exception.JobException;
import com.hk.job.admin.util.I18nUtil;
import com.hk.job.core.context.JobContext;
import com.hk.job.core.openapi.executor.ExecutorBiz;
import com.hk.job.core.openapi.executor.dto.KillRequest;
import com.hk.job.core.openapi.executor.dto.LogData;
import com.hk.job.core.openapi.executor.dto.LogRequest;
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
import org.springframework.web.util.HtmlUtils;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 任务日志管理控制器。
 *
 * @author hk
 * @date 2026-09-14 00:00:00
 */
@RestController
@RequestMapping("/joblog")
public class JobLogController extends BaseController {
    private static final Logger logger = LoggerFactory.getLogger(JobLogController.class);
    @Resource
    public JobInfoMapper jobInfoMapper;
    @Resource
    public JobLogMapper jobLogMapper;
    @Resource
    private JobGroupMapper jobGroupMapper;
    @Resource
    private JobInfoConvert jobInfoConvert;

    @RequestMapping
    public AjaxResult<Map<String, Object>> index(HttpServletRequest request,
                                                 Model model,
                                                 @RequestParam(value = "jobGroup", required = false, defaultValue = "0") Integer jobGroup,
                                                 @RequestParam(value = "jobId", required = false, defaultValue = "0") Integer jobId) {

        // 1、init JobGroupList
        // find all jobGroup
        List<JobGroup> jobGroupListTotal = jobGroupMapper.findAll();

        // 页面按钮负责控制用户可见操作，后端仅返回任务数据。
        List<JobGroup> jobGroupList = jobGroupListTotal;
        if (StringUtils.isEmpty(jobGroupList)) {
            throw new JobException(I18nUtil.getString("jobgroup_empty"));
        }
        List<Integer> jobGroupIds = jobGroupList.stream().map(row -> Math.toIntExact(row.getId())).toList();

        // 2、check jobId
        if (jobId > 0) {
            // valid jobId
            JobInfo jobInfo = jobInfoMapper.loadById(jobId);
            if (jobInfo == null) {
                throw new RuntimeException(I18nUtil.getString("jobinfo_field_id") + I18nUtil.getString("system_invalid"));
            }
            // valid jobGroup
            jobGroup = jobInfo.getJobGroup();
        }

        // 3、init jobGroup, default first 1
        if (!jobGroupIds.contains(jobGroup)) {
            jobGroup = Math.toIntExact(jobGroupList.get(0).getId());
        }

        // 4、init jobInfoList
        List<JobInfo> jobInfoList = jobInfoMapper.getJobsByGroup(jobGroup);
        List<Integer> jobIds = jobInfoList.stream().map(row -> Math.toIntExact(row.getId())).toList();

        // 5、init JobId, default 0
        if (!jobIds.contains(jobId)) {
            jobId = 0;
        }

        // write
        model.addAttribute("JobGroupList", jobGroupList);
        model.addAttribute("jobInfoList", jobInfoList);
        model.addAttribute("jobGroup", jobGroup);
        model.addAttribute("jobId", jobId);

        return AjaxResult.ok(Map.of("frontend", "/hk/job/", "page", "job-logs"));
    }

    @PostMapping({"/pageList", "/list"})
    @ResponseBody
    public TableDataInfo pageList(@RequestBody JobLogDTO query) {

        // parse param
        Date triggerTimeStart = null;
        Date triggerTimeEnd = null;
        if (StringUtils.isNotBlank(query.getFilterTime())) {
            String[] temp = query.getFilterTime().split(" - ");
            if (temp.length == 2) {
                triggerTimeStart = DateUtils.parseDateTime(temp[0]);
                triggerTimeEnd = DateUtils.parseDateTime(temp[1]);
            }
        }

        // page query
        query.setTriggerTimeStart(triggerTimeStart);
        query.setTriggerTimeEnd(triggerTimeEnd);
        List<JobLogVO> list = jobLogMapper.pageList(query);
        int list_count = jobLogMapper.pageListCount(query);

        // package result
        TableDataInfo tableDataInfo = new TableDataInfo(list, list_count);
        tableDataInfo.setCode(AjaxResult.SUCCESS);
        tableDataInfo.setMsg("查询成功");
        return tableDataInfo;
    }

    /**
     * 过滤日志内容中的危险 HTML 标签，同时保留受信任的换行和粗体标签。
     *
     * @param originData 原始日志内容
     * @return 转义后的日志内容
     */
    private String filter(String originData) {

        // exclude tag
        Map<String, String> excludeTagMap = new HashMap<>();
        excludeTagMap.put("<br>", "###TAG_BR###");
        excludeTagMap.put("<b>", "###TAG_BOLD###");
        excludeTagMap.put("</b>", "###TAG_BOLD_END###");

        // replace
        for (String key : excludeTagMap.keySet()) {
            String value = excludeTagMap.get(key);
            originData = originData.replaceAll(key, value);
        }

        // htmlEscape
        originData = HtmlUtils.htmlEscape(originData, "UTF-8");

        // replace back
        for (String key : excludeTagMap.keySet()) {
            String value = excludeTagMap.get(key);
            originData = originData.replaceAll(value, key);
        }

        return originData;
    }

    @RequestMapping("/logKill")
    @ResponseBody
    public AjaxResult<String> logKill(HttpServletRequest request, @RequestParam("id") long id) {
        // base check
        JobLog log = jobLogMapper.load(id);
        JobInfo jobInfo = jobInfoMapper.loadById(log.getJobId());
        if (jobInfo == null) {
            return AjaxResult.fail(I18nUtil.getString("jobinfo_glue_jobid_invalid"));
        }
        if (JobContext.HANDLE_CODE_SUCCESS != log.getTriggerCode()) {
            return AjaxResult.fail(I18nUtil.getString("joblog_kill_log_limit"));
        }

        // load group
        JobGroup jobGroup = JobAdminBootstrap.getInstance().getJobGroupMapper().load(log.getJobGroup());

        // request of kill
        AjaxResult<String> runResult = null;
        try {
            ExecutorBiz executorBiz = JobAdminBootstrap.getExecutorBiz(log.getExecutorAddress(), jobGroup);
            runResult = executorBiz.kill(new KillRequest(Math.toIntExact(jobInfo.getId())));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            runResult = AjaxResult.fail(e.getMessage());
        }

        if (JobContext.HANDLE_CODE_SUCCESS == runResult.getCode()) {
            log.setHandleCode(JobContext.HANDLE_CODE_FAIL);
            log.setHandleMsg(I18nUtil.getString("joblog_kill_log_byman") + ":" + (runResult.getMsg() != null ? runResult.getMsg() : ""));
            log.setHandleTime(new Date());
            JobAdminBootstrap.getInstance().getJobCompleter().complete(log);
            return AjaxResult.ok(runResult.getMsg());
        } else {
            return AjaxResult.fail(runResult.getMsg());
        }
    }

    @RequestMapping("/clearLog")
    @ResponseBody
    public AjaxResult<String> clearLog(HttpServletRequest request,
                                       @RequestParam("jobGroup") int jobGroup,
                                       @RequestParam("jobId") int jobId,
                                       @RequestParam("type") int type) {
        // opt
        Date clearBeforeTime = null;
        int clearBeforeNum = 0;
        if (type == 1) {
            clearBeforeTime = DateUtils.addMonths(new Date(), -1);    // 清理一个月之前日志数据
        } else if (type == 2) {
            clearBeforeTime = DateUtils.addMonths(new Date(), -3);    // 清理三个月之前日志数据
        } else if (type == 3) {
            clearBeforeTime = DateUtils.addMonths(new Date(), -6);    // 清理六个月之前日志数据
        } else if (type == 4) {
            clearBeforeTime = DateUtils.addYears(new Date(), -1);    // 清理一年之前日志数据
        } else if (type == 5) {
            clearBeforeNum = 1000;        // 清理一千条以前日志数据
        } else if (type == 6) {
            clearBeforeNum = 10000;        // 清理一万条以前日志数据
        } else if (type == 7) {
            clearBeforeNum = 30000;        // 清理三万条以前日志数据
        } else if (type == 8) {
            clearBeforeNum = 100000;    // 清理十万条以前日志数据
        } else if (type == 9) {
            clearBeforeNum = 0;            // 清理所有日志数据
        } else {
            return AjaxResult.fail(I18nUtil.getString("joblog_clean_type_invalid"));
        }

        List<Long> logIds = null;
        do {
            logIds = jobLogMapper.findClearLogIds(jobGroup, jobId, clearBeforeTime, clearBeforeNum, 1000);
            if (logIds != null && !logIds.isEmpty()) {
                jobLogMapper.clearLog(logIds);
            }
        } while (logIds != null && !logIds.isEmpty());

        return AjaxResult.ok();
    }

    @RequestMapping("/logDetailPage")
    public AjaxResult<Map<String, Object>> logDetailPage(HttpServletRequest request, @RequestParam("id") long id, Model model) {

        // base check
        JobLog jobLog = jobLogMapper.load(id);
        if (jobLog == null) {
            throw new RuntimeException(I18nUtil.getString("joblog_logid_invalid"));
        }

        // load jobInfo
        JobInfo jobInfo = jobInfoMapper.loadById(jobLog.getJobId());

        // data
        model.addAttribute("triggerCode", jobLog.getTriggerCode());
        model.addAttribute("handleCode", jobLog.getHandleCode());
        model.addAttribute("logId", jobLog.getId());
        model.addAttribute("jobInfo", jobInfo);
        return AjaxResult.ok(Map.of("logId", jobLog.getId(), "jobId", jobLog.getJobId(), "jobInfo", jobInfo == null ? Map.of() : jobInfoConvert.toVo(jobInfo)));
    }

    @RequestMapping("/logDetailCat")
    @ResponseBody
    public AjaxResult<LogData> logDetailCat(HttpServletRequest request,
                                            @RequestParam("logId") long logId,
                                            @RequestParam("fromLineNum") int fromLineNum) {
        try {
            // valid
            JobLog jobLog = jobLogMapper.load(logId);
            if (jobLog == null) {
                return AjaxResult.fail(I18nUtil.getString("joblog_logid_invalid"));
            }

            // load group
            JobGroup jobGroup = JobAdminBootstrap.getInstance().getJobGroupMapper().load(jobLog.getJobGroup());

            // log cat
            ExecutorBiz executorBiz = JobAdminBootstrap.getExecutorBiz(jobLog.getExecutorAddress(), jobGroup);
            AjaxResult<LogData> logResult = executorBiz.log(new LogRequest(logId, jobLog.getTriggerTime().getTime(), fromLineNum));

            // is end
            if (logResult.getData() != null && logResult.getData().getFromLineNum() > logResult.getData().getToLineNum()) {
                if (jobLog.getHandleCode() > 0) {
                    logResult.getData().setEnd(true);
                }
            }

            // fix xss
            if (logResult.getData() != null && StringUtils.isNotBlank(logResult.getData().getLogContent())) {
                String newLogContent = filter(logResult.getData().getLogContent());
                logResult.getData().setLogContent(newLogContent);
            }

            if (logResult.getCode() == JobContext.HANDLE_CODE_SUCCESS) {
                return AjaxResult.ok(logResult.getData(), logResult.getMsg());
            }
            return AjaxResult.fail(logResult.getMsg());
        } catch (Exception e) {
            logger.error("logId({}) logDetailCat error: {}", logId, e.getMessage(), e);
            return AjaxResult.fail(e.getMessage());
        }
    }

}
