package com.hk.algorithm.api;

import com.hk.api.common.CommonServiceApi;
import com.hk.common.core.constant.ServiceNameConstants;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * 算法通用对象远程服务。
 *
 * @author hk
 * @date 2026-08-18 10:00:00
 */
@FeignClient(contextId = "remoteAlgorithmCommonService", value = ServiceNameConstants.ALGORITHM_SERVICE)
public interface RemoteAlgorithmCommonService extends CommonServiceApi {
}
