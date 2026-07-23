package com.hk.system.controller;

import com.hk.common.core.utils.poi.ExcelUtil;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.convert.SysBtnConvert;
import com.hk.system.domain.SysBtn;
import com.hk.system.service.ISysBtnService;
import com.hk.system.service.excel.SysBtnExcelService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/btn")
public class SysBtnController extends BaseController {

    @Resource
    private ISysBtnService btnService;
    @Resource private SysBtnExcelService excelService;

    @Resource
    private SysBtnConvert btnConvert;

    @GetMapping("/list")
    public TableDataInfo list(@ModelAttribute("query") SysBtn query) {
        startPage();
        var list = btnService.selectBtnList(query);
        return getDataTable(list, btnConvert.toVoList(list));
    }

    @GetMapping("/optionselect")
    public AjaxResult optionselect() {
        return success(btnConvert.toVoList(btnService.selectBtnAll()));
    }

    @GetMapping("/{btnId}")
    public AjaxResult getInfo(@PathVariable Long btnId) {
        return success(btnConvert.toVo(btnService.selectBtnById(btnId)));
    }

    @Log(title = "按钮管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, @ModelAttribute("query") SysBtn query) {
        excelService.export(response, excelService.selectExportData(query));
    }

    @Log(title = "按钮管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody SysBtn btn) {
        btn.setCreateBy(SecurityUtils.getUsername());
        return toAjax(btnService.insertBtn(btn));
    }

    @Log(title = "按钮管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody SysBtn btn) {
        btn.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(btnService.updateBtn(btn));
    }

    @Log(title = "按钮管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{btnIds}")
    public AjaxResult remove(@PathVariable("btnIds") Long[] btnIds) {
        return toAjax(btnService.deleteBtnByIds(btnIds));
    }
}
