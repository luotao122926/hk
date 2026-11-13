package com.hk.basicdata.material.controller;

import com.hk.basicdata.material.convert.ProductGroupSpecificationConvert;
import com.hk.basicdata.material.domain.ProductGroupSpecification;
import com.hk.basicdata.material.domain.dto.ProductGroupSpecificationDTO;
import com.hk.basicdata.material.domain.vo.ProductGroupSpecificationVO;
import com.hk.basicdata.material.service.IProductGroupSpecificationService;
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
 * 产品组规格管理接口。
 *
 * @author hk
 * @date 2026-09-09 11:00:00
 */
@RestController
@RequestMapping("/productGroupSpecification")
public class ProductGroupSpecificationController extends BaseController {

    @Resource
    private IProductGroupSpecificationService productGroupSpecificationService;
    @Resource
    private ProductGroupSpecificationConvert productGroupSpecificationConvert;

    /**
     * 分页查询产品组规格。
     *
     * @param query 查询条件
     * @return 分页产品组规格
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody ProductGroupSpecificationDTO query) {
        startPage();
        List<ProductGroupSpecificationVO> list = productGroupSpecificationService
                .selectProductGroupSpecificationList(query);
        return getDataTable(list, list);
    }

    /**
     * 查询产品组规格详情。
     *
     * @param id 产品组规格标识
     * @return 产品组规格详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<?> getInfo(@PathVariable Long id) {
        return success(productGroupSpecificationConvert.toVo(productGroupSpecificationService.getById(id)));
    }

    /**
     * 新增产品组规格。
     *
     * @param dto 产品组规格
     * @return 操作结果
     */
    @Log(title = "产品组规格管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult<?> add(@Validated @RequestBody ProductGroupSpecificationDTO dto) {
        ProductGroupSpecification specification = productGroupSpecificationConvert.toEntity(dto);
        if (!productGroupSpecificationService.checkSpecificationUnique(dto.getProductGroupId(), dto.getSpecification())) {
            return error("新增产品组规格失败，相同产品组的规格已存在");
        }
        productGroupSpecificationService.normalizeProductFamily(specification);
        specification.setCreateBy(SecurityUtils.getUsername());
        return toAjax(productGroupSpecificationService.save(specification));
    }

    /**
     * 修改产品组规格。
     *
     * @param dto 产品组规格
     * @return 操作结果
     */
    @Log(title = "产品组规格管理", businessType = BusinessType.UPDATE)
    @PutMapping("/edit")
    public AjaxResult<?> edit(@Validated @RequestBody ProductGroupSpecificationDTO dto) {
        ProductGroupSpecification specification = productGroupSpecificationConvert.toEntity(dto);
        ProductGroupSpecification original = dto.getId() == null ? null
                : productGroupSpecificationService.getById(dto.getId());
        if (original == null) {
            return error("待修改的数据不存在");
        }
        if ((!Objects.equals(original.getProductGroupId(), dto.getProductGroupId()) || !Objects.equals(original.getSpecification(), dto.getSpecification()))
                && !productGroupSpecificationService.checkSpecificationUnique(dto.getProductGroupId(), dto.getSpecification())) {
            return error("修改产品组规格失败，相同产品组的规格已存在");
        }
        productGroupSpecificationService.normalizeProductFamily(specification);
        specification.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(productGroupSpecificationService.updateById(specification));
    }

    /**
     * 批量删除产品组规格。
     *
     * @param ids 产品组规格标识数组
     * @return 操作结果
     */
    @Log(title = "产品组规格管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/remove/{ids}")
    public AjaxResult<?> remove(@PathVariable Long[] ids) {
        return toAjax(productGroupSpecificationService.deleteProductGroupSpecificationByIds(ids));
    }
}
