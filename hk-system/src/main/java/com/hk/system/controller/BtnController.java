package com.hk.system.controller;

import com.hk.common.core.model.LabelValue;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.convert.BtnConvert;
import com.hk.system.domain.Btn;
import com.hk.system.domain.dto.BtnDTO;
import com.hk.system.service.IBtnService;
import com.hk.system.service.excel.BtnExcelService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/btn")
public class BtnController extends BaseController {

    @Resource
    private IBtnService btnService;
    @Resource
    private BtnExcelService excelService;

    @Resource
    private BtnConvert btnConvert;

    @GetMapping("/list")
    public TableDataInfo list(@ModelAttribute("query") BtnDTO query) {
        startPage();
        var list = btnService.selectBtnList(btnConvert.toEntity(query));
        return getDataTable(list, btnConvert.toVoList(list));
    }

    @GetMapping("/optionselect")
    public AjaxResult optionselect() {
        return success(btnConvert.toVoList(btnService.selectBtnAll()));
    }

    /**
     * 分页查询按钮下拉选项。
     *
     * @param pageNum 页码
     * @return 按钮下拉分页数据
     */
    @GetMapping("/options")
    public AjaxResult options(@RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        var list = btnService.selectBtnList(new Btn());
        return success(getLabelValuePage(list, currentPage,
                item -> new LabelValue<>(item.getBtnName(), item.getBtnId())));
    }

    @GetMapping("/getInfo/{btnId}")
    public AjaxResult getInfo(@PathVariable Long btnId) {
        return success(btnConvert.toVo(btnService.selectBtnById(btnId)));
    }

    @Log(title = "按钮管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, @ModelAttribute("query") BtnDTO query) {
        excelService.export(response, excelService.selectExportData(btnConvert.toEntity(query)));
    }

    @Log(title = "按钮管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult add(@Validated @RequestBody BtnDTO request) {
        Btn btn = btnConvert.toEntity(request);
        btn.setCreateBy(SecurityUtils.getUsername());
        return toAjax(btnService.insertBtn(btn));
    }

    @Log(title = "按钮管理", businessType = BusinessType.UPDATE)
    @PutMapping("/edit")
    public AjaxResult edit(@Validated @RequestBody BtnDTO request) {
        Btn btn = btnConvert.toEntity(request);
        btn.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(btnService.updateBtn(btn));
    }

    @Log(title = "按钮管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/remove/{btnIds}")
    public AjaxResult remove(@PathVariable Long[] btnIds) {
        return toAjax(btnService.deleteBtnByIds(btnIds));
    }
}
