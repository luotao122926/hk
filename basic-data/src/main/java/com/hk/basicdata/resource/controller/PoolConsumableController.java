package com.hk.basicdata.resource.controller;

import com.hk.basicdata.resource.domain.dto.PoolConsumableDTO;
import com.hk.basicdata.resource.domain.vo.PoolConsumableVO;

import com.hk.basicdata.resource.service.IPoolConsumableService;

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
 * 资源池耗材消耗管理接口。
 *
 * @author hk
 * @date 2026-10-30 18:00:00
 */
@RestController
@RequestMapping("/poolConsumable")
public class PoolConsumableController extends BaseController {

    @Resource
    private IPoolConsumableService poolConsumableService;

    /**
     * 分页查询资源池耗材消耗。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody PoolConsumableDTO query) {
        startPage();
        List<PoolConsumableVO> rows = poolConsumableService.selectPoolConsumableList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询经过页面数据权限过滤的资源池耗材消耗详情。
     *
     * @param id 资源池耗材消耗标识
     * @return 记录详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<PoolConsumableVO> getInfo(@PathVariable Long id) {
        PoolConsumableDTO query = new PoolConsumableDTO();
        query.setId(id);
        List<PoolConsumableVO> rows = poolConsumableService.selectPoolConsumableList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 新增资源池耗材消耗。
     *
     * @param dto 资源池耗材消耗数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "资源池耗材消耗", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@RequestBody PoolConsumableDTO dto) {
        return toAjax(poolConsumableService.insertPoolConsumable(dto));
    }

    /**
     * 修改资源池耗材消耗。
     *
     * @param dto 资源池耗材消耗数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "资源池耗材消耗", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@RequestBody PoolConsumableDTO dto) {
        return toAjax(poolConsumableService.updatePoolConsumable(dto));
    }

    /**
     * 删除资源池耗材消耗。
     *
     * @param ids 记录标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "资源池耗材消耗", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(poolConsumableService.removeBatchByIds(Arrays.asList(ids)));
    }

}
