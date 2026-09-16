package com.hk.job.admin.model.dto;

import com.hk.job.admin.model.JobLog;
import com.xxl.tool.core.DateTool;

public class JobLogDTO {

    private long id;

    // job info
    private int jobGroup;
    private int jobId;

    // execute info
    private String executorAddress;
    private String executorHandler;
    private String executorParam;
    private String executorShardingParam;
    private int executorFailRetryCount;

    // trigger info
    private String triggerTime;
    private int triggerCode;
    private String triggerMsg;

    // handle info
    private String handleTime;
    private int handleCode;
    private String handleMsg;

    // alarm info
    private int alarmStatus;

    public JobLogDTO(JobLog jobLog) {
        this.id = jobLog.getId();
        this.jobGroup = jobLog.getJobGroup();
        this.jobId = jobLog.getJobId();
        this.executorAddress = jobLog.getExecutorAddress();
        this.executorHandler = jobLog.getExecutorHandler();
        this.executorParam = jobLog.getExecutorParam();
        this.executorShardingParam = jobLog.getExecutorShardingParam();
        this.executorFailRetryCount = jobLog.getExecutorFailRetryCount();
        this.triggerTime = jobLog.getTriggerTime() != null ? DateTool.formatDateTime(jobLog.getTriggerTime()) : null;
        this.triggerCode = jobLog.getTriggerCode();
        this.triggerMsg = jobLog.getTriggerMsg();
        this.handleTime = jobLog.getHandleTime() != null ? DateTool.formatDateTime(jobLog.getHandleTime()) : null;
        this.handleCode = jobLog.getHandleCode();
        this.handleMsg = jobLog.getHandleMsg();
        this.alarmStatus = jobLog.getAlarmStatus();
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public int getJobGroup() {
        return jobGroup;
    }

    public void setJobGroup(int jobGroup) {
        this.jobGroup = jobGroup;
    }

    public int getJobId() {
        return jobId;
    }

    public void setJobId(int jobId) {
        this.jobId = jobId;
    }

    public String getExecutorAddress() {
        return executorAddress;
    }

    public void setExecutorAddress(String executorAddress) {
        this.executorAddress = executorAddress;
    }

    public String getExecutorHandler() {
        return executorHandler;
    }

    public void setExecutorHandler(String executorHandler) {
        this.executorHandler = executorHandler;
    }

    public String getExecutorParam() {
        return executorParam;
    }

    public void setExecutorParam(String executorParam) {
        this.executorParam = executorParam;
    }

    public String getExecutorShardingParam() {
        return executorShardingParam;
    }

    public void setExecutorShardingParam(String executorShardingParam) {
        this.executorShardingParam = executorShardingParam;
    }

    public int getExecutorFailRetryCount() {
        return executorFailRetryCount;
    }

    public void setExecutorFailRetryCount(int executorFailRetryCount) {
        this.executorFailRetryCount = executorFailRetryCount;
    }

    public String getTriggerTime() {
        return triggerTime;
    }

    public void setTriggerTime(String triggerTime) {
        this.triggerTime = triggerTime;
    }

    public int getTriggerCode() {
        return triggerCode;
    }

    public void setTriggerCode(int triggerCode) {
        this.triggerCode = triggerCode;
    }

    public String getTriggerMsg() {
        return triggerMsg;
    }

    public void setTriggerMsg(String triggerMsg) {
        this.triggerMsg = triggerMsg;
    }

    public String getHandleTime() {
        return handleTime;
    }

    public void setHandleTime(String handleTime) {
        this.handleTime = handleTime;
    }

    public int getHandleCode() {
        return handleCode;
    }

    public void setHandleCode(int handleCode) {
        this.handleCode = handleCode;
    }

    public String getHandleMsg() {
        return handleMsg;
    }

    public void setHandleMsg(String handleMsg) {
        this.handleMsg = handleMsg;
    }

    public int getAlarmStatus() {
        return alarmStatus;
    }

    public void setAlarmStatus(int alarmStatus) {
        this.alarmStatus = alarmStatus;
    }

}
