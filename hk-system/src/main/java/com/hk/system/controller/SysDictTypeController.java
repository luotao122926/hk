package com.hk.system.controller;

import java.util.List;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.hk.common.core.utils.poi.ExcelUtil;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.annotation.RequiresPermissions;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.api.domain.SysDictType;
import com.hk.system.service.ISysDictTypeService;

/**
 * 鏁版嵁瀛楀吀淇℃伅
 *
 * @author hk
 */
@RestController
@RequestMapping("/dict/type")
public class SysDictTypeController extends BaseController {
    @Resource
    private ISysDictTypeService dictTypeService;

    @RequiresPermissions("hk-system:dict:list")
    @GetMapping("/list")
    public TableDataInfo list(SysDictType dictType) {
        startPage();
        List<SysDictType> list = dictTypeService.selectDictTypeList(dictType);
        return getDataTable(list);
    }

    @Log(title = "瀛楀吀绫诲瀷", businessType = BusinessType.EXPORT)
    @RequiresPermissions("hk-system:dict:export")
    @PostMapping("/export")
    public void export(HttpServletResponse response, SysDictType dictType) {
        List<SysDictType> list = dictTypeService.selectDictTypeList(dictType);
        ExcelUtil<SysDictType> util = new ExcelUtil<SysDictType>(SysDictType.class);
        util.exportExcel(response, list, "瀛楀吀绫诲瀷");
    }

    /**
     * 鏌ヨ瀛楀吀绫诲瀷璇︾粏
     */
    @RequiresPermissions("hk-system:dict:query")
    @GetMapping(value = "/{dictId}")
    public AjaxResult getInfo(@PathVariable Long dictId) {
        return success(dictTypeService.getById(dictId));
    }

    /**
     * 鏂板瀛楀吀绫诲瀷
     */
    @RequiresPermissions("hk-system:dict:add")
    @Log(title = "瀛楀吀绫诲瀷", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody SysDictType dict) {
        if (!dictTypeService.checkDictTypeUnique(dict)) {
            return error("鏂板瀛楀吀'" + dict.getDictName() + "'澶辫触锛屽瓧鍏哥被鍨嬪凡瀛樺湪");
        }
        dict.setCreateBy(SecurityUtils.getUsername());
        return toAjax(dictTypeService.save(dict));
    }

    /**
     * 淇敼瀛楀吀绫诲瀷
     */
    @RequiresPermissions("hk-system:dict:edit")
    @Log(title = "瀛楀吀绫诲瀷", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody SysDictType dict) {
        if (!dictTypeService.checkDictTypeUnique(dict)) {
            return error("淇敼瀛楀吀'" + dict.getDictName() + "'澶辫触锛屽瓧鍏哥被鍨嬪凡瀛樺湪");
        }
        dict.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(dictTypeService.updateById(dict));
    }

    /**
     * 鍒犻櫎瀛楀吀绫诲瀷
     */
    @RequiresPermissions("hk-system:dict:remove")
    @Log(title = "瀛楀吀绫诲瀷", businessType = BusinessType.DELETE)
    @DeleteMapping("/{dictIds}")
    public AjaxResult remove(@PathVariable Long[] dictIds) {
        dictTypeService.deleteDictTypeByIds(dictIds);
        return success();
    }

    /**
     * 鍒锋柊瀛楀吀缂撳瓨
     */
    @RequiresPermissions("hk-system:dict:remove")
    @Log(title = "瀛楀吀绫诲瀷", businessType = BusinessType.CLEAN)
    @DeleteMapping("/refreshCache")
    public AjaxResult refreshCache() {
        dictTypeService.resetDictCache();
        return success();
    }

    /**
     * 鑾峰彇瀛楀吀閫夋嫨妗嗗垪琛?
     */
    @GetMapping("/optionselect")
    public AjaxResult optionselect() {
        List<SysDictType> dictTypes = dictTypeService.selectDictTypeAll();
        return success(dictTypes);
    }
}

