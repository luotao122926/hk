package com.hk.basicdata.demand.controller;

import com.hk.common.core.web.domain.LabelValue;
import com.hk.common.core.web.domain.LabelValuePage;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.basicdata.demand.domain.dto.SalesOrderDTO;
import com.hk.basicdata.demand.domain.vo.SalesOrderVO;
import com.hk.basicdata.demand.service.ISalesOrderService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import com.hk.basicdata.api.domain.dto.SalesOrderQueryApiDTO;
import com.hk.basicdata.api.domain.vo.SalesOrderApiVO;

/**
 * 客户订单行管理接口。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
@RestController
@RequestMapping("/salesOrder")
public class SalesOrderController extends BaseController {

    @Resource
    private ISalesOrderService salesOrderService;

    /**
     * 分页查询客户订单行。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody SalesOrderDTO query) {
        startPage();
        List<SalesOrderVO> rows = salesOrderService.selectSalesOrderList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 分页查询客户订单行。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/selectSalesOrderList")
    public AjaxResult<List<SalesOrderVO>> selectSalesOrderList(@RequestBody SalesOrderDTO query) {
        List<SalesOrderVO> rows = salesOrderService.selectSalesOrderList(query);
        return success(rows);
    }

    /**
     * 分页查询销售订单行选项，选项值为订单编码。
     *
     * @param pageNum 页码
     * @return 每页十条的客户名称与订单编码选项
     */
    @GetMapping("/labelValueOptions")
    public AjaxResult<LabelValuePage<String>> labelValueOptions(@RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<SalesOrderVO> rows = salesOrderService.selectSalesOrderList(new SalesOrderDTO());
        return success(getLabelValuePage(rows, currentPage,
                row -> new LabelValue<>(row.getCustomerName() + "（" + row.getOrderCode() + "）",
                        row.getOrderCode())));
    }

    /**
     * 查询经过页面数据权限过滤的客户订单行详情。
     *
     * @param id 客户订单行标识
     * @return 客户订单行详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<SalesOrderVO> getInfo(@PathVariable Long id) {
        SalesOrderDTO query = new SalesOrderDTO();
        query.setId(id);
        List<SalesOrderVO> rows = salesOrderService.selectSalesOrderList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 新增客户订单行。
     *
     * @param dto 客户订单行数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "客户订单行", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@Validated @RequestBody SalesOrderDTO dto) {
        return toAjax(salesOrderService.insertSalesOrder(dto));
    }

    /**
     * 修改客户订单行。
     *
     * @param dto 客户订单行数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "客户订单行", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@Validated @RequestBody SalesOrderDTO dto) {
        return toAjax(salesOrderService.updateSalesOrder(dto));
    }

    /**
     * 删除客户订单行。
     *
     * @param ids 客户订单行标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "客户订单行", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(salesOrderService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 按页提供订单行选择项，标签展示订单编码及行号。
     *
     * @param pageNum 页码
     * @return 订单行选择项，值为字符串技术主键
     */
    @GetMapping("/lineOptions")
    public AjaxResult<LabelValuePage<String>> lineOptions(@RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<SalesOrderVO> rows = salesOrderService.selectSalesOrderList(new SalesOrderDTO());
        return success(getLabelValuePage(rows, currentPage,
                row -> new LabelValue<>(row.getOrderCode() + " / " + row.getOrderLineNo(), row.getId().toString())));
    }
}
