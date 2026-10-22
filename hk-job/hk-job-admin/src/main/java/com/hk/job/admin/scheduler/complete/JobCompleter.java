package com.hk.job.admin.scheduler.complete;

import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.job.admin.domain.JobInfo;
import com.hk.job.admin.domain.JobLog;
import com.hk.job.admin.mapper.JobInfoMapper;
import com.hk.job.admin.mapper.JobLogMapper;
import com.hk.job.admin.scheduler.config.JobAdminBootstrap;
import com.hk.job.admin.scheduler.trigger.TriggerTypeEnum;
import com.hk.job.admin.util.I18nUtil;
import com.hk.job.core.context.JobContext;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.text.MessageFormat;

/**
 * hk-job job log complete
 *
 * @author xuxueli 2020-10-30 20:43:10
 */
@Component
public class JobCompleter {
    private static final Logger logger = LoggerFactory.getLogger(JobCompleter.class);


    @Resource
    private JobInfoMapper jobInfoMapper;
    @Resource
    private JobLogMapper jobLogMapper;


    /**
     * complate job (limit only once)
     */
    public int complete(JobLog jobLog) {

        // 1、process child-job
        processChildJob(jobLog);

        // text最大64kb 避免长度过长
        if (jobLog.getHandleMsg().length() > 15000) {
            jobLog.setHandleMsg(jobLog.getHandleMsg().substring(0, 15000));
        }

        // 2、fix_delay trigger next
        // on the way

        // 3、update job handle-info
        return jobLogMapper.updateHandleInfo(jobLog);
    }


    /**
     * do somethind to finish job
     */
    private void processChildJob(JobLog jobLog) {

        // 1、handle success, to trigger child job
        String triggerChildMsg = null;
        if (JobContext.HANDLE_CODE_SUCCESS == jobLog.getHandleCode()) {
            JobInfo jobInfo = jobInfoMapper.loadById(jobLog.getJobId());

            // process child job
            if (jobInfo != null && StringUtils.isNotBlank(jobInfo.getChildJobId())) {
                triggerChildMsg = "<br><br><span style=\"color:#00c0ef;\" > >>>>>>>>>>>" + I18nUtil.getString("jobconf_trigger_child_run") + "<<<<<<<<<<< </span><br>";
                String[] childJobIds = jobInfo.getChildJobId().split(",");
                for (int i = 0; i < childJobIds.length; i++) {

                    // process eath child
                    int childJobId = (StringUtils.isNotBlank(childJobIds[i]) && StringUtils.isNumeric(childJobIds[i]))
                            ? Integer.parseInt(childJobIds[i])
                            : -1;
                    if (childJobId > 0) {
                        // valid
                        if (childJobId == jobLog.getJobId()) {
                            logger.debug(">>>>>>>>>>> hk-job, JobCompleter-finishJob ignore childJobId,  childJobId {} is self.", childJobId);
                            continue;
                        }

                        // trigger child job
                        JobAdminBootstrap.getInstance().getJobTriggerPoolHelper().trigger(childJobId, TriggerTypeEnum.PARENT, -1, null, null, null);
                        AjaxResult<String> triggerChildResult = AjaxResult.ok();

                        // add msg
                        triggerChildMsg += MessageFormat.format(I18nUtil.getString("jobconf_callback_child_msg1"),
                                (i + 1),
                                childJobIds.length,
                                childJobIds[i],
                                (triggerChildResult.isSuccess() ? I18nUtil.getString("system_success") : I18nUtil.getString("system_fail")),
                                triggerChildResult.getMsg());
                    } else {
                        triggerChildMsg += MessageFormat.format(I18nUtil.getString("jobconf_callback_child_msg2"),
                                (i + 1),
                                childJobIds.length,
                                childJobIds[i]);
                    }
                }

            }
        }

        // 2、append trigger-child message
        if (StringUtils.isNotBlank(triggerChildMsg)) {
            jobLog.setHandleMsg(jobLog.getHandleMsg() + triggerChildMsg);
        }

    }

}
