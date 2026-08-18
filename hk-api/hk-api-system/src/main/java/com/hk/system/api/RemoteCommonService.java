package com.hk.system.api;

import com.hk.api.common.CommonServiceApi;
import com.hk.common.core.constant.ServiceNameConstants;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * 系统通用对象查询远程服务。
 *
 * @author hk
 * @date 2026-08-18 10:00:00
 */
@FeignClient(contextId = "remoteCommonService", value = ServiceNameConstants.SYSTEM_SERVICE)
public interface RemoteCommonService extends CommonServiceApi {
}
