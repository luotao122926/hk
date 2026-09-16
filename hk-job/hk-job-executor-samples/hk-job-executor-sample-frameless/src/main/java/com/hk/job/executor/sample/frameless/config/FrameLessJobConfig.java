package com.hk.job.executor.sample.frameless.config;

import com.hk.job.core.executor.impl.JobSimpleExecutor;
import com.hk.job.executor.sample.frameless.jobhandler.SampleJob;
import com.xxl.tool.core.PropTool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Properties;

/**
 * @author xuxueli 2018-10-31 19:05:43
 */
public class FrameLessJobConfig {
    private static final Logger logger = LoggerFactory.getLogger(FrameLessJobConfig.class);


    private static final FrameLessJobConfig instance = new FrameLessJobConfig();
    public static FrameLessJobConfig getInstance() {
        return instance;
    }


    private JobSimpleExecutor jobExecutor = null;

    /**
     * init
     */
    public void initJobExecutor() {

        // load executor prop
        Properties jobProp = PropTool.loadProp("hk-job-executor.properties");

        // init executor
        jobExecutor = new JobSimpleExecutor();
        jobExecutor.setAdminAddresses(jobProp.getProperty("xxl.job.admin.addresses"));
        jobExecutor.setTimeout(Integer.parseInt(jobProp.getProperty("xxl.job.admin.timeout")));
        jobExecutor.setEnabled(Boolean.parseBoolean(jobProp.getProperty("xxl.job.executor.enabled")));
        jobExecutor.setAppname(jobProp.getProperty("xxl.job.executor.appname"));
        jobExecutor.setAccessToken(jobProp.getProperty("xxl.job.executor.accessToken"));
        jobExecutor.setIp(jobProp.getProperty("xxl.job.executor.ip"));
        jobExecutor.setPort(Integer.parseInt(jobProp.getProperty("xxl.job.executor.port")));
        jobExecutor.setAddress(jobProp.getProperty("xxl.job.executor.address"));
        jobExecutor.setLogPath(jobProp.getProperty("xxl.job.executor.logpath"));
        jobExecutor.setLogRetentionDays(Integer.parseInt(jobProp.getProperty("xxl.job.executor.logretentiondays")));
        jobExecutor.setGlueEnabled(Boolean.parseBoolean(jobProp.getProperty("xxl.job.executor.glueenabled")));

        // registry job bean
        jobExecutor.setJobBeanList(List.of(new SampleJob()));

        // start executor
        try {
            jobExecutor.start();
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    /**
     * destroy
     */
    public void destroyJobExecutor() {
        if (jobExecutor != null) {
            jobExecutor.destroy();
        }
    }

}
