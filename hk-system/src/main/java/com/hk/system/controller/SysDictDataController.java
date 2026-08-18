package com.hk.system.controller;

import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.api.domain.SysDictData;
import com.hk.system.api.domain.dto.SysDictDataDTO;
import com.hk.system.service.ISysDictDataService;
import com.hk.system.service.ISysDictTypeService;
import com.hk.system.service.excel.SysDictDataExcelService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 数据字典信息
 *
 * @author hk
 */
@RestController
@RequestMapping("/dict/data")
public class SysDictDataController extends BaseController {
    @Resource
    private ISysDictDataService dictDataService;
    @Resource
    private SysDictDataExcelService excelService;

    @Resource
    private com.hk.system.api.convert.SysDictDataConvert dictDataConvert;

    @Resource
    private ISysDictTypeService dictTypeService;

    @GetMapping("/list")
    public TableDataInfo list(SysDictDataDTO query) {
        SysDictData dictData = dictDataConvert.toEntity(query);
        startPage();
        List<SysDictData> list = dictDataService.selectDictDataList(dictData);
        return getDataTable(list, dictDataConvert.toVoList(list));
    }

    @Log(title = "字典数据", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, SysDictDataDTO query) {
        excelService.export(response, excelService.selectExportData(dictDataConvert.toEntity(query)));
    }

    /**
     * 查询字典数据详细
     */
    @GetMapping(value = "/{dictCode}")
    public AjaxResult getInfo(@PathVariable Long dictCode) {
        return success(dictDataConvert.toVo(dictDataService.getById(dictCode)));
    }

    /**
     * 根据字典类型查询字典数据信息
     */
    @GetMapping(value = "/type/{dictType}")
    public AjaxResult dictType(@PathVariable String dictType) {
        List<SysDictData> data = dictTypeService.selectDictDataByType(dictType);
        if (StringUtils.isNull(data)) {
            data = new ArrayList<SysDictData>();
        }
        return success(dictDataConvert.toVoList(data));
    }

    /**
     * 新增字典数据
     */
    @Log(title = "字典数据", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody SysDictDataDTO request) {
        SysDictData dict = dictDataConvert.toEntity(request);
        dict.setCreateBy(SecurityUtils.getUsername());
        return toAjax(dictDataService.save(dict));
    }

    /**
     * 修改保存字典数据
     */
    @Log(title = "字典数据", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody SysDictDataDTO request) {
        SysDictData dict = dictDataConvert.toEntity(request);
        dict.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(dictDataService.updateById(dict));
    }

    /**
     * 删除字典数据
     */
    @Log(title = "字典数据", businessType = BusinessType.DELETE)
    @DeleteMapping("/{dictCodes}")
    public AjaxResult remove(@PathVariable Long[] dictCodes) {
        dictDataService.deleteDictDataByIds(dictCodes);
        return success();
    }
}
