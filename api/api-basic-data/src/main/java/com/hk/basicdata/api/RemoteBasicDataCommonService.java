package com.hk.basicdata.api;

import com.hk.api.common.CommonServiceApi;
import com.hk.common.core.constant.ServiceNameConstants;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * 基础数据通用对象远程服务。
 *
 * @author hk
 * @date 2026-08-27 13:00:00
 */
@FeignClient(contextId = "remoteBasicDataCommonService", value = ServiceNameConstants.BASIC_DATA_SERVICE)
public interface RemoteBasicDataCommonService extends CommonServiceApi {
}
