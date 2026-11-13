package com.hk.job.admin.service.impl;

import com.hk.job.admin.mapper.JobGroupMapper;
import com.hk.job.admin.mapper.JobInfoMapper;
import com.hk.job.admin.mapper.JobLogGlueMapper;
import com.hk.job.admin.mapper.JobLogMapper;
import com.hk.job.admin.mapper.JobLogReportMapper;


import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.core.utils.DateUtils;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.job.admin.constant.TriggerStatus;
import com.hk.job.admin.convert.JobInfoConvert;
import com.hk.job.admin.domain.JobGroup;
import com.hk.job.admin.domain.JobInfo;
import com.hk.job.admin.domain.dto.JobInfoDTO;
import com.hk.job.admin.domain.dto.JobLogReportDTO;
import com.hk.job.admin.domain.vo.JobInfoVO;
import com.hk.job.admin.domain.vo.JobLogReportVO;
import com.hk.job.admin.mapper.*;
import com.hk.job.admin.scheduler.config.JobAdminBootstrap;
import com.hk.job.admin.scheduler.cron.CronExpression;
import com.hk.job.admin.scheduler.misfire.MisfireStrategyEnum;
import com.hk.job.admin.scheduler.route.ExecutorRouteStrategyEnum;
import com.hk.job.admin.scheduler.thread.JobScheduleHelper;
import com.hk.job.admin.scheduler.trigger.TriggerTypeEnum;
import com.hk.job.admin.scheduler.type.ScheduleTypeEnum;
import com.hk.job.admin.service.IJobService;
import com.hk.job.admin.util.I18nUtil;
import com.hk.job.core.constant.ExecutorBlockStrategyEnum;
import com.hk.job.core.glue.GlueTypeEnum;
import com.hk.job.core.util.JobJsonUtils;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import java.util.*;

/**
 * 调度任务业务服务实现。
 *
 * @author hk
 * @date 2026-09-14 00:00:00
 */
@Service
public class JobServiceImpl extends BaseServiceImpl<JobInfoMapper, JobInfo, JobInfoVO> implements IJobService {
    private static final Logger logger = LoggerFactory.getLogger(JobServiceImpl.class);
    @Resource
    public JobLogMapper jobLogMapper;
    @Resource
    private JobGroupMapper jobGroupMapper;
    @Resource
    private JobInfoMapper jobInfoMapper;
    @Resource
    private JobLogGlueMapper jobLogGlueMapper;

    @Resource
    private JobLogReportMapper jobLogReportMapper;

    @Resource
    private JobInfoConvert jobInfoConvert;

    @Override
    public TableDataInfo pageList(JobInfoDTO query) {

        // page list
        List<JobInfoVO> list = jobInfoMapper.pageList(query);
        int list_count = jobInfoMapper.pageListCount(query);

        // package result
        TableDataInfo tableDataInfo = new TableDataInfo(list, list_count);
        tableDataInfo.setCode(AjaxResult.SUCCESS);
        tableDataInfo.setMsg("查询成功");
        return tableDataInfo;
    }

