package com.hk.basicdata.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.model.LabelValue;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.basicdata.convert.ItemConvert;
import com.hk.basicdata.domain.Item;
import com.hk.basicdata.domain.dto.ItemDTO;
import com.hk.basicdata.service.IItemService;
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

import java.util.List;

/**
 * 物料主数据管理接口。
 *
 * @author hk
 * @date 2026-08-18 16:58:43
 */
@RestController
@RequestMapping("/item")
public class ItemController extends BaseController {

    /**
     * 物料主数据服务。
     */
    @Resource
    private IItemService itemService;

    /**
     * 物料主数据模型转换器。
     */
    @Resource
    private ItemConvert itemConvert;

    /**
     * 分页查询物料主数据。
     *
     * @param query 查询条件
     * @return 分页物料主数据
     */
    @GetMapping("/list")
    public TableDataInfo list(ItemDTO query) {
        Item item = itemConvert.toEntity(query);
        startPage();
        List<Item> list = itemService.selectItemList(item);
        return getDataTable(list, itemConvert.toVoList(list));
    }

    /**
     * 查询可选物料。
     *
     * @return 可选物料列表
     */
    @GetMapping("/options")
    public AjaxResult options() {
        return success(itemConvert.toVoList(itemService.selectItemOptions()));
    }

    /**
     * 查询统一格式的物料下拉选项。
     *
     * @return 物料下拉选项
     */
    @GetMapping("/options/label-value")
    public AjaxResult labelValueOptions() {
        List<LabelValue<Long>> options = itemService.selectItemOptions().stream()
                .map(item -> new LabelValue<>(item.getMaterialName(), item.getId()))
                .toList();
        return success(options);
    }

    /**
     * 查询物料主数据详情。
     *
     * @param id 物料标识
     * @return 物料主数据详情
     */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(itemConvert.toVo(itemService.getById(id)));
    }

    /**
     * 新增物料主数据。
     *
     * @param dto 物料主数据
     * @return 操作结果
     */
    @Log(title = "物料主数据管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody ItemDTO dto) {
        Item item = itemConvert.toEntity(dto);
        if (!itemService.checkMaterialCodeUnique(item)) {
            return error("新增物料'" + item.getMaterialName() + "'失败，物料代码已存在");
        }
        itemService.normalizeProductGroup(item);
        item.setCreateBy(SecurityUtils.getUsername());
        return toAjax(itemService.save(item));
    }

    /**
     * 修改物料主数据。
     *
     * @param dto 物料主数据
     * @return 操作结果
     */
    @Log(title = "物料主数据管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody ItemDTO dto) {
        Item item = itemConvert.toEntity(dto);
        if (!itemService.checkMaterialCodeUnique(item)) {
            return error("修改物料'" + item.getMaterialName() + "'失败，物料代码已存在");
        }
        itemService.normalizeProductGroup(item);
        item.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(itemService.updateById(item));
    }

    /**
     * 批量删除物料主数据。
     *
     * @param ids 物料标识数组
     * @return 操作结果
     */
    @Log(title = "物料主数据管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(itemService.deleteItemByIds(ids));
    }
}
