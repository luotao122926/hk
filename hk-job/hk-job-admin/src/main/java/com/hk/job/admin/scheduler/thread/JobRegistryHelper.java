package com.hk.job.admin.scheduler.thread;

import com.hk.common.core.concurrent.CyclicThread;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.job.admin.domain.JobGroup;
import com.hk.job.admin.domain.dto.JobRegistryDTO;
import com.hk.job.admin.domain.vo.JobRegistryVO;
import com.hk.job.admin.scheduler.config.JobAdminBootstrap;
import com.hk.job.core.constant.Const;
import com.hk.job.core.constant.RegistTypeEnum;
import com.hk.job.core.openapi.admin.dto.RegistryRequest;
import com.hk.job.core.util.JobJsonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.*;

/**
 * job registry instance helper
 *
 * @author xuxueli 2016-10-02 19:10:24
 */
public class JobRegistryHelper {
    private static final Logger logger = LoggerFactory.getLogger(JobRegistryHelper.class);


    /**
     * registry or remove thread pool
     */
    private ThreadPoolExecutor registryOrRemoveThreadPool = null;

    /**
     * registry monitor thread
     */
    private CyclicThread registryMonitorThread;

    /**
     * job group cache
     */
    private volatile Map<String, JobGroup> appname2GroupCache = new ConcurrentHashMap<>();
    private volatile Map<Integer, JobGroup> id2GroupCache = new ConcurrentHashMap<>();

    /**
     * start
     */
    public void start() {

        // 1、for registry or remove
        registryOrRemoveThreadPool = new ThreadPoolExecutor(
                2,
                10,
                30L,
                TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(2000),
                new ThreadFactory() {
                    @Override
                    public Thread newThread(Runnable r) {
                        return new Thread(r, "hk-job, admin JobRegistryMonitorHelper-registryOrRemoveThreadPool-" + r.hashCode());
                    }
                },
                new RejectedExecutionHandler() {
                    @Override
                    public void rejectedExecution(Runnable r, ThreadPoolExecutor executor) {
                        r.run();
                        logger.warn(">>>>>>>>>>> hk-job, registry or remove too fast, match threadpool rejected handler(run now).");
                    }
                });

        // 2、for registry monitor
        registryMonitorThread = new CyclicThread("JobRegistryHelper#registryMonitorThread", true, new Runnable() {
            @Override
            public void run() {
                // 2.1、refresh auto-registry group
                List<JobGroup> groupList = JobAdminBootstrap.getInstance().getJobGroupMapper().findByAddressType(0);
                if (groupList != null && !groupList.isEmpty()) {

                    // a、remove dead address (admin/executor)
                    List<Integer> ids = JobAdminBootstrap.getInstance().getJobRegistryMapper().findDead(Const.DEAD_TIMEOUT, new Date());
                    if (ids != null && !ids.isEmpty()) {
                        JobAdminBootstrap.getInstance().getJobRegistryMapper().removeDead(ids);
                    }

                    // b、fresh online address (appname ： List<address>)
                    HashMap<String, List<String>> appnameAddressMap = new HashMap<>();
                    JobRegistryDTO registryQuery = new JobRegistryDTO();
                    registryQuery.setTimeout(Const.DEAD_TIMEOUT);
                    registryQuery.setNowTime(new Date());
                    List<JobRegistryVO> list = JobAdminBootstrap.getInstance().getJobRegistryMapper().findAll(registryQuery);
                    if (list != null) {
                        for (JobRegistryVO item : list) {
                            if (RegistTypeEnum.EXECUTOR.name().equals(item.getRegistryGroup())) {
                                String appname = item.getRegistryKey();
                                List<String> registryList = appnameAddressMap.get(appname);
                                if (registryList == null) {
                                    registryList = new ArrayList<>();
                                }

                                if (!registryList.contains(item.getRegistryValue())) {
                                    registryList.add(item.getRegistryValue());
                                }
                                appnameAddressMap.put(appname, registryList);
                            }
                        }
                    }

                    // c、write group address
                    for (JobGroup group : groupList) {
                        List<String> registryList = appnameAddressMap.get(group.getAppname());
                        // generate address list
                        String addressListStr = null;
                        if (StringUtils.isNotEmpty(registryList)) {
                            Collections.sort(registryList);
                            addressListStr = StringUtils.join(registryList, ",");
                        }
                        // fill address
                        group.setAddressList(addressListStr);
                        group.setUpdateTime(new Date());

                        JobAdminBootstrap.getInstance().getJobGroupMapper().update(group);
                    }
                }

                // 2.2、refresh localcache
                List<JobGroup> jobGroupList = JobAdminBootstrap.getInstance().getJobGroupMapper().findAll();
                Map<String, JobGroup> appname2GroupCacheNew = new ConcurrentHashMap<>();
                Map<Integer, JobGroup> id2GroupCacheNew = new ConcurrentHashMap<>();
                if (StringUtils.isNotEmpty(jobGroupList)) {
                    for (JobGroup group : jobGroupList) {
                        group.setUpdateTime(null);
                        appname2GroupCacheNew.put(group.getAppname(), group);
                        id2GroupCacheNew.put(Math.toIntExact(group.getId()), group);
                    }
                }
                if (!JobJsonUtils.toJson(appname2GroupCacheNew).equals(JobJsonUtils.toJson(appname2GroupCache))) {
                    appname2GroupCache = appname2GroupCacheNew;
                    id2GroupCache = id2GroupCacheNew;
                    logger.info(">>>>>>>>>>> hk-job, JobRegistryHelper, detect changes and refresh JobGroupCache success, appname2GroupCache:{}, id2GroupCache:{}", appname2GroupCache, id2GroupCache);
                }
                logger.debug(">>>>>>>>>>> hk-job, JobRegistryHelper, refresh JobGroupCache success, appname2GroupCache:{}, id2GroupCache:{}", appname2GroupCache, id2GroupCache);

            }
        }, Const.BEAT_TIMEOUT * 1000L, true);
        registryMonitorThread.start();
    }


