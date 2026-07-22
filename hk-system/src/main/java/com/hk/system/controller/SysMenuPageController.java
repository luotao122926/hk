package com.hk.system.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.security.annotation.RequiresPermissions;
import com.hk.system.domain.SysMenuPage;
import com.hk.system.service.ISysMenuPageService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/menuPage")
public class SysMenuPageController extends BaseController {
    @Resource
    private ISysMenuPageService menuPageService;

    @Resource
    private com.hk.system.convert.SysMenuPageConvert menuPageConvert;

    @RequiresPermissions("system:page:query")
    @GetMapping("/list")
    public TableDataInfo list(@ModelAttribute("query") SysMenuPage query) {
        startPage();
        var list = menuPageService.selectMenuPageList(query);
        return getDataTable(list, menuPageConvert.toVoList(list));
    }
}
