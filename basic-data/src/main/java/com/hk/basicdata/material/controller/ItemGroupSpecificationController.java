package com.hk.basicdata.material.controller;

import com.hk.basicdata.material.convert.ItemGroupSpecificationConvert;
import com.hk.basicdata.material.domain.ItemGroupSpecification;
import com.hk.basicdata.material.domain.dto.ItemGroupSpecificationDTO;
import com.hk.basicdata.material.domain.vo.ItemGroupSpecificationVO;
import com.hk.basicdata.material.service.IItemGroupSpecificationService;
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
 * 物料组规格管理接口。
 *
 * @author hk
 * @date 2026-09-09 11:00:00
 */
@RestController
@RequestMapping("/itemGroupSpecification")
public class ItemGroupSpecificationController extends BaseController {

    @Resource
    private IItemGroupSpecificationService itemGroupSpecificationService;

    @Resource
    private ItemGroupSpecificationConvert itemGroupSpecificationConvert;

    /**
     * 分页查询物料组规格。
     *
     * @param query 查询条件
     * @return 分页物料组规格
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody ItemGroupSpecificationDTO query) {
        startPage();
        List<ItemGroupSpecificationVO> list = itemGroupSpecificationService
                .selectItemGroupSpecificationList(query);
        return getDataTable(list, list);
    }

    /**
     * 查询物料组规格详情。
     *
     * @param id 物料组规格标识
     * @return 物料组规格详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<?> getInfo(@PathVariable Long id) {
        return success(itemGroupSpecificationConvert.toVo(itemGroupSpecificationService.getById(id)));
    }

    /**
     * 新增物料组规格。
     *
     * @param dto 物料组规格
     * @return 操作结果
     */
    @Log(title = "物料组规格管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult<?> add(@Validated @RequestBody ItemGroupSpecificationDTO dto) {
        ItemGroupSpecification specification = itemGroupSpecificationConvert.toEntity(dto);
        if (!itemGroupSpecificationService.checkSpecificationUnique(dto.getItemGroupId(), dto.getSpecification())) {
            return error("新增物料组规格失败，相同物料组的规格已存在");
        }
        itemGroupSpecificationService.normalizeItemFamily(specification);
        specification.setCreateBy(SecurityUtils.getUsername());
        return toAjax(itemGroupSpecificationService.save(specification));
    }

    /**
     * 修改物料组规格。
     *
     * @param dto 物料组规格
     * @return 操作结果
     */
    @Log(title = "物料组规格管理", businessType = BusinessType.UPDATE)
    @PutMapping("/edit")
    public AjaxResult<?> edit(@Validated @RequestBody ItemGroupSpecificationDTO dto) {
        ItemGroupSpecification specification = itemGroupSpecificationConvert.toEntity(dto);
        ItemGroupSpecification original = dto.getId() == null ? null
                : itemGroupSpecificationService.getById(dto.getId());
        if (original == null) {
            return error("待修改的数据不存在");
        }
        if ((!Objects.equals(original.getItemGroupId(), dto.getItemGroupId()) || !Objects.equals(original.getSpecification(), dto.getSpecification()))
                && !itemGroupSpecificationService.checkSpecificationUnique(dto.getItemGroupId(), dto.getSpecification())) {
            return error("修改物料组规格失败，相同物料组的规格已存在");
        }
        itemGroupSpecificationService.normalizeItemFamily(specification);
        specification.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(itemGroupSpecificationService.updateById(specification));
    }

    /**
     * 批量删除物料组规格。
     *
     * @param ids 物料组规格标识数组
     * @return 操作结果
     */
    @Log(title = "物料组规格管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/remove/{ids}")
    public AjaxResult<?> remove(@PathVariable Long[] ids) {
        return toAjax(itemGroupSpecificationService.deleteItemGroupSpecificationByIds(ids));
    }
}
