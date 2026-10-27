package com.hk.basicdata.controller;

import com.hk.basicdata.convert.ProductGroupConvert;
import com.hk.basicdata.domain.ProductGroup;
import com.hk.basicdata.domain.dto.ProductGroupDTO;
import com.hk.basicdata.domain.vo.ProductGroupVO;
import com.hk.basicdata.service.IProductGroupService;
import com.hk.common.core.model.LabelValue;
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
import java.util.Objects;

/**
 * 产品组管理接口。
 *
 * @author hk
 * @date 2026-09-09 11:00:00
 */
@RestController
@RequestMapping("/productGroup")
public class ProductGroupController extends BaseController {

    @Resource
    private IProductGroupService productGroupService;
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
        startPage();
        List<ProductGroupVO> list = productGroupService.selectProductGroupList(query);
        return getDataTable(list, list);
    }

    /**
     * 查询可选产品组。
     *
     * @return 可选产品组列表
     */
    @GetMapping("/options")
    public AjaxResult<?> options() {
        return success(productGroupService.selectProductGroupOptions());
    }

    /**
     * 分页查询统一格式的产品组下拉选项，每页十条。
     *
     * @param pageNum 页码
     * @return 产品组下拉选项
     */
    @GetMapping("/labelValueOptions")
    public AjaxResult<?> labelValueOptions(@RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<ProductGroupVO> options = productGroupService.selectProductGroupOptions();
        return success(getLabelValuePage(options, currentPage,
                item -> new LabelValue<>(item.getProductGroupName(), String.valueOf(item.getId()))));
    }

    /**
     * 查询产品组详情。
     *
     * @param id 产品组标识
     * @return 产品组详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<?> getInfo(@PathVariable Long id) {
        return success(productGroupConvert.toVo(productGroupService.getById(id)));
    }

    /**
     * 新增产品组信息。
     *
     * @param dto 产品组信息
     * @return 操作结果
     */
    @Log(title = "产品组管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult<?> add(@Validated @RequestBody ProductGroupDTO dto) {
        ProductGroup productGroup = productGroupConvert.toEntity(dto);
        if (!productGroupService.checkProductGroupCodeUnique(dto.getProductGroupCode())) {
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
    @PutMapping("/edit")
    public AjaxResult<?> edit(@Validated @RequestBody ProductGroupDTO dto) {
        ProductGroup productGroup = productGroupConvert.toEntity(dto);
        ProductGroup original = dto.getId() == null ? null
                : productGroupService.getById(dto.getId());
        if (original == null) {
            return error("待修改的数据不存在");
        }
        if (!Objects.equals(original.getProductGroupCode(), dto.getProductGroupCode())
                && !productGroupService.checkProductGroupCodeUnique(dto.getProductGroupCode())) {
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
    @DeleteMapping("/remove/{ids}")
    public AjaxResult<?> remove(@PathVariable Long[] ids) {
        return toAjax(productGroupService.deleteProductGroupByIds(ids));
    }
}