    /**
     * stop
     */
    public void stop() {

        // 1、registryOrRemoveThreadPool
        registryOrRemoveThreadPool.shutdownNow();

        // 2、registryMonitorThread
        registryMonitorThread.stop();
    }


    // ---------------------- tool ----------------------

    /**
     * registry
     */
    public AjaxResult<String> registry(RegistryRequest registryParam) {

        // valid
        if (StringUtils.isBlank(registryParam.getRegistryGroup())
                || StringUtils.isBlank(registryParam.getRegistryKey())
                || StringUtils.isBlank(registryParam.getRegistryValue())) {
            return AjaxResult.fail("Illegal Argument.");
        }

        // async execute
        registryOrRemoveThreadPool.execute(new Runnable() {
            @Override
            public void run() {
                // 0-fail; 1-save suc; 2-update suc;
                int ret = JobAdminBootstrap.getInstance().getJobRegistryMapper().registrySaveOrUpdate(registryParam.getRegistryGroup(), registryParam.getRegistryKey(), registryParam.getRegistryValue(), new Date());
                if (ret == 1) {
                    // fresh (add)
                    freshGroupRegistryInfo(registryParam);
                }
            }
        });

        return AjaxResult.ok();
    }

    /**
     * registry remove
     */
    public AjaxResult<String> registryRemove(RegistryRequest registryParam) {

        // valid
        if (StringUtils.isBlank(registryParam.getRegistryGroup())
                || StringUtils.isBlank(registryParam.getRegistryKey())
                || StringUtils.isBlank(registryParam.getRegistryValue())) {
            return AjaxResult.fail("Illegal Argument.");
        }

        // async execute
        registryOrRemoveThreadPool.execute(new Runnable() {
            @Override
            public void run() {
                int ret = JobAdminBootstrap.getInstance().getJobRegistryMapper().registryDelete(registryParam.getRegistryGroup(), registryParam.getRegistryKey(), registryParam.getRegistryValue());
                if (ret > 0) {
                    // fresh (delete)
                    freshGroupRegistryInfo(registryParam);
                }
            }
        });

        return AjaxResult.ok();
    }

    private void freshGroupRegistryInfo(RegistryRequest registryParam) {
        // Under consideration, prevent affecting core tables
    }

    // ---------------------- cache ----------------------

    /**
     * load JobGroup by id
     */
    public JobGroup load(int jobGroup) {
        return id2GroupCache.get(jobGroup);
    }

    /**
     * load JobGroup by appname
     */
    public JobGroup loadByAppName(String appname) {
        return appname2GroupCache.get(appname);
    }


}
