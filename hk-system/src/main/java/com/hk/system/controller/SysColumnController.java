package com.hk.system.controller;

import com.hk.common.core.utils.poi.ExcelUtil;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.annotation.RequiresPermissions;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.convert.SysColumnConvert;
import com.hk.system.domain.SysColumn;
import com.hk.system.service.ISysColumnService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/column")
public class SysColumnController extends BaseController {
    @Resource
    private ISysColumnService columnService;

    @Resource
    private SysColumnConvert columnConvert;

    @RequiresPermissions("system:column:list")
    @GetMapping("/list")
    public TableDataInfo list(@ModelAttribute("query") SysColumn query) {
        startPage();
        var list = columnService.selectColumnList(query);
        return getDataTable(list, columnConvert.toVoList(list));
    }

    @RequiresPermissions("system:column:query")
    @GetMapping("/optionselect")
    public AjaxResult optionselect() {
        return success(columnConvert.toVoList(columnService.selectColumnAll()));
    }

    @RequiresPermissions("system:column:query")
    @GetMapping("/{columnId}")
    public AjaxResult getInfo(@PathVariable("columnId") Long columnId) {
        return success(columnConvert.toVo(columnService.selectColumnById(columnId)));
    }

    @Log(title = "列管理", businessType = BusinessType.EXPORT)
    @RequiresPermissions("system:column:export")
    @PostMapping("/export")
    public void export(HttpServletResponse response, @ModelAttribute("query") SysColumn query) {
        new ExcelUtil<>(SysColumn.class).exportExcel(response, columnService.selectColumnList(query), "列数据");
    }

    @Log(title = "列管理", businessType = BusinessType.INSERT)
    @RequiresPermissions("system:column:add")
    @PostMapping
    public AjaxResult add(@Validated @RequestBody SysColumn column) {
        column.setCreateBy(SecurityUtils.getUsername());
        return toAjax(columnService.insertColumn(column));
    }

    @Log(title = "列管理", businessType = BusinessType.UPDATE)
    @RequiresPermissions("system:column:edit")
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody SysColumn column) {
        column.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(columnService.updateColumn(column));
    }

    @Log(title = "列管理", businessType = BusinessType.DELETE)
    @RequiresPermissions("system:column:remove")
    @DeleteMapping("/{columnIds}")
    public AjaxResult remove(@PathVariable("columnIds") Long[] columnIds) {
        return toAjax(columnService.deleteColumnByIds(columnIds));
    }
}
