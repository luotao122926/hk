package com.hk.basicdata.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.model.LabelValue;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.basicdata.convert.ProductGroupConvert;
import com.hk.basicdata.domain.ProductGroup;
import com.hk.basicdata.domain.dto.ProductGroupDTO;
import com.hk.basicdata.service.IProductGroupService;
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
 * 产品组信息管理接口。
 *
 * @author hk
 * @date 2026-08-18 16:47:34
 */
@RestController
@RequestMapping("/productGroup")
public class ProductGroupController extends BaseController {

    /**
     * 产品组信息服务。
     */
    @Resource
    private IProductGroupService productGroupService;

    /**
     * 产品组信息模型转换器。
     */
    @Resource
    private ProductGroupConvert productGroupConvert;

    /**
     * 分页查询产品组信息。
     *
     * @param query 查询条件
     * @return 分页产品组信息
     */
    @GetMapping("/list")
    public TableDataInfo list(ProductGroupDTO query) {
        ProductGroup productGroup = productGroupConvert.toEntity(query);
        startPage();
        List<ProductGroup> list = productGroupService.selectProductGroupList(productGroup);
        return getDataTable(list, productGroupConvert.toVoList(list));
    }

    /**
     * 查询可选产品组。
     *
     * @return 可选产品组列表
     */
    @GetMapping("/options")
    public AjaxResult options() {
        return success(productGroupConvert.toVoList(productGroupService.selectProductGroupOptions()));
    }

    /**
     * 查询统一格式的产品组下拉选项。
     *
     * @return 产品组下拉选项
     */
    @GetMapping("/options/label-value")
    public AjaxResult labelValueOptions() {
        List<LabelValue<Long>> options = productGroupService.selectProductGroupOptions().stream()
                .map(item -> new LabelValue<>(item.getProductGroupName(), item.getId()))
                .toList();
        return success(options);
    }

    /**
     * 查询产品组详情。
     *
     * @param id 产品组标识
     * @return 产品组详情
     */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(productGroupConvert.toVo(productGroupService.getById(id)));
    }

    /**
     * 新增产品组信息。
     *
     * @param dto 产品组信息
     * @return 操作结果
     */
    @Log(title = "产品组管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody ProductGroupDTO dto) {
        ProductGroup productGroup = productGroupConvert.toEntity(dto);
        if (!productGroupService.checkProductGroupCodeUnique(productGroup)) {
            return error("新增产品组'" + productGroup.getProductGroupName() + "'失败，产品组代码已存在");
        }
        productGroup.setCreateBy(SecurityUtils.getUsername());
        return toAjax(productGroupService.save(productGroup));
    }

    /**
     * 修改产品组信息。
     *
     * @param dto 产品组信息
     * @return 操作结果
     */
    @Log(title = "产品组管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody ProductGroupDTO dto) {
        ProductGroup productGroup = productGroupConvert.toEntity(dto);
        if (!productGroupService.checkProductGroupCodeUnique(productGroup)) {
            return error("修改产品组'" + productGroup.getProductGroupName() + "'失败，产品组代码已存在");
        }
        productGroup.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(productGroupService.updateById(productGroup));
    }

    /**
     * 批量删除产品组信息。
     *
     * @param ids 产品组标识数组
     * @return 操作结果
     */
    @Log(title = "产品组管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(productGroupService.deleteProductGroupByIds(ids));
    }
}
