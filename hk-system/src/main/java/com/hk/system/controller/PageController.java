package com.hk.system.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.model.LabelValue;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.domain.MenuPage;
import com.hk.system.domain.Page;
import com.hk.system.domain.dto.PageCopyDTO;
import com.hk.system.domain.dto.PageDTO;
import com.hk.system.domain.vo.PageVO;
import com.hk.system.service.IPageService;
import com.hk.system.service.excel.PageExcelService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 页面管理控制器。
 *
 * @author hk
 * @date 2026-08-03 13:20:00
 */
@RestController
@RequestMapping("/page")
public class PageController extends BaseController {
    @Resource
    private IPageService pageService;
    @Resource
    private PageExcelService excelService;

    @Resource
    private com.hk.system.convert.PageConvert pageConvert;

    /**
     * 分页查询页面列表。
     *
     * @param request 页面查询条件
     * @param systemId 系统标识
     * @return 页面分页数据
     */
    @GetMapping("/list")
    public TableDataInfo list(@ModelAttribute("query") PageDTO request,
                              @RequestParam(value = "systemId", required = false) Long systemId) {
        Page query = pageConvert.toEntity(request);
        query.getParams().put("systemId", systemId);
        startPage();
        List<Page> list = pageService.selectPageList(query);
        return getDataTable(list, pageConvert.toVoList(list));
    }

    /**
     * 按系统和菜单查询页面下拉选项。
     *
     * @param systemId 系统标识
     * @param menuId 菜单标识
     * @return 页面下拉选项
     */
    @GetMapping("/optionselect")
    public AjaxResult optionselect(@RequestParam(value = "systemId", required = false) Long systemId,
                                   @RequestParam(value = "menuId", required = false) Long menuId) {
        return success(pageConvert.toVoList(pageService.selectPageOptions(systemId, menuId)));
    }

    /**
     * 分页查询页面下拉选项。
     *
     * @param systemId 系统标识
     * @param menuId 菜单标识
     * @param pageNum 页码
     * @return 页面下拉分页数据
     */
    @GetMapping("/options")
    public AjaxResult options(@RequestParam(value = "systemId", required = false) Long systemId,
                          @RequestParam(value = "menuId", required = false) Long menuId,
                          @RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<Page> list = pageService.selectPageOptions(systemId, menuId);
        return success(getLabelValuePage(list, currentPage,
                item -> new LabelValue<>(item.getPageName(), item.getPageId())));
    }

    /**
     * 查询页面详情及其菜单关联。
     *
     * @param pageId 页面标识
     * @param systemId 系统标识
     * @return 页面详情
     */
    @GetMapping("/{pageId}")
    public AjaxResult getInfo(@PathVariable("pageId") Long pageId,
                              @RequestParam(value = "systemId", required = false) Long systemId) {
        Page page = pageService.selectPageById(pageId, systemId);
        PageVO pageVo = pageConvert.toVo(page);
        if (pageVo != null) {
            MenuPage relation = pageService.selectPageRelation(pageId, systemId);
            if (relation != null) {
                pageVo.setSystemId(relation.getSystemId());
                pageVo.setMenuId(relation.getMenuId());
            }
        }
        return success(pageVo);
    }

    /**
     * 导出符合查询条件的页面数据。
     *
     * @param response HTTP 响应
     * @param request 页面查询条件
     * @param systemId 系统标识
     */
    @Log(title = "页面管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, @ModelAttribute("query") PageDTO request,
                       @RequestParam(value = "systemId", required = false) Long systemId) {
        Page query = pageConvert.toEntity(request);
        query.getParams().put("systemId", systemId);
        excelService.export(response, excelService.selectExportData(query));
    }

    /**
     * 新增页面并建立系统菜单关联。
     *
     * @param page 页面信息
     * @return 操作结果
     */
    @Log(title = "页面管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody PageDTO page) {
        Page entity = pageConvert.toEntity(page);
        entity.setCreateBy(SecurityUtils.getUsername());
        return toAjax(pageService.insertPageWithMenu(entity, page.getSystemId(), page.getMenuId()));
    }

    /**
     * 修改页面并更新系统菜单关联。
     *
     * @param page 页面信息
     * @return 操作结果
     */
    @Log(title = "页面管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody PageDTO page) {
        Page entity = pageConvert.toEntity(page);
        entity.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(pageService.updatePageWithMenu(entity, page.getSystemId(), page.getMenuId()));
    }

    /**
     * 将页面子树关联到目标系统菜单。
     *
     * @param pageId 来源页面标识
     * @param request 复制请求信息
     * @return 复制结果
     */
    @Log(title = "页面复制", businessType = BusinessType.INSERT)
    @PostMapping("/{pageId}/copy")
    public AjaxResult copy(@PathVariable Long pageId, @Validated @RequestBody PageCopyDTO request) {
        pageService.copyPageToMenu(pageId, request.getSourceSystemId(), request.getTargetSystemId(),
                request.getTargetMenuId());
        return success("页面关联复制成功");
    }

    @Log(title = "页面管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{pageIds}")
    public AjaxResult remove(@PathVariable("pageIds") Long[] pageIds) {
        return toAjax(pageService.deletePageByIds(pageIds));
    }
}
