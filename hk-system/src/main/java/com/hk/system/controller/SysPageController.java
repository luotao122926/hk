package com.hk.system.controller;

import com.hk.common.core.utils.poi.ExcelUtil;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.annotation.RequiresPermissions;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.domain.SysPage;
import com.hk.system.service.ISysPageService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/page")
public class SysPageController extends BaseController {
    @Resource private ISysPageService pageService;
    @Resource private com.hk.system.convert.SysPageConvert pageConvert;

    @RequiresPermissions("system:page:list")
    @GetMapping("/list")
    public TableDataInfo list(@ModelAttribute("query") SysPage query) {
        startPage();
        List<SysPage> list = pageService.selectPageList(query);
        return getDataTable(list, pageConvert.toVo(list));
    }

    @RequiresPermissions("system:page:query")
    @GetMapping("/optionselect")
    public AjaxResult optionselect() { return success(pageConvert.toVo(pageService.selectPageAll())); }

    @RequiresPermissions("system:page:query")
    @GetMapping("/{pageId}")
    public AjaxResult getInfo(@PathVariable("pageId") Long pageId,
            @RequestParam(value = "systemId", required = false) Long systemId) {
        return success(pageConvert.toVo(pageService.selectPageById(pageId, systemId)));
    }

    @Log(title = "页面管理", businessType = BusinessType.EXPORT)
    @RequiresPermissions("system:page:export")
    @PostMapping("/export")
    public void export(HttpServletResponse response, @ModelAttribute("query") SysPage query) {
        new ExcelUtil<>(SysPage.class).exportExcel(response, pageService.selectPageList(query), "页面数据");
    }

    @Log(title = "页面管理", businessType = BusinessType.INSERT)
    @RequiresPermissions("system:page:add")
    @PostMapping
    public AjaxResult add(@Validated @RequestBody SysPage page) {
        page.setCreateBy(SecurityUtils.getUsername());
        return toAjax(pageService.insertPage(page));
    }

    @Log(title = "页面管理", businessType = BusinessType.UPDATE)
    @RequiresPermissions("system:page:edit")
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody SysPage page) {
        page.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(pageService.updatePage(page));
    }

    @Log(title = "页面管理", businessType = BusinessType.DELETE)
    @RequiresPermissions("system:page:remove")
    @DeleteMapping("/{pageIds}")
    public AjaxResult remove(@PathVariable("pageIds") Long[] pageIds) {
        return toAjax(pageService.deletePageByIds(pageIds));
    }
}
