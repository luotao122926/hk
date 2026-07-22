package com.hk.system.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.security.annotation.RequiresPermissions;
import com.hk.system.domain.SysPageColumn;
import com.hk.system.service.ISysPageColumnService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pageColumn")
public class SysPageColumnController extends BaseController {
    @Resource
    private ISysPageColumnService pageColumnService;

    @Resource
    private com.hk.system.convert.SysPageColumnConvert pageColumnConvert;

    @RequiresPermissions("system:page:query")
    @GetMapping("/list")
    public TableDataInfo list(@ModelAttribute("query") SysPageColumn query) {
        startPage();
        var list = pageColumnService.selectPageColumnList(query);
        return getDataTable(list, pageColumnConvert.toVoList(list));
    }
}
