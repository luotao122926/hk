package com.hk.job.admin.scheduler.openapi.impl;

import com.hk.job.admin.scheduler.config.JobAdminBootstrap;
import com.hk.job.core.openapi.admin.AdminBiz;
import com.hk.job.core.openapi.admin.dto.CallbackRequest;
import com.hk.job.core.openapi.admin.dto.RegistryRequest;
import com.hk.common.core.web.domain.AjaxResult;
import org.springframework.stereotype.Service;

/**
 * @author xuxueli 2017-07-27 21:54:20
 */
@Service
public class AdminBizImpl implements AdminBiz {

    @Override
    public AjaxResult<String> callback(CallbackRequest callbackRequest) {
        return JobAdminBootstrap.getInstance().getJobCompleteHelper().callback(callbackRequest.getCallbackList());
    }

    @Override
    public AjaxResult<String> registry(RegistryRequest registryRequest) {
        return JobAdminBootstrap.getInstance().getJobRegistryHelper().registry(registryRequest);
    }

    @Override
    public AjaxResult<String> registryRemove(RegistryRequest registryRequest) {
        return JobAdminBootstrap.getInstance().getJobRegistryHelper().registryRemove(registryRequest);
    }

}
