package com.hk.job.core.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Job 执行器配置属性。
 *
 * @author hk
 * @date 2026-09-17 00:00:00
 */
@ConfigurationProperties(prefix = "hk.job.executor")
public class JobExecutorProperties {

    /**
     * 调度中心地址。
     */
    private String adminAddresses;

    /**
     * 调度通信超时时间，单位为秒。
     */
    private int timeout = 3;

    /**
     * 是否启用执行器。
     */
    private boolean enabled;

    /**
     * 执行器应用名称。
     */
    private String appName;

    /**
     * 执行器访问令牌。
     */
    private String accessToken;

    /**
     * 执行器注册地址。
     */
    private String ip;

    /**
     * 执行器端口。
     */
    private int port = 9999;

    /**
     * 执行器完整访问地址。
     */
    private String address;

    /**
     * 任务日志路径。
     */
    private String logPath = "logs/hk-job/jobhandler";

    /**
     * 任务日志保留天数。
     */
    private int logRetentionDays = 30;

    /**
     * 任务扫描排除包。
     */
    private String excludedPackage = "org.springframework.,spring.";

    /**
     * 是否启用 GLUE 任务。
     */
    private boolean glueEnabled = true;

    public String getAdminAddresses() {
        return adminAddresses;
    }

    public void setAdminAddresses(String adminAddresses) {
        this.adminAddresses = adminAddresses;
    }

    public int getTimeout() {
        return timeout;
    }

    public void setTimeout(int timeout) {
        this.timeout = timeout;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getAppName() {
        return appName;
    }

    public void setAppName(String appName) {
        this.appName = appName;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getLogPath() {
        return logPath;
    }

    public void setLogPath(String logPath) {
        this.logPath = logPath;
    }

    public int getLogRetentionDays() {
        return logRetentionDays;
    }

    public void setLogRetentionDays(int logRetentionDays) {
        this.logRetentionDays = logRetentionDays;
    }

    public String getExcludedPackage() {
        return excludedPackage;
    }

    public void setExcludedPackage(String excludedPackage) {
        this.excludedPackage = excludedPackage;
    }

    public boolean isGlueEnabled() {
        return glueEnabled;
    }

    public void setGlueEnabled(boolean glueEnabled) {
        this.glueEnabled = glueEnabled;
    }
}
