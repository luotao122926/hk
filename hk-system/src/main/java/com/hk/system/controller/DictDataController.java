package com.hk.system.controller;

import com.hk.common.core.model.LabelValue;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.api.domain.dto.DictDataDTO;
import com.hk.system.domain.DictData;
import com.hk.system.service.IDictDataService;
import com.hk.system.service.IDictTypeService;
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
public class DictDataController extends BaseController {
    @Resource
    private IDictDataService dictDataService;

    @Resource
    private com.hk.system.convert.DictDataConvert dictDataConvert;

    @Resource
    private IDictTypeService dictTypeService;

    @GetMapping("/list")
    public TableDataInfo list(DictDataDTO query) {
        DictData dictData = dictDataConvert.toEntity(query);
        startPage();
        List<DictData> list = dictDataService.selectDictDataList(dictData);
        return getDataTable(list, dictDataConvert.toVoList(list));
    }

    /**
     * 查询字典数据详细
     */
    @GetMapping(value = "/getInfo/{dictCode}")
    public AjaxResult<Object> getInfo(@PathVariable Long dictCode) {
        return success(dictDataConvert.toVo(dictDataService.getById(dictCode)));
    }

    /**
     * 根据字典类型查询字典数据信息
     */
    @GetMapping(value = "/dictType/{dictType}")
    public AjaxResult<Object> dictType(@PathVariable String dictType) {
        List<DictData> data = dictTypeService.selectDictDataByType(dictType);
        if (StringUtils.isNull(data)) {
            data = new ArrayList<DictData>();
        }
        return success(dictDataConvert.toVoList(data));
    }

    /**
     * 查询指定字典类型的启用下拉选项。
     *
     * @param dictType 字典类型编码
     * @return 字典下拉选项
     */
    @GetMapping(value = "/options/{dictType}")
    public AjaxResult<List<LabelValue<String>>> options(@PathVariable String dictType) {
        List<DictData> data = dictTypeService.selectDictDataByType(dictType);
        if (StringUtils.isNull(data)) {
            data = new ArrayList<>();
        }
        List<LabelValue<String>> options = data.stream()
                .map(item -> new LabelValue<>(item.getDictLabel(), item.getDictValue()))
                .toList();
        return AjaxResult.success(options);
    }

    /**
     * 新增字典数据
     */
    @Log(title = "字典数据", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult<Object> add(@Validated @RequestBody DictDataDTO request) {
        DictData dict = dictDataConvert.toEntity(request);
        dict.setCreateBy(SecurityUtils.getUsername());
        return toAjax(dictDataService.save(dict));
    }

    /**
     * 修改保存字典数据
     */
    @Log(title = "字典数据", businessType = BusinessType.UPDATE)
    @PutMapping("/edit")
    public AjaxResult<Object> edit(@Validated @RequestBody DictDataDTO request) {
        DictData dict = dictDataConvert.toEntity(request);
        dict.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(dictDataService.updateById(dict));
    }

    /**
     * 删除字典数据
     */
    @Log(title = "字典数据", businessType = BusinessType.DELETE)
    @DeleteMapping("/remove/{dictCodes}")
    public AjaxResult<Object> remove(@PathVariable Long[] dictCodes) {
        dictDataService.deleteDictDataByIds(dictCodes);
        return success();
    }
}
