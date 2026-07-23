package com.hk.system.controller;

import com.hk.common.core.utils.poi.ExcelUtil;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.convert.SysColumnConvert;
import com.hk.system.domain.SysColumn;
import com.hk.system.service.ISysColumnService;
import com.hk.system.service.excel.SysColumnExcelService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/column")
public class SysColumnController extends BaseController {
    @Resource
    private ISysColumnService columnService;
    @Resource private SysColumnExcelService excelService;

    @Resource
    private SysColumnConvert columnConvert;

    @GetMapping("/list")
    public TableDataInfo list(@ModelAttribute("query") SysColumn query) {
        startPage();
        var list = columnService.selectColumnList(query);
        return getDataTable(list, columnConvert.toVoList(list));
    }

    @GetMapping("/optionselect")
    public AjaxResult optionselect() {
        return success(columnConvert.toVoList(columnService.selectColumnAll()));
    }

    @GetMapping("/{columnId}")
    public AjaxResult getInfo(@PathVariable("columnId") Long columnId) {
        return success(columnConvert.toVo(columnService.selectColumnById(columnId)));
    }

    @Log(title = "列管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, @ModelAttribute("query") SysColumn query) {
        excelService.export(response, excelService.selectExportData(query));
    }

    @Log(title = "列管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody SysColumn column) {
        column.setCreateBy(SecurityUtils.getUsername());
        return toAjax(columnService.insertColumn(column));
    }

    @Log(title = "列管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody SysColumn column) {
        column.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(columnService.updateColumn(column));
    }

    @Log(title = "列管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{columnIds}")
    public AjaxResult remove(@PathVariable("columnIds") Long[] columnIds) {
        return toAjax(columnService.deleteColumnByIds(columnIds));
    }
}
