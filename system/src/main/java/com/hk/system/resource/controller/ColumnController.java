package com.hk.system.resource.controller;

import com.hk.system.resource.domain.dto.ColumnDTO;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.auth.utils.SecurityUtils;
import com.hk.system.resource.convert.ColumnConvert;
import com.hk.system.resource.domain.Column;
import com.hk.system.resource.domain.vo.ColumnOptionVO;
import com.hk.system.resource.service.IColumnService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/column")
public class ColumnController extends BaseController {

    @Resource
    private IColumnService columnService;

    @Resource
    private ColumnConvert columnConvert;

    @PostMapping("/list")
    public TableDataInfo list(@RequestBody ColumnDTO query) {
        startPage();
        var list = columnService.selectColumnList(query);
        return getDataTable(list, columnConvert.toVoList(list));
    }

    @GetMapping("/optionSelect")
    public AjaxResult<?> optionSelect() {
        return success(columnConvert.toVoList(columnService.selectColumnAll()));
    }

    /**
     * 分页查询列下拉选项。
     *
     * @param pageNum 页码
     * @return 列下拉分页数据
     */
    @GetMapping("/options")
    public AjaxResult<?> options(@RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        var list = columnService.selectColumnList(new ColumnDTO());
        return success(getLabelValuePage(list, currentPage, item ->
                new ColumnOptionVO(item.getColumnName() + "（" + item.getColumnCode() + "）",
                        item.getId(), item.getPageId(), item.getParentId(),
                        item.getColumnCode(), item.getColumnName())));
    }

    @GetMapping("/getInfo/{columnId}")
    public AjaxResult<?> getInfo(@PathVariable("columnId") Long columnId) {
        return success(columnConvert.toVo(columnService.selectColumnById(columnId)));
    }

    @Log(title = "列管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult<?> add(@Validated @RequestBody ColumnDTO request) {
        Column column = columnConvert.toEntity(request);
        column.setCreateBy(SecurityUtils.getUsername());
        return toAjax(columnService.insertColumn(column));
    }

    @Log(title = "列管理", businessType = BusinessType.UPDATE)
    @PutMapping("/edit")
    public AjaxResult<?> edit(@Validated @RequestBody ColumnDTO request) {
        Column column = columnConvert.toEntity(request);
        column.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(columnService.updateColumn(column));
    }

    @Log(title = "列管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/remove/{columnIds}")
    public AjaxResult<?> remove(@PathVariable("columnIds") Long[] columnIds) {
        return toAjax(columnService.deleteColumnByIds(columnIds));
    }
}
