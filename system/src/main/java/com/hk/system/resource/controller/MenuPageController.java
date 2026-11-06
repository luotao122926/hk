package com.hk.system.resource.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.system.resource.domain.dto.MenuPageDTO;
import com.hk.system.resource.service.IMenuPageService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/menuPage")
public class MenuPageController extends BaseController {
    @Resource
    private IMenuPageService menuPageService;

    @Resource
    private com.hk.system.resource.convert.MenuPageConvert menuPageConvert;

    @PostMapping("/list")
    public TableDataInfo list(@RequestBody MenuPageDTO query) {
        startPage();
        var list = menuPageService.selectMenuPageList(menuPageConvert.toEntity(query));
        return getDataTable(list, menuPageConvert.toVoList(list));
    }
}