    @Override
    public AjaxResult<String> add(JobInfoDTO request, String operator) {
        JobInfo jobInfo = jobInfoConvert.toEntity(request);

        // valid base
        if (StringUtils.isBlank(jobInfo.getName())) {
            return AjaxResult.fail((I18nUtil.getString("system_please_input") + I18nUtil.getString("jobinfo_field_jobdesc")));
        }
        if (StringUtils.isBlank(jobInfo.getAuthor())) {
            return AjaxResult.fail((I18nUtil.getString("system_please_input") + I18nUtil.getString("jobinfo_field_author")));
        }

        // valid group
        JobGroup group = jobGroupMapper.load(jobInfo.getJobGroup());
        if (group == null) {
            return AjaxResult.fail(I18nUtil.getString("system_please_choose") + I18nUtil.getString("jobinfo_field_jobgroup"));
        }

        // valid trigger
        ScheduleTypeEnum scheduleTypeEnum = ScheduleTypeEnum.match(jobInfo.getScheduleType(), null);
        if (scheduleTypeEnum == null) {
            return AjaxResult.fail((I18nUtil.getString("schedule_type") + I18nUtil.getString("system_invalid")));
        }
        if (scheduleTypeEnum == ScheduleTypeEnum.CRON) {
            if (jobInfo.getScheduleConf() == null || !CronExpression.isValidExpression(jobInfo.getScheduleConf())) {
                return AjaxResult.fail("Cron" + I18nUtil.getString("system_invalid"));
            }
        } else if (scheduleTypeEnum == ScheduleTypeEnum.FIX_RATE) {
            if (jobInfo.getScheduleConf() == null) {
                return AjaxResult.fail((I18nUtil.getString("schedule_type")));
            }
            try {
                int fixSecond = Integer.parseInt(jobInfo.getScheduleConf());
                if (fixSecond < 1) {
                    return AjaxResult.fail((I18nUtil.getString("schedule_type") + I18nUtil.getString("system_invalid")));
                }
            } catch (Exception e) {
                return AjaxResult.fail((I18nUtil.getString("schedule_type") + I18nUtil.getString("system_invalid")));
            }
        }

        // valid job
        if (GlueTypeEnum.match(jobInfo.getGlueType()) == null) {
            return AjaxResult.fail((I18nUtil.getString("jobinfo_field_gluetype") + I18nUtil.getString("system_invalid")));
        }
        if (GlueTypeEnum.BEAN == GlueTypeEnum.match(jobInfo.getGlueType()) && StringUtils.isBlank(jobInfo.getExecutorHandler())) {
            return AjaxResult.fail((I18nUtil.getString("system_please_input") + "JobHandler"));
        }
        // 》fix "\r" in shell
        if (GlueTypeEnum.GLUE_SHELL == GlueTypeEnum.match(jobInfo.getGlueType()) && jobInfo.getGlueSource() != null) {
            jobInfo.setGlueSource(jobInfo.getGlueSource().replaceAll("\r", ""));
        }

        // valid advanced
        if (ExecutorRouteStrategyEnum.match(jobInfo.getExecutorRouteStrategy(), null) == null) {
            return AjaxResult.fail((I18nUtil.getString("jobinfo_field_executorRouteStrategy") + I18nUtil.getString("system_invalid")));
        }
        if (MisfireStrategyEnum.match(jobInfo.getMisfireStrategy(), null) == null) {
            return AjaxResult.fail((I18nUtil.getString("misfire_strategy") + I18nUtil.getString("system_invalid")));
        }
        if (ExecutorBlockStrategyEnum.match(jobInfo.getExecutorBlockStrategy(), null) == null) {
            return AjaxResult.fail((I18nUtil.getString("jobinfo_field_executorBlockStrategy") + I18nUtil.getString("system_invalid")));
        }

        // 》ChildJobId valid
        if (StringUtils.isNotBlank(jobInfo.getChildJobId())) {
            String[] childJobIds = jobInfo.getChildJobId().split(",");
            for (String childJobIdItem : childJobIds) {
                if (StringUtils.isNotBlank(childJobIdItem) && StringUtils.isNumeric(childJobIdItem)) {
                    JobInfo childJobInfo = jobInfoMapper.loadById(Integer.parseInt(childJobIdItem));
                    if (childJobInfo == null) {
                        return AjaxResult.fail(
                                MessageFormat.format((I18nUtil.getString("jobinfo_field_childJobId") + "({0})" + I18nUtil.getString("system_not_found")), childJobIdItem));
                    }
                } else {
                    return AjaxResult.fail(
                            MessageFormat.format((I18nUtil.getString("jobinfo_field_childJobId") + "({0})" + I18nUtil.getString("system_invalid")), childJobIdItem));
                }
            }

            // join , avoid "xxx,,"
            StringBuilder temp = new StringBuilder();
            for (String item : childJobIds) {
                temp.append(item).append(",");
            }
            temp = new StringBuilder(temp.substring(0, temp.length() - 1));

            jobInfo.setChildJobId(temp.toString());
        }

        // add in db
        jobInfo.setCreateTime(new Date());
        jobInfo.setUpdateTime(new Date());
        jobInfo.setGlueUpdatetime(new Date());
        // remove the whitespace
        jobInfo.setExecutorHandler(jobInfo.getExecutorHandler().trim());


        jobInfoMapper.save(jobInfo);
        if (jobInfo.getId() == null || jobInfo.getId() < 1) {
            return AjaxResult.fail((I18nUtil.getString("system_opt_add") + I18nUtil.getString("jobinfo_job") + I18nUtil.getString("system_fail")));
        }

        // write operation log
        logger.info(">>>>>>>>>>> job operation log: operator = {}, type = {}, content = {}",
                operator, "jobinfo-save", JobJsonUtils.toJson(jobInfo));

        return AjaxResult.ok(String.valueOf(jobInfo.getId()));
    }

