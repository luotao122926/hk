package com.hk.basicdata.routing.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.basicdata.routing.domain.dto.RoutingDTO;
import com.hk.basicdata.routing.domain.vo.RoutingVO;
import com.hk.basicdata.routing.service.IRoutingService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 工序管理接口。
 *
 * @author hk
 * @date 2026-11-16 18:00:00
 */
@RestController
@RequestMapping("/routing")
public class RoutingController extends BaseController {

    @Resource
    private IRoutingService routingService;

    /**
     * 分页查询工序。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody RoutingDTO query) {
        startPage();
        List<RoutingVO> rows = routingService.selectRoutingList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询经过页面数据权限过滤的工序详情。
     *
     * @param id 工序标识
     * @return 工序详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<RoutingVO> getInfo(@PathVariable Long id) {
        RoutingDTO query = new RoutingDTO();
        query.setId(id);
        List<RoutingVO> rows = routingService.selectRoutingList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 新增工序。
     *
     * @param dto 工序数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "工序", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@Validated @RequestBody RoutingDTO dto) {
        return toAjax(routingService.insertRouting(dto));
    }

    /**
     * 修改工序。
     *
     * @param dto 工序数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "工序", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@Validated @RequestBody RoutingDTO dto) {
        return toAjax(routingService.updateRouting(dto));
    }

    /**
     * 删除工序。
     *
     * @param ids 工序标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "工序", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(routingService.removeBatchByIds(Arrays.asList(ids)));
    }
}
