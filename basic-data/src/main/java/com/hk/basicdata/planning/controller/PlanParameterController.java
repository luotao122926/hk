package com.hk.basicdata.planning.controller;

import com.hk.basicdata.planning.domain.dto.PlanParameterDTO;
import com.hk.basicdata.planning.domain.vo.PlanParameterVO;

import com.hk.basicdata.planning.service.IPlanParameterService;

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
 * 计划参数管理接口。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
@RestController
@RequestMapping("/planParameter")
public class PlanParameterController extends BaseController {

    @Resource
    private IPlanParameterService planParameterService;

    /**
     * 分页查询计划参数。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody PlanParameterDTO query) {
        startPage();
        List<PlanParameterVO> rows = planParameterService.selectPlanParameterList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询经过页面数据权限过滤的计划参数详情。
     *
     * @param id 计划参数标识
     * @return 记录详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<PlanParameterVO> getInfo(@PathVariable Long id) {
        PlanParameterDTO query = new PlanParameterDTO();
        query.setId(id);
        List<PlanParameterVO> rows = planParameterService.selectPlanParameterList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 新增计划参数。
     *
     * @param dto 计划参数数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "计划参数", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@RequestBody PlanParameterDTO dto) {
        return toAjax(planParameterService.insertPlanParameter(dto));
    }

    /**
     * 修改计划参数。
     *
     * @param dto 计划参数数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "计划参数", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@RequestBody PlanParameterDTO dto) {
        return toAjax(planParameterService.updatePlanParameter(dto));
    }

    /**
     * 删除计划参数。
     *
     * @param ids 记录标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "计划参数", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(planParameterService.removeBatchByIds(Arrays.asList(ids)));
    }

}

