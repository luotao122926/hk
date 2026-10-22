package com.hk.job.core.executor;

import com.hk.common.core.utils.StringUtils;
import com.hk.job.core.constant.Const;
import com.hk.job.core.handler.IJobHandler;
import com.hk.job.core.handler.annotation.Job;
import com.hk.job.core.handler.impl.MethodJobHandler;
import com.hk.job.core.log.JobFileAppender;
import com.hk.job.core.openapi.admin.AdminBiz;
import com.hk.job.core.server.EmbedServer;
import com.hk.job.core.thread.ExecutorRegistryThreadHelper;
import com.hk.job.core.thread.JobLogFileCleanThreadHelper;
import com.hk.job.core.thread.JobThread;
import com.hk.job.core.thread.TriggerCallbackThreadHelper;
import com.hk.job.core.util.JobHttpClient;
import com.hk.job.core.util.JobNetworkUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.TimeUnit;

/**
 * Created by xuxueli on 2016/3/2 21:14.
 */
public class JobExecutor {
    private static final Logger logger = LoggerFactory.getLogger(JobExecutor.class);


    // ---------------------- instance ----------------------

    private static JobExecutor jobExecutor = null;
    /**
     * admin-client list
     */
    private final List<AdminBiz> adminBizList = new ArrayList<>();


    // ---------------------- field ----------------------
    /**
     * job handler repository
     */
    private final ConcurrentMap<String, IJobHandler> jobHandlerRepository = new ConcurrentHashMap<>();
    private final ConcurrentMap<Integer, JobThread> jobThreadRepository = new ConcurrentHashMap<>();
    private String adminAddresses;                                  // admin address list, such as "http://address" or "http://address01,http://address02"
    private int timeout = 3;                                        // timeout by second, default 3s
    private boolean enabled = true;                                 // executor enable, default true
    private String appname;                                         // executor appname
    private String accessToken;                                     // access token
    private String ip;                                              // executor server-info
    private int port;
    private String address;                                         // executor registry-address: default use address to registry , otherwise use ip:port if address is null
    private String logPath = "/data/applogs/hk-job/jobhandler";    // executor log-path
    private int logRetentionDays = 30;                              // executor log-retention-days
    private boolean glueEnabled = true;                             // executor glue (non-BEAN) task enable, default true
    private ExecutorRegistryThreadHelper executorRegistryThreadHelper;
    private JobLogFileCleanThreadHelper jobLogFileCleanThreadHelper;
    private TriggerCallbackThreadHelper triggerCallbackThreadHelper;
    private EmbedServer embedServer = null;

    public static JobExecutor getInstance() {
        if (jobExecutor == null) {
            throw new RuntimeException(">>>>>>>>>>> hk-job load executor instance fail, please initialize it.");
        }
        return jobExecutor;
    }

    public void setAdminAddresses(String adminAddresses) {
        this.adminAddresses = adminAddresses;
    }

