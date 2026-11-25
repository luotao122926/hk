package com.hk.mps.tool.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.mps.tool.domain.dto.ToolDTO;
import com.hk.mps.tool.domain.vo.ToolVO;
import com.hk.mps.tool.service.IToolService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 模具工装管理接口。
 *
 * @author hk
 * @date 2026-11-24 16:00:00
 */
@RestController
@RequestMapping("/tool")
public class ToolController extends BaseController {

    @Resource
    private IToolService toolService;

    /**
     * 分页查询模具工装。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody ToolDTO query) {
        startPage();
        List<ToolVO> rows = toolService.selectToolList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询经过页面数据权限过滤的模具工装详情。
     *
     * @param id 模具工装标识
     * @return 模具工装详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<ToolVO> getInfo(@PathVariable Long id) {
        ToolDTO query = new ToolDTO();
        query.setId(id);
        List<ToolVO> rows = toolService.selectToolList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 新增模具工装。
     *
     * @param dto 模具工装数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "模具工装", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@Validated @RequestBody ToolDTO dto) {
        return toAjax(toolService.insertTool(dto));
    }

    /**
     * 修改模具工装。
     *
     * @param dto 模具工装数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "模具工装", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@Validated @RequestBody ToolDTO dto) {
        return toAjax(toolService.updateTool(dto));
    }

    /**
     * 删除模具工装。
     *
     * @param ids 模具工装标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "模具工装", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(toolService.removeBatchByIds(Arrays.asList(ids)));
    }
}
