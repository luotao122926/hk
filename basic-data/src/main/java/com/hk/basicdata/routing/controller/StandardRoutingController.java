package com.hk.basicdata.routing.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.basicdata.routing.domain.dto.StandardRoutingDTO;
import com.hk.basicdata.routing.domain.vo.StandardRoutingVO;
import com.hk.basicdata.routing.service.IStandardRoutingService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 标准工序管理接口。
 *
 * @author hk
 * @date 2026-11-16 18:00:00
 */
@RestController
@RequestMapping("/standardRouting")
public class StandardRoutingController extends BaseController {

    @Resource
    private IStandardRoutingService standardRoutingService;

    /**
     * 分页查询标准工序。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody StandardRoutingDTO query) {
        startPage();
        List<StandardRoutingVO> rows = standardRoutingService.selectStandardRoutingList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询经过页面数据权限过滤的标准工序详情。
     *
     * @param id 标准工序标识
     * @return 标准工序详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<StandardRoutingVO> getInfo(@PathVariable Long id) {
        StandardRoutingDTO query = new StandardRoutingDTO();
        query.setId(id);
        List<StandardRoutingVO> rows = standardRoutingService.selectStandardRoutingList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 新增标准工序。
     *
     * @param dto 标准工序数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "标准工序", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@Validated @RequestBody StandardRoutingDTO dto) {
        return toAjax(standardRoutingService.insertStandardRouting(dto));
    }

    /**
     * 修改标准工序。
     *
     * @param dto 标准工序数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "标准工序", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@Validated @RequestBody StandardRoutingDTO dto) {
        return toAjax(standardRoutingService.updateStandardRouting(dto));
    }

    /**
     * 删除标准工序。
     *
     * @param ids 标准工序标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "标准工序", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(standardRoutingService.removeBatchByIds(Arrays.asList(ids)));
    }
}
