package com.hk.basicdata.inventory.controller;

import com.hk.basicdata.inventory.domain.dto.WipInventoryDTO;
import com.hk.basicdata.inventory.domain.vo.WipInventoryVO;

import com.hk.basicdata.inventory.service.IWipInventoryService;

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
 * 在制库存管理接口。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
@RestController
@RequestMapping("/wipInventory")
public class WipInventoryController extends BaseController {

    @Resource
    private IWipInventoryService wipInventoryService;

    /**
     * 分页查询在制库存。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody WipInventoryDTO query) {
        startPage();
        List<WipInventoryVO> rows = wipInventoryService.selectWipInventoryList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询经过页面数据权限过滤的在制库存详情。
     *
     * @param id 在制库存标识
     * @return 记录详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<WipInventoryVO> getInfo(@PathVariable Long id) {
        WipInventoryDTO query = new WipInventoryDTO();
        query.setId(id);
        List<WipInventoryVO> rows = wipInventoryService.selectWipInventoryList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 新增在制库存。
     *
     * @param dto 在制库存数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "在制库存", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@RequestBody WipInventoryDTO dto) {
        return toAjax(wipInventoryService.insertWipInventory(dto));
    }

    /**
     * 修改在制库存。
     *
     * @param dto 在制库存数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "在制库存", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@RequestBody WipInventoryDTO dto) {
        return toAjax(wipInventoryService.updateWipInventory(dto));
    }

    /**
     * 删除在制库存。
     *
     * @param ids 记录标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "在制库存", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(wipInventoryService.removeBatchByIds(Arrays.asList(ids)));
    }

}