    @Override
    public AjaxResult<String> update(JobInfoDTO request, String operator) {
        JobInfo jobInfo = jobInfoConvert.toEntity(request);

        if (jobInfo.getId() == null || jobInfo.getId() < 1) {
            return AjaxResult.fail(I18nUtil.getString("jobinfo_field_id") + I18nUtil.getString("system_invalid"));
        }

        // valid base
        if (StringUtils.isBlank(jobInfo.getName())) {
            return AjaxResult.fail((I18nUtil.getString("system_please_input") + I18nUtil.getString("jobinfo_field_jobdesc")));
        }
        if (StringUtils.isBlank(jobInfo.getAuthor())) {
            return AjaxResult.fail((I18nUtil.getString("system_please_input") + I18nUtil.getString("jobinfo_field_author")));
        }

        // valid group
        if (jobInfo.getJobGroup() > 0) {
            JobGroup jobGroup = jobGroupMapper.load(jobInfo.getJobGroup());
            if (jobGroup == null) {
                return AjaxResult.fail((I18nUtil.getString("jobinfo_field_jobgroup") + I18nUtil.getString("system_invalid")));
            }
        }

        // valid trigger
        ScheduleTypeEnum scheduleTypeEnum = ScheduleTypeEnum.match(jobInfo.getScheduleType(), null);
        if (scheduleTypeEnum == null) {
            return AjaxResult.fail((I18nUtil.getString("schedule_type") + I18nUtil.getString("system_invalid")));
        }
        if (scheduleTypeEnum == ScheduleTypeEnum.CRON) {
            if (jobInfo.getScheduleConf() == null || !CronExpression.isValidExpression(jobInfo.getScheduleConf())) {
                return AjaxResult.fail("Cron" + I18nUtil.getString("system_invalid"));
            }
        } else if (scheduleTypeEnum == ScheduleTypeEnum.FIX_RATE) {
            if (jobInfo.getScheduleConf() == null) {
                return AjaxResult.fail((I18nUtil.getString("schedule_type") + I18nUtil.getString("system_invalid")));
            }
            try {
                int fixSecond = Integer.parseInt(jobInfo.getScheduleConf());
                if (fixSecond < 1) {
                    return AjaxResult.fail((I18nUtil.getString("schedule_type") + I18nUtil.getString("system_invalid")));
                }
            } catch (Exception e) {
                return AjaxResult.fail((I18nUtil.getString("schedule_type") + I18nUtil.getString("system_invalid")));
            }
        }

        // valid advanced
        if (ExecutorRouteStrategyEnum.match(jobInfo.getExecutorRouteStrategy(), null) == null) {
            return AjaxResult.fail((I18nUtil.getString("jobinfo_field_executorRouteStrategy") + I18nUtil.getString("system_invalid")));
        }
        if (MisfireStrategyEnum.match(jobInfo.getMisfireStrategy(), null) == null) {
            return AjaxResult.fail((I18nUtil.getString("misfire_strategy") + I18nUtil.getString("system_invalid")));
        }
        if (ExecutorBlockStrategyEnum.match(jobInfo.getExecutorBlockStrategy(), null) == null) {
            return AjaxResult.fail((I18nUtil.getString("jobinfo_field_executorBlockStrategy") + I18nUtil.getString("system_invalid")));
        }

        // 》ChildJobId valid
        if (StringUtils.isNotBlank(jobInfo.getChildJobId())) {
            String[] childJobIds = jobInfo.getChildJobId().split(",");
            for (String childJobIdItem : childJobIds) {
                if (StringUtils.isNotBlank(childJobIdItem) && StringUtils.isNumeric(childJobIdItem)) {
                    // parse child
                    int childJobId = Integer.parseInt(childJobIdItem);
                    if (childJobId == jobInfo.getId()) {
                        return AjaxResult.fail((I18nUtil.getString("jobinfo_field_childJobId") + "(" + childJobId + ")" + I18nUtil.getString("system_invalid")));
                    }

                    // valid child
                    JobInfo childJobInfo = jobInfoMapper.loadById(childJobId);
                    if (childJobInfo == null) {
                        return AjaxResult.fail(
                                MessageFormat.format((I18nUtil.getString("jobinfo_field_childJobId") + "({0})" + I18nUtil.getString("system_not_found")), childJobIdItem));
                    }
                } else {
                    return AjaxResult.fail(
                            MessageFormat.format((I18nUtil.getString("jobinfo_field_childJobId") + "({0})" + I18nUtil.getString("system_invalid")), childJobIdItem));
                }
            }

            // join , avoid "xxx,,"
            String temp = "";
            for (String item : childJobIds) {
                temp += item + ",";
            }
            temp = temp.substring(0, temp.length() - 1);

            jobInfo.setChildJobId(temp);
        }

        // stage job info
        JobInfo exists_jobInfo = jobInfoMapper.loadById(Math.toIntExact(jobInfo.getId()));
        if (exists_jobInfo == null) {
            return AjaxResult.fail((I18nUtil.getString("jobinfo_field_id") + I18nUtil.getString("system_not_found")));
        }

        // next trigger time (5s后生效，避开预读周期)
        long nextTriggerTime = exists_jobInfo.getTriggerNextTime();
        boolean scheduleDataNotChanged = jobInfo.getScheduleType().equals(exists_jobInfo.getScheduleType())
                && jobInfo.getScheduleConf().equals(exists_jobInfo.getScheduleConf());        // 触发配置如果不变，避免重复计算；
        if (exists_jobInfo.getTriggerStatus() == TriggerStatus.RUNNING.getValue() && !scheduleDataNotChanged) {
            try {
                // generate next trigger time
                Date nextValidTime = scheduleTypeEnum.getScheduleType().generateNextTriggerTime(jobInfo, new Date(System.currentTimeMillis() + JobScheduleHelper.PRE_READ_MS));
                if (nextValidTime == null) {
                    return AjaxResult.fail((I18nUtil.getString("schedule_type") + I18nUtil.getString("system_invalid")));
                }
                nextTriggerTime = nextValidTime.getTime();
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
                return AjaxResult.fail((I18nUtil.getString("schedule_type") + I18nUtil.getString("system_invalid")));
            }
        }

        if (jobInfo.getJobGroup() > 0) {
            exists_jobInfo.setJobGroup(jobInfo.getJobGroup());
        }
        exists_jobInfo.setName(jobInfo.getName());
        exists_jobInfo.setAuthor(jobInfo.getAuthor());
        exists_jobInfo.setAlarmEmail(jobInfo.getAlarmEmail());
        exists_jobInfo.setScheduleType(jobInfo.getScheduleType());
        exists_jobInfo.setScheduleConf(jobInfo.getScheduleConf());
        exists_jobInfo.setMisfireStrategy(jobInfo.getMisfireStrategy());
        exists_jobInfo.setExecutorRouteStrategy(jobInfo.getExecutorRouteStrategy());
        exists_jobInfo.setExecutorHandler(jobInfo.getExecutorHandler().trim());                // remove the whitespace
        exists_jobInfo.setExecutorParam(jobInfo.getExecutorParam());
        exists_jobInfo.setExecutorBlockStrategy(jobInfo.getExecutorBlockStrategy());
        exists_jobInfo.setExecutorTimeout(jobInfo.getExecutorTimeout());
        exists_jobInfo.setExecutorFailRetryCount(jobInfo.getExecutorFailRetryCount());
        exists_jobInfo.setChildJobId(jobInfo.getChildJobId());
        exists_jobInfo.setTriggerNextTime(nextTriggerTime);
        exists_jobInfo.setRemark(jobInfo.getRemark());

        exists_jobInfo.setUpdateTime(new Date());
        jobInfoMapper.update(exists_jobInfo);

        // write operation log
        logger.info(">>>>>>>>>>> job operation log: operator = {}, type = {}, content = {}",
                operator, "jobinfo-update", JobJsonUtils.toJson(exists_jobInfo));

        return AjaxResult.ok();
    }

