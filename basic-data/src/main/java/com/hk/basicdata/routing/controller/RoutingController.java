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
 * 工艺路径管理接口。
 *
 * @author hk
 * @date 2026-11-27 09:00:00
 */
@RestController
@RequestMapping("/routing")
public class RoutingController extends BaseController {

    @Resource
    private IRoutingService routingService;

    /**
     * 分页查询工艺路径。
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
     * 查询经过页面数据权限过滤的工艺路径详情。
     *
     * @param id 工艺路径标识
     * @return 工艺路径详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<RoutingVO> getInfo(@PathVariable Long id) {
        RoutingDTO query = new RoutingDTO();
        query.setId(id);
        List<RoutingVO> rows = routingService.selectRoutingList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 按主键获取完整工艺路径，包含步骤、工序及工序资源池关联。
     *
     * @param routingId 工艺路径主键
     * @return 完整工艺路径，不存在或无权限时数据为空
     */
    @GetMapping("/getRoutingDetail/{routingId}")
    public AjaxResult<RoutingVO> getRoutingDetail(@PathVariable Long routingId) {
        return success(routingService.selectRoutingDetailById(routingId));
    }

    /**
     * 新增工艺路径。
     *
     * @param dto 工艺路径数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "工艺路径", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@Validated @RequestBody RoutingDTO dto) {
        return toAjax(routingService.insertRouting(dto));
    }

    /**
     * 修改工艺路径。
     *
     * @param dto 工艺路径数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "工艺路径", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@Validated @RequestBody RoutingDTO dto) {
        return toAjax(routingService.updateRouting(dto));
    }

    /**
     * 删除工艺路径。
     *
     * @param ids 工艺路径标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "工艺路径", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(routingService.removeBatchByIds(Arrays.asList(ids)));
    }
}
