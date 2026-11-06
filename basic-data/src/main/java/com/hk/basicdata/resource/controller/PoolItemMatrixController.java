package com.hk.basicdata.resource.controller;

import com.hk.basicdata.resource.domain.dto.PoolItemMatrixDTO;
import com.hk.basicdata.resource.domain.vo.PoolItemMatrixVO;

import com.hk.basicdata.resource.service.IPoolItemMatrixService;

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
 * 消耗矩阵管理接口。
 *
 * @author hk
 * @date 2026-10-29 10:00:00
 */
@RestController
@RequestMapping("/poolItemMatrix")
public class PoolItemMatrixController extends BaseController {

    @Resource
    private IPoolItemMatrixService poolItemMatrixService;

    /**
     * 分页查询消耗矩阵。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody PoolItemMatrixDTO query) {
        startPage();
        List<PoolItemMatrixVO> rows = poolItemMatrixService.selectPoolItemMatrixList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询经过页面数据权限过滤的消耗矩阵详情。
     *
     * @param id 消耗矩阵标识
     * @return 记录详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<PoolItemMatrixVO> getInfo(@PathVariable Long id) {
        PoolItemMatrixDTO query = new PoolItemMatrixDTO();
        query.setId(id);
        List<PoolItemMatrixVO> rows = poolItemMatrixService.selectPoolItemMatrixList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 新增消耗矩阵。
     *
     * @param dto 消耗矩阵数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "消耗矩阵", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@RequestBody PoolItemMatrixDTO dto) {
        return toAjax(poolItemMatrixService.insertPoolItemMatrix(dto));
    }

    /**
     * 修改消耗矩阵。
     *
     * @param dto 消耗矩阵数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "消耗矩阵", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@RequestBody PoolItemMatrixDTO dto) {
        return toAjax(poolItemMatrixService.updatePoolItemMatrix(dto));
    }

    /**
     * 删除消耗矩阵。
     *
     * @param ids 记录标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "消耗矩阵", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(poolItemMatrixService.removeBatchByIds(Arrays.asList(ids)));
    }

}