    @Override
    public AjaxResult<String> remove(int id, String operator) {
        // valid job
        JobInfo jobInfo = jobInfoMapper.loadById(id);
        if (jobInfo == null) {
            return AjaxResult.ok();
        }

        jobInfoMapper.delete(id);
        jobLogMapper.delete(id);
        jobLogGlueMapper.deleteByJobId(id);

        // write operation log
        logger.info(">>>>>>>>>>> job operation log: operator = {}, type = {}, content = {}",
                operator, "jobinfo-remove", JobJsonUtils.toJson(jobInfo));

        return AjaxResult.ok();
    }

    @Override
    public AjaxResult<String> start(int id, String operator) {
        // load and valid
        JobInfo jobInfo = jobInfoMapper.loadById(id);
        if (jobInfo == null) {
            return AjaxResult.fail(I18nUtil.getString("jobinfo_glue_jobid_invalid"));
        }

        // valid ScheduleType: can not be none
        ScheduleTypeEnum scheduleTypeEnum = ScheduleTypeEnum.match(jobInfo.getScheduleType(), ScheduleTypeEnum.NONE);
        if (ScheduleTypeEnum.NONE == scheduleTypeEnum) {
            return AjaxResult.fail(I18nUtil.getString("schedule_type_none_limit_start"));
        }

        // next trigger time (5s后生效，避开预读周期)
        long nextTriggerTime = 0;
        try {
            // generate next trigger time
            Date nextValidTime = scheduleTypeEnum.getScheduleType().generateNextTriggerTime(jobInfo, new Date(System.currentTimeMillis() + JobScheduleHelper.PRE_READ_MS));

            if (nextValidTime == null) {
                return AjaxResult.fail((I18nUtil.getString("schedule_type") + I18nUtil.getString("system_invalid")));
            }
            nextTriggerTime = nextValidTime.getTime();
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            return AjaxResult.fail((I18nUtil.getString("schedule_type") + I18nUtil.getString("system_invalid")));
        }

        jobInfo.setTriggerStatus(TriggerStatus.RUNNING.getValue());
        jobInfo.setTriggerLastTime(0);
        jobInfo.setTriggerNextTime(nextTriggerTime);

        jobInfo.setUpdateTime(new Date());
        jobInfoMapper.update(jobInfo);

        // write operation log
        logger.info(">>>>>>>>>>> job operation log: operator = {}, type = {}, content = {}",
                operator, "jobinfo-start", id);

        return AjaxResult.ok();
    }

