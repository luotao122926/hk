package com.hk.system.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.system.domain.dto.PageBtnDTO;
import com.hk.system.service.IPageBtnService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pageBtn")
public class PageBtnController extends BaseController {
    @Resource
    private IPageBtnService pageBtnService;

    @Resource
    private com.hk.system.convert.PageBtnConvert pageBtnConvert;

    @PostMapping("/list")
    public TableDataInfo list(@RequestBody PageBtnDTO query) {
        startPage();
        var list = pageBtnService.selectPageBtnList(pageBtnConvert.toEntity(query));
        return getDataTable(list, pageBtnConvert.toVoList(list));
    }
}
