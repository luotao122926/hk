package com.hk.system.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.security.annotation.RequiresPermissions;
import com.hk.system.domain.SysPageBtn;
import com.hk.system.service.ISysPageBtnService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pageBtn")
public class SysPageBtnController extends BaseController {
    @Resource
    private ISysPageBtnService pageBtnService;

    @Resource
    private com.hk.system.convert.SysPageBtnConvert pageBtnConvert;

    @RequiresPermissions("system:page:query")
    @GetMapping("/list")
    public TableDataInfo list(@ModelAttribute("query") SysPageBtn query) {
        startPage();
        var list = pageBtnService.selectPageBtnList(query);
        return getDataTable(list, pageBtnConvert.toVoList(list));
    }
}
