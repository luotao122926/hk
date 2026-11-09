package com.hk.mps.api;

import com.hk.api.common.CommonServiceApi;
import com.hk.common.core.constant.ServiceNameConstants;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.mps.api.domain.dto.OrderExecutionCreateApiDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 主生产计划业务远程服务契约。
 *
 * @author hk
 * @date 2026-11-09 15:53:51
 */
@FeignClient(contextId = "remoteMpsService", value = ServiceNameConstants.MPS_SERVICE)
public interface MpsFeign extends CommonServiceApi {

    /**
     * 批量新增订单行执行当前态，任一记录失败时整批回滚。
     *
     * @param rows 执行事实集合，不允许为空或重复引用订单行
     * @return 新增记录数，业务错误由统一响应返回
     */
    @PostMapping("/orderExecution/addBatch")
    AjaxResult<Integer> addOrderExecutionBatch(@RequestBody List<OrderExecutionCreateApiDTO> rows);
}
