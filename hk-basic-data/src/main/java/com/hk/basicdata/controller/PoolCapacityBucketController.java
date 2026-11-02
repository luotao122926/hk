package com.hk.basicdata.controller;

import com.hk.basicdata.domain.dto.PoolCapacityBucketDTO;
import com.hk.basicdata.domain.vo.PoolCapacityBucketVO;

import com.hk.basicdata.service.IPoolCapacityBucketService;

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
 * 池产能桶管理接口。
 *
 * @author hk
 * @date 2026-10-29 10:00:00
 */
@RestController
@RequestMapping("/poolCapacityBucket")
public class PoolCapacityBucketController extends BaseController {

    @Resource
    private IPoolCapacityBucketService poolCapacityBucketService;

    /**
     * 分页查询池产能桶。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @GetMapping("/list")
    public TableDataInfo list(PoolCapacityBucketDTO query) {
        startPage();
        List<PoolCapacityBucketVO> rows = poolCapacityBucketService.selectPoolCapacityBucketList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询经过页面数据权限过滤的池产能桶详情。
     *
     * @param id 池产能桶标识
     * @return 记录详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<PoolCapacityBucketVO> getInfo(@PathVariable Long id) {
        PoolCapacityBucketDTO query = new PoolCapacityBucketDTO();
        query.setId(id);
        List<PoolCapacityBucketVO> rows = poolCapacityBucketService.selectPoolCapacityBucketList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 新增池产能桶。
     *
     * @param dto 池产能桶数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "池产能桶", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@RequestBody PoolCapacityBucketDTO dto) {
        return toAjax(poolCapacityBucketService.insertPoolCapacityBucket(dto));
    }

    /**
     * 修改池产能桶。
     *
     * @param dto 池产能桶数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "池产能桶", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@RequestBody PoolCapacityBucketDTO dto) {
        return toAjax(poolCapacityBucketService.updatePoolCapacityBucket(dto));
    }

    /**
     * 删除池产能桶。
     *
     * @param ids 记录标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "池产能桶", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(poolCapacityBucketService.removeBatchByIds(Arrays.asList(ids)));
    }

}
