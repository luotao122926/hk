package com.hk.system.controller;

import com.hk.common.core.utils.poi.ExcelUtil;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.domain.SysPage;
import com.hk.system.service.ISysPageService;
import com.hk.system.service.excel.SysPageExcelService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/page")
public class SysPageController extends BaseController {
    @Resource
    private ISysPageService pageService;
    @Resource private SysPageExcelService excelService;

    @Resource
    private com.hk.system.convert.SysPageConvert pageConvert;

    @GetMapping("/list")
    public TableDataInfo list(@ModelAttribute("query") SysPage query) {
        startPage();
        List<SysPage> list = pageService.selectPageList(query);
        return getDataTable(list, pageConvert.toVoList(list));
    }

    @GetMapping("/optionselect")
    public AjaxResult optionselect() {
        return success(pageConvert.toVoList(pageService.selectPageAll()));
    }

    @GetMapping("/{pageId}")
    public AjaxResult getInfo(@PathVariable("pageId") Long pageId,
                              @RequestParam(value = "systemId", required = false) Long systemId) {
        return success(pageConvert.toVo(pageService.selectPageById(pageId, systemId)));
    }

    @Log(title = "页面管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, @ModelAttribute("query") SysPage query) {
        excelService.export(response, excelService.selectExportData(query));
    }

    @Log(title = "页面管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody SysPage page) {
        page.setCreateBy(SecurityUtils.getUsername());
        return toAjax(pageService.insertPage(page));
    }

    @Log(title = "页面管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody SysPage page) {
        page.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(pageService.updatePage(page));
    }

    @Log(title = "页面管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{pageIds}")
    public AjaxResult remove(@PathVariable("pageIds") Long[] pageIds) {
        return toAjax(pageService.deletePageByIds(pageIds));
    }
}
