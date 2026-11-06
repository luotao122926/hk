package com.hk.basicdata.inventory.controller;

import com.hk.basicdata.inventory.domain.dto.InventoryBalanceDTO;
import com.hk.basicdata.inventory.domain.vo.InventoryBalanceVO;

import com.hk.basicdata.inventory.service.IInventoryBalanceService;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 库存余额管理接口。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
@RestController
@RequestMapping("/inventoryBalance")
public class InventoryBalanceController extends BaseController {

    @Resource
    private IInventoryBalanceService inventoryBalanceService;

    /**
     * 分页查询库存余额。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody InventoryBalanceDTO query) {
        startPage();
        List<InventoryBalanceVO> rows = inventoryBalanceService.selectInventoryBalanceList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询经过页面数据权限过滤的库存余额详情。
     *
     * @param id 库存余额标识
     * @return 记录详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<InventoryBalanceVO> getInfo(@PathVariable Long id) {
        InventoryBalanceDTO query = new InventoryBalanceDTO();
        query.setId(id);
        List<InventoryBalanceVO> rows = inventoryBalanceService.selectInventoryBalanceList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 新增库存余额。
     *
     * @param dto 库存余额数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "库存余额", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@RequestBody InventoryBalanceDTO dto) {
        return toAjax(inventoryBalanceService.insertInventoryBalance(dto));
    }

    /**
     * 修改库存余额。
     *
     * @param dto 库存余额数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "库存余额", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@RequestBody InventoryBalanceDTO dto) {
        return toAjax(inventoryBalanceService.updateInventoryBalance(dto));
    }

    /**
     * 删除库存余额。
     *
     * @param ids 记录标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "库存余额", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(inventoryBalanceService.removeBatchByIds(Arrays.asList(ids)));
    }

}


