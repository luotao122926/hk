package com.hk.basicdata.routing.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.basicdata.routing.domain.dto.RoutingStepDTO;
import com.hk.basicdata.routing.domain.vo.RoutingStepVO;
import com.hk.basicdata.routing.service.IRoutingStepService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 工艺路径步骤管理接口。
 *
 * @author hk
 * @date 2026-11-27 10:20:00
 */
@RestController
@RequestMapping("/routingStep")
public class RoutingStepController extends BaseController {

    @Resource
    private IRoutingStepService routingStepService;

    /**
     * 分页查询工艺路径步骤。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody RoutingStepDTO query) {
        startPage();
        List<RoutingStepVO> rows = routingStepService.selectRoutingStepList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询经过页面数据权限过滤的工艺路径步骤详情。
     *
     * @param id 工艺路径步骤标识
     * @return 工艺路径步骤详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<RoutingStepVO> getInfo(@PathVariable Long id) {
        RoutingStepDTO query = new RoutingStepDTO();
        query.setId(id);
        List<RoutingStepVO> rows = routingStepService.selectRoutingStepList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 新增工艺路径步骤。
     *
     * @param dto 工艺路径步骤数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "工艺路径步骤", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@Validated @RequestBody RoutingStepDTO dto) {
        return toAjax(routingStepService.insertRoutingStep(dto));
    }

    /**
     * 修改工艺路径步骤。
     *
     * @param dto 工艺路径步骤数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "工艺路径步骤", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@Validated @RequestBody RoutingStepDTO dto) {
        return toAjax(routingStepService.updateRoutingStep(dto));
    }

    /**
     * 删除工艺路径步骤。
     *
     * @param ids 工艺路径步骤标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "工艺路径步骤", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(routingStepService.removeBatchByIds(Arrays.asList(ids)));
    }
}
