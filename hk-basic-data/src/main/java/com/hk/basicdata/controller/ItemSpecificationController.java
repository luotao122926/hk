package com.hk.basicdata.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.basicdata.convert.ItemSpecificationConvert;
import com.hk.basicdata.domain.ItemSpecification;
import com.hk.basicdata.domain.dto.ItemSpecificationDTO;
import com.hk.basicdata.service.IItemSpecificationService;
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
 * 物料规格管理接口。
 *
 * @author hk
 * @date 2026-08-19 10:00:00
 */
@RestController
@RequestMapping("/itemSpecification")
public class ItemSpecificationController extends BaseController {

    /**
     * 物料规格服务。
     */
    @Resource
    private IItemSpecificationService itemSpecificationService;

    /**
     * 物料规格模型转换器。
     */
    @Resource
    private ItemSpecificationConvert itemSpecificationConvert;

    /**
     * 分页查询物料规格。
     *
     * @param query 查询条件
     * @return 分页物料规格
     */
    @GetMapping("/list")
    public TableDataInfo list(ItemSpecificationDTO query) {
        ItemSpecification itemSpecification = itemSpecificationConvert.toEntity(query);
        startPage();
        List<ItemSpecification> list = itemSpecificationService.selectItemSpecificationList(itemSpecification);
        return getDataTable(list, itemSpecificationConvert.toVoList(list));
    }

    /**
     * 查询物料规格详情。
     *
     * @param id 物料规格标识
     * @return 物料规格详情
     */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(itemSpecificationConvert.toVo(itemSpecificationService.getById(id)));
    }

    /**
     * 新增物料规格。
     *
     * @param dto 物料规格
     * @return 操作结果
     */
    @Log(title = "物料规格管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody ItemSpecificationDTO dto) {
        ItemSpecification itemSpecification = itemSpecificationConvert.toEntity(dto);
        if (!itemSpecificationService.checkSpecificationUnique(itemSpecification)) {
            return error("新增物料规格失败，相同物料的规格已存在");
        }
        itemSpecificationService.normalizeItem(itemSpecification);
        itemSpecification.setCreateBy(SecurityUtils.getUsername());
        return toAjax(itemSpecificationService.save(itemSpecification));
    }

    /**
     * 修改物料规格。
     *
     * @param dto 物料规格
     * @return 操作结果
     */
    @Log(title = "物料规格管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody ItemSpecificationDTO dto) {
        ItemSpecification itemSpecification = itemSpecificationConvert.toEntity(dto);
        if (!itemSpecificationService.checkSpecificationUnique(itemSpecification)) {
            return error("修改物料规格失败，相同物料的规格已存在");
        }
        itemSpecificationService.normalizeItem(itemSpecification);
        itemSpecification.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(itemSpecificationService.updateById(itemSpecification));
    }

    /**
     * 批量删除物料规格。
     *
     * @param ids 物料规格标识数组
     * @return 操作结果
     */
    @Log(title = "物料规格管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(itemSpecificationService.deleteItemSpecificationByIds(ids));
    }
}
