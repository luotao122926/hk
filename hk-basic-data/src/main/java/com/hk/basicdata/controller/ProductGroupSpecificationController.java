package com.hk.basicdata.controller;

import com.hk.basicdata.convert.ProductGroupSpecificationConvert;
import com.hk.basicdata.domain.ProductGroupSpecification;
import com.hk.basicdata.domain.dto.ProductGroupSpecificationDTO;
import com.hk.basicdata.service.IProductGroupSpecificationService;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 产品组规格管理接口。
 *
 * @author hk
 * @date 2026-08-19 09:35:00
 */
@RestController
@RequestMapping("/productGroupSpecification")
public class ProductGroupSpecificationController extends BaseController {

    /**
     * 产品组规格服务。
     */
    @Resource
    private IProductGroupSpecificationService productGroupSpecificationService;

    /**
     * 产品组规格模型转换器。
     */
    @Resource
    private ProductGroupSpecificationConvert productGroupSpecificationConvert;

    /**
     * 分页查询产品组规格。
     *
     * @param query 查询条件
     * @return 分页产品组规格
     */
    @GetMapping("/list")
    public TableDataInfo list(ProductGroupSpecificationDTO query) {
        ProductGroupSpecification specification = productGroupSpecificationConvert.toEntity(query);
        startPage();
        List<ProductGroupSpecification> list = productGroupSpecificationService
                .selectProductGroupSpecificationList(specification);
        return getDataTable(list, productGroupSpecificationConvert.toVoList(list));
    }

    /**
     * 查询产品组规格详情。
     *
     * @param id 产品组规格标识
     * @return 产品组规格详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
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
    public AjaxResult add(@Validated @RequestBody ProductGroupSpecificationDTO dto) {
        ProductGroupSpecification specification = productGroupSpecificationConvert.toEntity(dto);
        if (!productGroupSpecificationService.checkSpecificationUnique(specification)) {
            return error("新增产品组规格失败，相同产品组的规格已存在");
        }
        productGroupSpecificationService.normalizeProductGroup(specification);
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
    public AjaxResult edit(@Validated @RequestBody ProductGroupSpecificationDTO dto) {
        ProductGroupSpecification specification = productGroupSpecificationConvert.toEntity(dto);
        if (!productGroupSpecificationService.checkSpecificationUnique(specification)) {
            return error("修改产品组规格失败，相同产品组的规格已存在");
        }
        productGroupSpecificationService.normalizeProductGroup(specification);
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
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(productGroupSpecificationService.deleteProductGroupSpecificationByIds(ids));
    }
}
