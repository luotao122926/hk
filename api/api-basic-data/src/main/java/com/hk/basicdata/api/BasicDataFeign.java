package com.hk.basicdata.api;

import com.hk.api.common.CommonServiceApi;
import com.hk.basicdata.api.domain.dto.ItemSnapshotQueryApiDTO;
import com.hk.basicdata.api.domain.vo.ItemSnapshotApiVO;
import com.hk.basicdata.api.domain.dto.SupplierQueryApiDTO;
import com.hk.basicdata.api.domain.vo.SupplierApiVO;
import com.hk.basicdata.api.domain.dto.OrganizationQueryApiDTO;
import com.hk.basicdata.api.domain.vo.OrganizationApiVO;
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
    /**
     * 按编码批量读取生产组织快照，空集合不返回全量数据。
     *
     * @param query 公司对应的组织编码集合
     * @return 组织编码及名称集合
     */
    @PostMapping("/organization/companySnapshots")
    AjaxResult<List<OrganizationApiVO>> selectCompanySnapshots(@RequestBody OrganizationQueryApiDTO query);

    /**
     * 批量读取厂家及组织快照，空集合禁止查询全量数据。
     *
     * @param query 供应商标识或编码集合
     * @return 供应商来源快照
     */
    @PostMapping("/supplier/snapshots")
    AjaxResult<List<SupplierApiVO>> selectSupplierSnapshots(@RequestBody SupplierQueryApiDTO query);

    /**
     * 按明确编码批量读取物料快照，不返回全量物料。
     *
     * @param query 物料编码集合
     * @return 物料标识、编码及名称快照
     */
    @PostMapping("/item/snapshots")
    AjaxResult<List<ItemSnapshotApiVO>> selectItemSnapshots(@RequestBody ItemSnapshotQueryApiDTO query);
}
