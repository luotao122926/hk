package com.hk.system.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.system.domain.dto.MenuPageDTO;
import com.hk.system.service.IMenuPageService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/menuPage")
public class MenuPageController extends BaseController {
    @Resource
    private IMenuPageService menuPageService;

    @Resource
    private com.hk.system.convert.MenuPageConvert menuPageConvert;

    @GetMapping("/list")
    public TableDataInfo list(@ModelAttribute("query") MenuPageDTO query) {
        startPage();
        var list = menuPageService.selectMenuPageList(menuPageConvert.toEntity(query));
        return getDataTable(list, menuPageConvert.toVoList(list));
    }
}
