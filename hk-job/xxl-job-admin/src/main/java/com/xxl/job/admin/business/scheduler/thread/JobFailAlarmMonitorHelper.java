package com.xxl.job.admin.business.scheduler.thread;

import com.hk.common.message.core.enums.MessageChannelType;
import com.hk.common.message.core.gateway.MessagePublisher;
import com.hk.common.message.core.model.MessageCommand;
import com.hk.common.message.core.model.MessageTarget;
import com.xxl.job.admin.business.model.XxlJobGroup;
import com.xxl.job.admin.business.model.XxlJobInfo;
import com.xxl.job.admin.business.model.XxlJobLog;
import com.xxl.job.admin.business.scheduler.config.XxlJobAdminBootstrap;
import com.xxl.job.admin.business.scheduler.trigger.TriggerTypeEnum;
import com.xxl.job.admin.framework.util.I18nUtil;
import com.xxl.job.core.context.XxlJobContext;
import com.xxl.tool.concurrent.CyclicThread;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.MessageFormat;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Job 失败监控与消息告警线程。
 *
 * @author hk
 * @date 2026-09-14 00:00:00
 */
public class JobFailAlarmMonitorHelper {
    /**
     * 日志记录器。
     */
    private static final Logger logger = LoggerFactory.getLogger(JobFailAlarmMonitorHelper.class);

    /**
     * 统一消息发布器。
     */
    private final MessagePublisher messagePublisher;

    /**
     * 监控线程。
     */
    private CyclicThread monitorThread;

    /**
     * 创建失败监控线程。
     *
     * @param messagePublisher 统一消息发布器
     */
    public JobFailAlarmMonitorHelper(MessagePublisher messagePublisher) {
        this.messagePublisher = messagePublisher;
    }

    /**
     * 启动失败监控线程。
     */
    public void start() {
        monitorThread = new CyclicThread("JobFailAlarmMonitorHelper#monitorThread", true, () -> {
            List<Long> failLogIds = XxlJobAdminBootstrap.getInstance().getXxlJobLogMapper().findFailJobLogIds(1000);
            if (failLogIds == null || failLogIds.isEmpty()) {
                return;
            }
            for (long failLogId : failLogIds) {
                int lockRet = XxlJobAdminBootstrap.getInstance().getXxlJobLogMapper()
                        .updateAlarmStatus(failLogId, 0, -1);
                if (lockRet < 1) {
                    continue;
                }
                XxlJobLog log = XxlJobAdminBootstrap.getInstance().getXxlJobLogMapper().load(failLogId);
                XxlJobInfo info = XxlJobAdminBootstrap.getInstance().getXxlJobInfoMapper().loadById(log.getJobId());
                if (log.getExecutorFailRetryCount() > 0) {
                    XxlJobAdminBootstrap.getInstance().getJobTriggerPoolHelper().trigger(
                            log.getJobId(), TriggerTypeEnum.RETRY, log.getExecutorFailRetryCount() - 1,
                            log.getExecutorShardingParam(), log.getExecutorParam(), null);
                    String retryMsg = "<br><br><span style=\"color:#00c0ef;\" > >>>>>>>>>>>"
                            + I18nUtil.getString("jobconf_trigger_type_retry")
                            + "<<<<<<<<<<< </span><br>";
                    log.setTriggerMsg(log.getTriggerMsg() + retryMsg);
                    XxlJobAdminBootstrap.getInstance().getXxlJobLogMapper().updateTriggerInfo(log);
                }
                int newAlarmStatus = info == null ? 1 : (sendAlarmMessage(info, log) ? 2 : 3);
                XxlJobAdminBootstrap.getInstance().getXxlJobLogMapper()
                        .updateAlarmStatus(failLogId, -1, newAlarmStatus);
            }
        }, 10 * 1000L, true);
        monitorThread.start();
    }

    /**
     * 停止失败监控线程。
     */
    public void stop() {
        monitorThread.stop();
    }

    /**
     * 通过统一消息模块发送任务失败告警。
     *
     * @param info 任务信息
     * @param log 任务日志
     * @return 是否全部发送成功
     */
    private boolean sendAlarmMessage(XxlJobInfo info, XxlJobLog log) {
        if (info.getAlarmEmail() == null || info.getAlarmEmail().trim().isEmpty()) {
            return true;
        }
        String alarmContent = "Alarm Job LogId=" + log.getId();
        if (log.getTriggerCode() != XxlJobContext.HANDLE_CODE_SUCCESS) {
            alarmContent += "<br>TriggerMsg=<br>" + log.getTriggerMsg();
        }
        if (log.getHandleCode() > 0 && log.getHandleCode() != XxlJobContext.HANDLE_CODE_SUCCESS) {
            alarmContent += "<br>HandleCode=" + log.getHandleMsg();
        }
        XxlJobGroup group = XxlJobAdminBootstrap.getInstance().getXxlJobGroupMapper()
                .load(info.getJobGroup());
        String title = I18nUtil.getString("jobconf_monitor");
        String content = MessageFormat.format(loadEmailJobAlarmTemplate(),
                group == null ? "null" : group.getName(), info.getId(), info.getName(), alarmContent);
        boolean success = true;
        Set<String> receivers = new HashSet<>(Arrays.asList(info.getAlarmEmail().split(",")));
        for (String email : receivers) {
            String receiver = email == null ? "" : email.trim();
            if (receiver.isEmpty()) {
                continue;
            }
            try {
                messagePublisher.publish(MessageCommand.builder()
                        .messageId("job-alarm:" + log.getId() + ":" + receiver)
                        .businessType("JOB_ALARM")
                        .topic("XXL-JOB执行失败告警")
                        .payload(Map.of("jobLogId", log.getId(), "receiver", receiver))
                        .title(title)
                        .content(content)
                        .receivers(List.of(receiver))
                        .targets(List.of(new MessageTarget(MessageChannelType.MAIL, "springMail", false)))
                        .build());
            } catch (Exception exception) {
                logger.error(">>>>>>>>>>> xxl-job, job fail alarm message send error, JobLogId:{}",
                        log.getId(), exception);
                success = false;
            }
        }
        return success;
    }

    /**
     * 加载邮件告警正文模板。
     *
     * @return 邮件正文模板
     */
    private String loadEmailJobAlarmTemplate() {
        return "<h5>" + I18nUtil.getString("jobconf_monitor_detail") + "：</span>"
                + "<table border=\"1\" cellpadding=\"3\" style=\"border-collapse:collapse; width:80%;\" >"
                + "<thead style=\"font-weight: bold;color: #ffffff;background-color: #ff8c00;\"><tr>"
                + "<td width=\"20%\">" + I18nUtil.getString("jobinfo_field_jobgroup") + "</td>"
                + "<td width=\"10%\">" + I18nUtil.getString("jobinfo_field_id") + "</td>"
                + "<td width=\"20%\">" + I18nUtil.getString("jobinfo_field_jobdesc") + "</td>"
                + "<td width=\"10%\">" + I18nUtil.getString("jobconf_monitor_alarm_title") + "</td>"
                + "<td width=\"40%\">" + I18nUtil.getString("jobconf_monitor_alarm_content") + "</td>"
                + "</tr></thead><tbody><tr><td>{0}</td><td>{1}</td><td>{2}</td>"
                + "<td>" + I18nUtil.getString("jobconf_monitor_alarm_type") + "</td><td>{3}</td>"
                + "</tr></tbody></table>";
    }
}
