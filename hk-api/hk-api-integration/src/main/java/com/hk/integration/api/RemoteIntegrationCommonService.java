package com.hk.integration.api;

import com.hk.api.common.CommonServiceApi;
import com.hk.common.core.constant.ServiceNameConstants;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * 第三方集成通用对象远程服务。
 *
 * @author hk
 * @date 2026-08-18 10:00:00
 */
@FeignClient(contextId = "remoteIntegrationCommonService", value = ServiceNameConstants.INTEGRATION_SERVICE)
public interface RemoteIntegrationCommonService extends CommonServiceApi {
}