    @Override
    public AjaxResult<String> stop(int id, String operator) {
        // load and valid
        JobInfo jobInfo = jobInfoMapper.loadById(id);
        if (jobInfo == null) {
            return AjaxResult.fail(I18nUtil.getString("jobinfo_glue_jobid_invalid"));
        }

        // stop
        jobInfo.setTriggerStatus(TriggerStatus.STOPPED.getValue());
        jobInfo.setTriggerLastTime(0);
        jobInfo.setTriggerNextTime(0);

        jobInfo.setUpdateTime(new Date());
        jobInfoMapper.update(jobInfo);

        // write operation log
        logger.info(">>>>>>>>>>> job operation log: operator = {}, type = {}, content = {}",
                operator, "jobinfo-stop", id);

        return AjaxResult.ok();
    }

    @Override
    public AjaxResult<String> trigger(String operator, int jobId, String executorParam, String addressList) {
        // valid job
        JobInfo jobInfo = jobInfoMapper.loadById(jobId);
        if (jobInfo == null) {
            return AjaxResult.fail(I18nUtil.getString("jobinfo_glue_jobid_invalid"));
        }

        // force cover job param
        if (executorParam == null) {
            executorParam = "";
        }

        JobAdminBootstrap.getInstance().getJobTriggerPoolHelper().trigger(jobId, TriggerTypeEnum.MANUAL, -1, null, executorParam, addressList);

        // write operation log
        logger.info(">>>>>>>>>>> job operation log: operator = {}, type = {}, content = {}",
                operator, "jobinfo-trigger", jobId);

        return AjaxResult.ok();
    }