    public void setTimeout(int timeout) {
        this.timeout = timeout;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public void setLogPath(String logPath) {
        this.logPath = logPath;
    }

    public void setLogRetentionDays(int logRetentionDays) {
        this.logRetentionDays = logRetentionDays;
    }

    public String getAppname() {
        return appname;
    }

    public void setAppname(String appname) {
        this.appname = appname;
    }

    public String getAccessToken() {
        return accessToken;
    }


    // ---------------------- start + stop ----------------------

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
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

    public boolean getGlueEnabled() {
        return glueEnabled;
    }

    public void setGlueEnabled(boolean glueEnabled) {
        this.glueEnabled = glueEnabled;
    }


    // ---------------------- admin-client (rpc invoker) ----------------------

    public ExecutorRegistryThreadHelper getExecutorRegistryThreadHelper() {
        return executorRegistryThreadHelper;
    }

    public TriggerCallbackThreadHelper getTriggerCallbackThreadHelper() {
        return triggerCallbackThreadHelper;
    }

    /**
     * start
     */
    public void start() throws Exception {

        // valid enabled
        if (!enabled) {
            logger.info(">>>>>>>>>>> hk-job executor start fail, enabled:{}", enabled);
            return;
        }

        // valid param
        if (StringUtils.isBlank(adminAddresses)) {
            throw new RuntimeException("hk-job executor adminAddresses empty.");
        }
        if (StringUtils.isBlank(appname)) {
            throw new RuntimeException("hk-job executor appname empty.");
        }
        if (StringUtils.isBlank(accessToken)) {
            throw new RuntimeException("hk-job executor accessToken empty.");
        }

        // bind instance
        jobExecutor = this;

        // init logpath
        JobFileAppender.initLogPath(logPath);

        // init invoker, admin-client
        initAdminBizList();

        // 1、init JobLogFileCleanThread
        jobLogFileCleanThreadHelper = new JobLogFileCleanThreadHelper();
        jobLogFileCleanThreadHelper.start(logRetentionDays);

        // 2、init TriggerCallbackThread
        triggerCallbackThreadHelper = new TriggerCallbackThreadHelper();
        triggerCallbackThreadHelper.start(this);

        // 3、EmbedServer + ExecutorRegistryThreadHelper
        executorRegistryThreadHelper = new ExecutorRegistryThreadHelper();
        startEmbedServer();
    }


    // ---------------------- executor-server (rpc provider) ----------------------

    /**
     * destroy
     */
    public void destroy() {
        // 1、destroy executor-server
        stopEmbedServer();

        // destroy jobThreadRepository
        if (StringUtils.isNotEmpty(jobThreadRepository)) {

            // 1.1、elegant shutdown wait job finish
            try {
                TimeUnit.SECONDS.sleep(Const.ELEGANT_SHUTDOWN_WAITING_SECONDS);
            } catch (Throwable e) {
                logger.error(e.getMessage(), e);
            }

            // 1.2、interupt all job-thread
            for (Map.Entry<Integer, JobThread> item : jobThreadRepository.entrySet()) {
                JobThread oldJobThread = removeJobThread(item.getKey(), "web container destroy and kill the job.");
                // wait for job thread push result to callback queue
                if (oldJobThread != null) {
                    try {
                        oldJobThread.join();
                    } catch (InterruptedException e) {
                        logger.error(">>>>>>>>>>> hk-job, JobThread destroy(join) error, jobId:{}", item.getKey(), e);
                    }
                }
            }
            jobThreadRepository.clear();
        }
        jobHandlerRepository.clear();

        // 2、destroy TriggerCallbackThread
        triggerCallbackThreadHelper.stop();

        // 3、destroy JobLogFileCleanThread
        jobLogFileCleanThreadHelper.stop();
    }

    /**
     * init adminBizList
     */
    private void initAdminBizList() throws Exception {

        // valid
        if (StringUtils.isBlank(adminAddresses)) {
            return;
        }

        // build adminBizList
        for (String address : adminAddresses.trim().split(",")) {
            if (StringUtils.isBlank(address)) {
                continue;
            }

            // parse param
            String finalAddress = address.trim();
            finalAddress = finalAddress.endsWith("/") ? (finalAddress + "api") : (finalAddress + "/api");
            int finalTimeout = (timeout >= 1 && timeout <= 10)
                    ? timeout
                    : 3;

            // build
            AdminBiz adminBiz = JobHttpClient.create()
                    .url(finalAddress)
                    .timeout(finalTimeout * 1000)
                    .header(Const.JOB_ACCESS_TOKEN, accessToken)
                    .header(Const.JOB_APPNAME, appname)
                    .proxy(AdminBiz.class);

            // registry
            adminBizList.add(adminBiz);
        }
    }

    /**
     * get adminBizList
     */
    public List<AdminBiz> getAdminBizList() {
        return adminBizList;
    }


    // ---------------------- job handler repository ----------------------

    /**
     * start embed server
     */
    private void startEmbedServer() throws Exception {

        // fill ip port
        this.port = this.port > 0 ? this.port : JobNetworkUtils.getAvailablePort(9999);
        this.ip = StringUtils.isNotBlank(this.ip) ? this.ip : JobNetworkUtils.getIp();

        // generate address
        if (StringUtils.isBlank(this.address)) {
            // registry-address：default use address to registry , otherwise use ip:port if address is null
            String ip_port_address = JobNetworkUtils.toAddressString(ip, port);
            this.address = "http://{ip_port}/".replace("{ip_port}", ip_port_address);
        }

        // accessToken
        if (StringUtils.isBlank(this.accessToken)) {
            logger.warn(">>>>>>>>>>> hk-job accessToken is empty. To ensure system security, please set the accessToken.");
        }

        // start
        embedServer = new EmbedServer();
        embedServer.start(this);
    }

    /**
     * stop embed server
     */
    private void stopEmbedServer() {
        // stop provider factory
        if (embedServer != null) {
            try {
                embedServer.stop(this);
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }
        }
    }

    /**
     * load JobHandler instance by name
     */
    public IJobHandler loadJobHandler(String name) {
        return jobHandlerRepository.get(name);
    }

    /**
     * registry JobHandler
     */
    public IJobHandler registryJobHandler(String name, IJobHandler jobHandler) {
        logger.info(">>>>>>>>>>> hk-job register jobhandler success, name:{}, jobHandler:{}", name, jobHandler);
        return jobHandlerRepository.put(name, jobHandler);
    }


    // ---------------------- job thread repository ----------------------

    /**
     * registry JobHandler for method
     */
    protected void registryJobHandler(Job job, Object bean, Method executeMethod) {
        if (job == null) {
            return;
        }

        String name = job.value();
        //make and simplify the variables since they'll be called several times later
        Class<?> clazz = bean.getClass();
        String methodName = executeMethod.getName();
        if (name.trim().isEmpty()) {
            throw new RuntimeException("hk-job method-jobhandler name invalid, for[" + clazz + "#" + methodName + "] .");
        }
        if (loadJobHandler(name) != null) {
            throw new RuntimeException("hk-job jobhandler[" + name + "] naming conflicts.");
        }

        executeMethod.setAccessible(true);

        // init and destroy
        Method initMethod = null;
        Method destroyMethod = null;

        if (StringUtils.isNotBlank(job.init())) {
            try {
                initMethod = clazz.getDeclaredMethod(job.init());
                initMethod.setAccessible(true);
            } catch (NoSuchMethodException e) {
                throw new RuntimeException("hk-job method-jobhandler initMethod invalid, for[" + clazz + "#" + methodName + "] .");
            }
        }
        if (StringUtils.isNotBlank(job.destroy())) {
            try {
                destroyMethod = clazz.getDeclaredMethod(job.destroy());
                destroyMethod.setAccessible(true);
            } catch (NoSuchMethodException e) {
                throw new RuntimeException("hk-job method-jobhandler destroyMethod invalid, for[" + clazz + "#" + methodName + "] .");
            }
        }

        // registry jobhandler
        registryJobHandler(name, new MethodJobHandler(bean, executeMethod, initMethod, destroyMethod));

    }

    public JobThread registJobThread(int jobId, IJobHandler handler, String removeOldReason) {
        JobThread newJobThread = new JobThread(jobId, handler);
        newJobThread.start();
        logger.info(">>>>>>>>>>> hk-job register JobThread success, jobId:{}, handler:{}", new Object[]{jobId, handler});

        JobThread oldJobThread = jobThreadRepository.put(jobId, newJobThread);    // putIfAbsent | oh my god, map's put method return the old value!!!
        if (oldJobThread != null) {
            oldJobThread.toStop(removeOldReason);
            oldJobThread.interrupt();
        }

        return newJobThread;
    }

    public JobThread removeJobThread(int jobId, String removeOldReason) {
        JobThread oldJobThread = jobThreadRepository.remove(jobId);
        if (oldJobThread != null) {
            oldJobThread.toStop(removeOldReason);
            oldJobThread.interrupt();

            return oldJobThread;
        }
        return null;
    }

    public JobThread loadJobThread(int jobId) {
        return jobThreadRepository.get(jobId);
    }

}
