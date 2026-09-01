package com.hk.system.controller;

import com.hk.common.core.model.LabelValue;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.convert.SystemConvert;
import com.hk.system.domain.System;
import com.hk.system.api.domain.dto.SystemDTO;
import com.hk.system.domain.vo.SystemResourceTree;
import com.hk.system.service.ISystemService;
import com.hk.system.service.excel.SystemExcelService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统信息
 *
 * @author hk
 */
@RestController
@RequestMapping("/system")
public class SystemController extends BaseController {

    @Resource
    private ISystemService systemService;
    @Resource
    private SystemExcelService excelService;

    @Resource
    private SystemConvert systemConvert;

    @GetMapping("/list")
    public TableDataInfo list(SystemDTO query) {
        System system = systemConvert.toEntity(query);
        startPage();
        List<System> list = systemService.selectSystemList(system);
        return getDataTable(list, systemConvert.toVoList(list));
    }

    @Log(title = "系统管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, SystemDTO query) {
        excelService.export(response, excelService.selectExportData(systemConvert.toEntity(query)));
    }

    @GetMapping("/getInfo/{systemId}")
    public AjaxResult getInfo(@PathVariable Long systemId) {
        return success(systemConvert.toVoFromDto(systemService.selectSystemDetailById(systemId)));
    }

    @Log(title = "系统管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult add(@Validated @RequestBody SystemDTO system) {
        System entity = systemConvert.toEntity(system);
        if (!systemService.checkSystemNameUnique(entity)) {
            return error("新增系统'" + system.getSystemName() + "'失败，系统名称已存在");
        } else if (!systemService.checkSystemCodeUnique(entity)) {
            return error("新增系统'" + system.getSystemName() + "'失败，系统编码已存在");
        }
        system.setCreateBy(SecurityUtils.getUsername());
        return toAjax(systemService.insertSystem(system));
    }

    @Log(title = "系统管理", businessType = BusinessType.UPDATE)
    @PutMapping("/edit")
    public AjaxResult edit(@Validated @RequestBody SystemDTO system) {
        System entity = systemConvert.toEntity(system);
        if (!systemService.checkSystemNameUnique(entity)) {
            return error("修改系统'" + system.getSystemName() + "'失败，系统名称已存在");
        } else if (!systemService.checkSystemCodeUnique(entity)) {
            return error("修改系统'" + system.getSystemName() + "'失败，系统编码已存在");
        }
        system.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(systemService.updateSystem(system));
    }

    @Log(title = "系统管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/remove/{systemIds}")
    public AjaxResult remove(@PathVariable Long[] systemIds) {
        return toAjax(systemService.deleteSystemByIds(systemIds));
    }

    @GetMapping("/optionselect")
    public AjaxResult optionselect() {
        return success(systemConvert.toVoList(systemService.selectSystemAll()));
    }

    /**
     * 分页查询系统下拉选项。
     *
     * @param pageNum 页码
     * @return 系统下拉分页数据
     */
    @GetMapping("/options")
    public AjaxResult options(@RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<System> list = systemService.selectSystemList(new System());
        return success(getLabelValuePage(list, currentPage, item ->
                new LabelValue<>(item.getSystemName() + "（" + item.getSystemCode() + "）", item.getSystemId())));
    }

    @GetMapping("/menuList/{systemId}")
    public AjaxResult menuList(@PathVariable("systemId") Long systemId) {
        SystemResourceTree tree = systemService.selectSystemResourceTree(systemId);
        AjaxResult ajax = AjaxResult.success();
        ajax.put("checkedKeys", tree.getCheckedKeys());
        ajax.put("menus", tree.getMenus());
        return ajax;
    }
}
