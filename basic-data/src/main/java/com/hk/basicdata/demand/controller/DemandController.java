package com.hk.basicdata.demand.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.basicdata.demand.domain.dto.DemandDTO;
import com.hk.basicdata.demand.domain.vo.DemandVO;
import com.hk.basicdata.demand.service.IDemandService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 其他需求管理接口。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
@RestController
@RequestMapping("/demand")
public class DemandController extends BaseController {

    @Resource
    private IDemandService demandService;

    /**
     * 分页查询其他需求。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody DemandDTO query) {
        startPage();
        List<DemandVO> rows = demandService.selectDemandList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询经过页面数据权限过滤的其他需求详情。
     *
     * @param id 其他需求标识
     * @return 其他需求详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<DemandVO> getInfo(@PathVariable Long id) {
        DemandDTO query = new DemandDTO();
        query.setId(id);
        List<DemandVO> rows = demandService.selectDemandList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 新增其他需求。
     *
     * @param dto 其他需求数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "其他需求", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@Validated @RequestBody DemandDTO dto) {
        return toAjax(demandService.insertDemand(dto));
    }

    /**
     * 修改其他需求。
     *
     * @param dto 其他需求数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "其他需求", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@Validated @RequestBody DemandDTO dto) {
        return toAjax(demandService.updateDemand(dto));
    }

    /**
     * 删除其他需求。
     *
     * @param ids 其他需求标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "其他需求", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(demandService.removeBatchByIds(Arrays.asList(ids)));
    }

}
