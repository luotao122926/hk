package com.hk.basicdata.api;

import com.hk.api.common.CommonServiceApi;
import com.hk.basicdata.api.domain.dto.SalesOrderQueryApiDTO;
import com.hk.basicdata.api.domain.vo.SalesOrderApiVO;
import com.hk.common.core.web.domain.AjaxResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.List;
import com.hk.common.core.constant.ServiceNameConstants;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * 基础数据通用对象远程服务。
 *
 * @author hk
 * @date 2026-08-27 13:00:00
 */
@FeignClient(contextId = "remoteBasicDataCommonService", value = ServiceNameConstants.BASIC_DATA_SERVICE)
public interface BasicDataFeign extends CommonServiceApi {

    /**
     * 批量获取订单行及其计划单元业务快照，空条件不返回数据。
     *
     * @param query 订单行标识或订单编码集合
     * @return 关联快照集合
     */
    @PostMapping("/salesOrder/selectSalesOrderList")
    AjaxResult<List<SalesOrderApiVO>> selectSalesOrderList(@RequestBody SalesOrderQueryApiDTO query);
}
