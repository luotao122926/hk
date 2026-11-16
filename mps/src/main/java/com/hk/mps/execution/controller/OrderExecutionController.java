package com.hk.mps.execution.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.mps.api.domain.dto.OrderExecutionCreateApiDTO;
import com.hk.mps.execution.domain.dto.OrderExecutionDTO;
import com.hk.mps.execution.domain.vo.OrderExecutionVO;
import com.hk.mps.execution.service.IOrderExecutionService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 订单行执行管理接口。
 *
 * @author hk
 * @date 2026-11-09 16:00:00
 */
@RestController
@RequestMapping("/orderExecution")
public class OrderExecutionController extends BaseController {

    @Resource
    private IOrderExecutionService service;

    /**
     * 分页查询订单行执行记录。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody OrderExecutionDTO query) {
        startPage();
        List<OrderExecutionVO> rows = service.selectOrderExecutionList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询权限范围内的执行详情。
     *
     * @param id 执行标识
     * @return 执行详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<OrderExecutionVO> getInfo(@PathVariable Long id) {
        OrderExecutionDTO query = new OrderExecutionDTO();
        query.setId(id);
        var rows = service.selectOrderExecutionList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 新增订单行执行当前态。
     *
     * @param dto 执行数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "订单行执行", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@Validated @RequestBody OrderExecutionDTO dto) {
        return toAjax(service.saveOrUpdateOrderExecution(dto, false));
    }

    /**
     * 批量新增执行当前态，任一记录失败时整批回滚。
     *
     * @param rows 执行事实集合
     * @return 新增记录数
     */
    @PostMapping("/addBatch")
    @Log(title = "订单行执行", businessType = BusinessType.INSERT)
    public AjaxResult<String> addBatch(@RequestBody List<OrderExecutionCreateApiDTO> rows) {
        return service.insertOrUpdateOrderExecutionBatch(rows).isEmpty() ? success("操作成功") : error("操作失败");
    }

    /**
     * 修改订单行执行当前态。
     *
     * @param dto 执行数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "订单行执行", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@Validated @RequestBody OrderExecutionDTO dto) {
        return toAjax(service.saveOrUpdateOrderExecution(dto, true));
    }

    /**
     * 删除订单行执行记录。
     *
     * @param id 执行标识
     * @return 操作结果
     */
    @DeleteMapping("/remove/{id}")
    @Log(title = "订单行执行", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long id) {
        return toAjax(service.deleteOrderExecution(id));
    }
}
