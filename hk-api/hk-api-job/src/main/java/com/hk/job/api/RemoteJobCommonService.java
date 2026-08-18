package com.hk.job.api;

import com.hk.api.common.CommonServiceApi;
import com.hk.common.core.constant.ServiceNameConstants;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * 定时任务通用对象远程服务。
 *
 * @author hk
 * @date 2026-08-18 10:00:00
 */
@FeignClient(contextId = "remoteJobCommonService", value = ServiceNameConstants.JOB_SERVICE)
public interface RemoteJobCommonService extends CommonServiceApi {
}
