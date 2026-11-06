package com.hk.basicdata.inventory.controller;

import com.hk.basicdata.inventory.domain.dto.InTransitInventoryDTO;
import com.hk.basicdata.inventory.domain.vo.InTransitInventoryVO;

import com.hk.basicdata.inventory.service.IInTransitInventoryService;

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
 * 在途库存管理接口。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
@RestController
@RequestMapping("/inTransitInventory")
public class InTransitInventoryController extends BaseController {

    @Resource
    private IInTransitInventoryService inTransitInventoryService;

    /**
     * 分页查询在途库存。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody InTransitInventoryDTO query) {
        startPage();
        List<InTransitInventoryVO> rows = inTransitInventoryService.selectInTransitInventoryList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询经过页面数据权限过滤的在途库存详情。
     *
     * @param id 在途库存标识
     * @return 记录详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<InTransitInventoryVO> getInfo(@PathVariable Long id) {
        InTransitInventoryDTO query = new InTransitInventoryDTO();
        query.setId(id);
        List<InTransitInventoryVO> rows = inTransitInventoryService.selectInTransitInventoryList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 新增在途库存。
     *
     * @param dto 在途库存数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "在途库存", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@RequestBody InTransitInventoryDTO dto) {
        return toAjax(inTransitInventoryService.insertInTransitInventory(dto));
    }

    /**
     * 修改在途库存。
     *
     * @param dto 在途库存数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "在途库存", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@RequestBody InTransitInventoryDTO dto) {
        return toAjax(inTransitInventoryService.updateInTransitInventory(dto));
    }

    /**
     * 删除在途库存。
     *
     * @param ids 记录标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "在途库存", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(inTransitInventoryService.removeBatchByIds(Arrays.asList(ids)));
    }

}


