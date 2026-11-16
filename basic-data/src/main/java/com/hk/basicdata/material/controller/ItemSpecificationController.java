package com.hk.basicdata.material.controller;

import com.hk.basicdata.material.convert.ItemSpecificationConvert;
import com.hk.basicdata.material.domain.ItemSpecification;
import com.hk.basicdata.material.domain.dto.ItemSpecificationDTO;
import com.hk.basicdata.material.domain.vo.ItemSpecificationVO;
import com.hk.basicdata.material.service.IItemSpecificationService;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.auth.utils.SecurityUtils;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

/**
 * 物料规格管理接口。
 *
 * @author hk
 * @date 2026-09-09 11:00:00
 */
@RestController
@RequestMapping("/itemSpecification")
public class ItemSpecificationController extends BaseController {

    @Resource
    private IItemSpecificationService itemSpecificationService;

    @Resource
    private ItemSpecificationConvert itemSpecificationConvert;

    /**
     * 分页查询物料规格。
     *
     * @param query 查询条件
     * @return 分页物料规格
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody ItemSpecificationDTO query) {
        startPage();
        List<ItemSpecificationVO> list = itemSpecificationService.selectItemSpecificationList(query);
        return getDataTable(list, list);
    }

    /**
     * 查询物料规格详情。
     *
     * @param id 物料规格标识
     * @return 物料规格详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<?> getInfo(@PathVariable Long id) {
        return success(itemSpecificationConvert.toVo(itemSpecificationService.getById(id)));
    }

    /**
     * 新增物料规格。
     *
     * @param dto 物料规格
     * @return 操作结果
     */
    @Log(title = "物料规格管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult<?> add(@Validated @RequestBody ItemSpecificationDTO dto) {
        ItemSpecification itemSpecification = itemSpecificationConvert.toEntity(dto);
        if (!itemSpecificationService.checkSpecificationUnique(dto.getItemId(), dto.getSpecification())) {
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
    @PutMapping("/edit")
    public AjaxResult<?> edit(@Validated @RequestBody ItemSpecificationDTO dto) {
        ItemSpecification itemSpecification = itemSpecificationConvert.toEntity(dto);
        ItemSpecification original = dto.getId() == null ? null
                : itemSpecificationService.getById(dto.getId());
        if (original == null) {
            return error("待修改的数据不存在");
        }
        if ((!Objects.equals(original.getItemId(), dto.getItemId()) || !Objects.equals(original.getSpecification(), dto.getSpecification()))
                && !itemSpecificationService.checkSpecificationUnique(dto.getItemId(), dto.getSpecification())) {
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
    @DeleteMapping("/remove/{ids}")
    public AjaxResult<?> remove(@PathVariable Long[] ids) {
        return toAjax(itemSpecificationService.deleteItemSpecificationByIds(ids));
    }
}
