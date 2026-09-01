package com.hk.system.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.convert.ColumnConvert;
import com.hk.system.domain.Column;
import com.hk.system.domain.dto.ColumnDTO;
import com.hk.system.domain.vo.ColumnOptionVO;
import com.hk.system.service.IColumnService;
import com.hk.system.service.excel.ColumnExcelService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/column")
public class ColumnController extends BaseController {

    @Resource
    private IColumnService columnService;

    @Resource
    private ColumnExcelService excelService;

    @Resource
    private ColumnConvert columnConvert;

    @GetMapping("/list")
    public TableDataInfo list(@ModelAttribute("query") ColumnDTO query) {
        startPage();
        var list = columnService.selectColumnList(columnConvert.toEntity(query));
        return getDataTable(list, columnConvert.toVoList(list));
    }

    @GetMapping("/optionselect")
    public AjaxResult optionselect() {
        return success(columnConvert.toVoList(columnService.selectColumnAll()));
    }

    /**
     * 分页查询列下拉选项。
     *
     * @param pageNum 页码
     * @return 列下拉分页数据
     */
    @GetMapping("/options")
    public AjaxResult options(@RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        var list = columnService.selectColumnList(new Column());
        return success(getLabelValuePage(list, currentPage, item ->
                new ColumnOptionVO(item.getColumnName() + "（" + item.getColumnCode() + "）",
                        item.getColumnId(), item.getPageId(), item.getParentId(),
                        item.getColumnCode(), item.getColumnName())));
    }

    @GetMapping("/getInfo/{columnId}")
    public AjaxResult getInfo(@PathVariable("columnId") Long columnId) {
        return success(columnConvert.toVo(columnService.selectColumnById(columnId)));
    }

    @Log(title = "列管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, @ModelAttribute("query") ColumnDTO query) {
        excelService.export(response, excelService.selectExportData(columnConvert.toEntity(query)));
    }

    @Log(title = "列管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult add(@Validated @RequestBody ColumnDTO request) {
        Column column = columnConvert.toEntity(request);
        column.setCreateBy(SecurityUtils.getUsername());
        return toAjax(columnService.insertColumn(column));
    }

    @Log(title = "列管理", businessType = BusinessType.UPDATE)
    @PutMapping("/edit")
    public AjaxResult edit(@Validated @RequestBody ColumnDTO request) {
        Column column = columnConvert.toEntity(request);
        column.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(columnService.updateColumn(column));
    }

    @Log(title = "列管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/remove/{columnIds}")
    public AjaxResult remove(@PathVariable("columnIds") Long[] columnIds) {
        return toAjax(columnService.deleteColumnByIds(columnIds));
    }
}
