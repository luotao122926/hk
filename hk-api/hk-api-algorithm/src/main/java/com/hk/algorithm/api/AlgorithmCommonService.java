package com.hk.algorithm.api;

import com.hk.api.common.CommonServiceApi;
import com.hk.common.core.constant.ServiceNameConstants;
import com.hk.common.core.web.domain.AjaxResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 算法通用对象远程服务。
 *
 * @author hk
 * @date 2026-08-18 10:00:00
 */
@FeignClient(contextId = "algorithmCommonService", value = ServiceNameConstants.ALGORITHM_SERVICE)
public interface AlgorithmCommonService extends CommonServiceApi {

    /**
     * 通过内部接口提交算法业务输入。
     *
     * @param businessType 算法业务类型
     * @param businessData 调用方自定义业务输入模型
     * @param <T>          业务输入模型类型
     * @return 算法提交结果
     */
    @PostMapping("/executions/internal/submit")
    <T> AjaxResult<Object> submit(@RequestParam("businessType") String businessType,
                                  @RequestBody T businessData);
}
