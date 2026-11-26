package com.hk.mps.routing.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.mps.routing.domain.dto.ItemRoutingStageDTO;
import com.hk.mps.routing.domain.vo.ItemRoutingStageVO;
import com.hk.mps.routing.service.IItemRoutingStageService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 物料工艺路线管理接口。
 *
 * @author hk
 * @date 2026-11-25 18:12:00
 */
@RestController
@RequestMapping("/itemRoutingStage")
public class ItemRoutingStageController extends BaseController {

    @Resource
    private IItemRoutingStageService itemRoutingStageService;

    /**
     * 分页查询物料工艺路线。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody ItemRoutingStageDTO query) {
        startPage();
        List<ItemRoutingStageVO> rows = itemRoutingStageService.selectItemRoutingStageList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询经过页面数据权限过滤的物料工艺路线详情。
     *
     * @param id 物料工艺路线标识
     * @return 物料工艺路线详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<ItemRoutingStageVO> getInfo(@PathVariable Long id) {
        ItemRoutingStageDTO query = new ItemRoutingStageDTO();
        query.setId(id);
        List<ItemRoutingStageVO> rows = itemRoutingStageService.selectItemRoutingStageList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 新增物料工艺路线。
     *
     * @param dto 物料工艺路线数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "物料工艺路线", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@Validated @RequestBody ItemRoutingStageDTO dto) {
        return toAjax(itemRoutingStageService.insertItemRoutingStage(dto));
    }

    /**
     * 修改物料工艺路线。
     *
     * @param dto 物料工艺路线数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "物料工艺路线", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@Validated @RequestBody ItemRoutingStageDTO dto) {
        return toAjax(itemRoutingStageService.updateItemRoutingStage(dto));
    }

    /**
     * 删除物料工艺路线。
     *
     * @param ids 物料工艺路线标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "物料工艺路线", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(itemRoutingStageService.removeBatchByIds(Arrays.asList(ids)));
    }
}
