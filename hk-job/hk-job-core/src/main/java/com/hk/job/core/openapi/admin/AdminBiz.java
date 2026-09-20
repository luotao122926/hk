package com.hk.job.core.openapi.admin;

import com.hk.job.core.openapi.admin.dto.CallbackRequest;
import com.hk.job.core.openapi.admin.dto.RegistryRequest;
import com.hk.common.core.web.domain.AjaxResult;

/**
 * @author xuxueli 2017-07-27 21:52:49
 */
public interface AdminBiz {


    // ---------------------- callback ----------------------

    /**
     * callback
     *
     * @param callbackRequest callback request
     * @return response
     */
    AjaxResult<String> callback(CallbackRequest callbackRequest);


    // ---------------------- registry ----------------------

    /**
     * registry
     *
     * @param registryRequest registry request
     * @return  response
     */
    AjaxResult<String> registry(RegistryRequest registryRequest);

    /**
     * registry remove
     *
     * @param registryRequest registry request
     * @return  response
     */
    AjaxResult<String> registryRemove(RegistryRequest registryRequest);

}