    @Override
    public Map<String, Object> dashboardInfo() {

        int jobInfoCount = jobInfoMapper.findAllCount();
        int jobLogCount = 0;
        int jobLogSuccessCount = 0;
        JobLogReportVO jobLogReport = jobLogReportMapper.queryLogReportTotal();
        if (jobLogReport != null) {
            jobLogCount = jobLogReport.getRunningCount() + jobLogReport.getSucCount() + jobLogReport.getFailCount();
            jobLogSuccessCount = jobLogReport.getSucCount();
        }

        // executor count
        Set<String> executorAddressSet = new HashSet<>();
        List<JobGroup> groupList = jobGroupMapper.findAll();

        if (groupList != null && !groupList.isEmpty()) {
            for (JobGroup group : groupList) {
                if (group.getRegistryList() != null && !group.getRegistryList().isEmpty()) {
                    executorAddressSet.addAll(group.getRegistryList());
                }
            }
        }

        int executorCount = executorAddressSet.size();

        Map<String, Object> dashboardMap = new HashMap<>();
        dashboardMap.put("jobInfoCount", jobInfoCount);
        dashboardMap.put("jobLogCount", jobLogCount);
        dashboardMap.put("jobLogSuccessCount", jobLogSuccessCount);
        dashboardMap.put("executorCount", executorCount);
        return dashboardMap;
    }

    @Override
    public AjaxResult<Map<String, Object>> chartInfo(Date startDate, Date endDate) {

        // process
        List<String> triggerDayList = new ArrayList<>();
        List<Integer> triggerDayCountRunningList = new ArrayList<>();
        List<Integer> triggerDayCountSucList = new ArrayList<>();
        List<Integer> triggerDayCountFailList = new ArrayList<>();
        int triggerCountRunningTotal = 0;
        int triggerCountSucTotal = 0;
        int triggerCountFailTotal = 0;

        JobLogReportDTO query = new JobLogReportDTO();
        query.setTriggerDayFrom(startDate);
        query.setTriggerDayTo(endDate);
        List<JobLogReportVO> logReportList = jobLogReportMapper.queryLogReport(query);

        if (logReportList != null && !logReportList.isEmpty()) {
            for (JobLogReportVO item : logReportList) {
                String day = DateUtils.formatDate(item.getTriggerDay());
                int triggerDayCountRunning = item.getRunningCount();
                int triggerDayCountSuc = item.getSucCount();
                int triggerDayCountFail = item.getFailCount();

                triggerDayList.add(day);
                triggerDayCountRunningList.add(triggerDayCountRunning);
                triggerDayCountSucList.add(triggerDayCountSuc);
                triggerDayCountFailList.add(triggerDayCountFail);

                triggerCountRunningTotal += triggerDayCountRunning;
                triggerCountSucTotal += triggerDayCountSuc;
                triggerCountFailTotal += triggerDayCountFail;
            }
        } else {
            for (int i = -6; i <= 0; i++) {
                triggerDayList.add(DateUtils.formatDate(DateUtils.addDays(new Date(), i)));
                triggerDayCountRunningList.add(0);
                triggerDayCountSucList.add(0);
                triggerDayCountFailList.add(0);
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("triggerDayList", triggerDayList);
        result.put("triggerDayCountRunningList", triggerDayCountRunningList);
        result.put("triggerDayCountSucList", triggerDayCountSucList);
        result.put("triggerDayCountFailList", triggerDayCountFailList);

        result.put("triggerCountRunningTotal", triggerCountRunningTotal);
        result.put("triggerCountSucTotal", triggerCountSucTotal);
        result.put("triggerCountFailTotal", triggerCountFailTotal);

        return AjaxResult.ok(result);
    }


}
