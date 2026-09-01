package com.hk.system.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.domain.DictType;
import com.hk.system.api.domain.dto.DictTypeDTO;
import com.hk.system.service.IDictTypeService;
import com.hk.system.domain.vo.DictTypeOptionVO;
import com.hk.system.service.excel.DictTypeExcelService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 数据字典信息
 *
 * @author hk
 */
@RestController
@RequestMapping("/dict/type")
public class DictTypeController extends BaseController {

    @Resource
    private IDictTypeService dictTypeService;
    @Resource
    private DictTypeExcelService excelService;

    @Resource
    private com.hk.system.convert.DictTypeConvert dictTypeConvert;

    @GetMapping("/list")
    public TableDataInfo list(DictTypeDTO query) {
        DictType dictType = dictTypeConvert.toEntity(query);
        startPage();
        List<DictType> list = dictTypeService.selectDictTypeList(dictType);
        return getDataTable(list, dictTypeConvert.toVoList(list));
    }

    @Log(title = "字典类型", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DictTypeDTO query) {
        excelService.export(response, excelService.selectExportData(dictTypeConvert.toEntity(query)));
    }

    /**
     * 查询字典类型详细
     */
    @GetMapping(value = "/getInfo/{dictId}")
    public AjaxResult getInfo(@PathVariable Long dictId) {
        return success(dictTypeConvert.toVo(dictTypeService.getById(dictId)));
    }

    /**
     * 新增字典类型
     */
    @Log(title = "字典类型", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult add(@Validated @RequestBody DictTypeDTO request) {
        DictType dict = dictTypeConvert.toEntity(request);
        if (!dictTypeService.checkDictTypeUnique(dict)) {
            return error("新增字典'" + dict.getDictName() + "'失败，字典类型已存在");
        }
        dict.setCreateBy(SecurityUtils.getUsername());
        return toAjax(dictTypeService.save(dict));
    }

    /**
     * 修改字典类型
     */
    @Log(title = "字典类型", businessType = BusinessType.UPDATE)
    @PutMapping("/edit")
    public AjaxResult edit(@Validated @RequestBody DictTypeDTO request) {
        DictType dict = dictTypeConvert.toEntity(request);
        if (!dictTypeService.checkDictTypeUnique(dict)) {
            return error("修改字典'" + dict.getDictName() + "'失败，字典类型已存在");
        }
        dict.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(dictTypeService.updateById(dict));
    }

    /**
     * 删除字典类型
     */
    @Log(title = "字典类型", businessType = BusinessType.DELETE)
    @DeleteMapping("/remove/{dictIds}")
    public AjaxResult remove(@PathVariable Long[] dictIds) {
        dictTypeService.deleteDictTypeByIds(dictIds);
        return success();
    }

    /**
     * 刷新字典缓存
     */
    @Log(title = "字典类型", businessType = BusinessType.CLEAN)
    @DeleteMapping("/refreshCache")
    public AjaxResult refreshCache() {
        dictTypeService.resetDictCache();
        return success();
    }

    /**
     * 获取字典选择框列表
     */
    @GetMapping("/optionselect")
    public AjaxResult optionselect() {
        List<DictType> dictTypes = dictTypeService.selectDictTypeAll();
        return success(dictTypeConvert.toVoList(dictTypes));
    }

    /**
     * 分页查询字典类型下拉选项。
     *
     * @param query   字典类型查询条件
     * @param pageNum 页码
     * @return 字典类型下拉分页数据
     */
    @GetMapping("/options")
    public AjaxResult options(DictTypeDTO query, @RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<DictType> list = dictTypeService.selectDictTypeList(dictTypeConvert.toEntity(query));
        return success(getLabelValuePage(list, currentPage, item ->
                new DictTypeOptionVO(item.getDictName() + "（" + item.getDictType() + "）",
                        item.getDictId(), item.getDictName(), item.getDictType())));
    }
}
