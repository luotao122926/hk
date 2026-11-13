package com.hk.basicdata.material.controller;

import com.hk.basicdata.material.convert.ProductFamilyConvert;
import com.hk.basicdata.material.domain.ProductFamily;
import com.hk.basicdata.material.domain.dto.ProductFamilyDTO;
import com.hk.basicdata.material.domain.vo.ProductFamilyVO;
import com.hk.basicdata.material.service.IProductFamilyService;
import com.hk.common.core.web.domain.LabelValue;
import com.hk.common.core.web.domain.LabelValuePage;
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
 * 产品组管理接口。
 *
 * @author hk
 * @date 2026-09-09 11:00:00
 */
@RestController
@RequestMapping("/productFamily")
public class ProductFamilyController extends BaseController {

    @Resource
    private IProductFamilyService productFamilyService;
    @Resource
    private ProductFamilyConvert productFamilyConvert;

    /**
     * 分页查询产品组信息。
     *
     * @param query 查询条件
     * @return 分页产品组信息
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody ProductFamilyDTO query) {
        startPage();
        List<ProductFamilyVO> list = productFamilyService.selectProductFamilyList(query);
        return getDataTable(list, list);
    }

    /**
     * 查询可选产品组。
     *
     * @return 可选产品组列表
     */
    @GetMapping("/options")
    public AjaxResult<?> options() {
        return success(productFamilyService.selectProductFamilyOptions());
    }

    /**
     * 分页查询统一格式的产品组下拉选项，每页十条。
     *
     * @param pageNum 页码
     * @return 产品组下拉选项
     */
    @GetMapping("/labelValueOptions")
    public AjaxResult<LabelValuePage<String>> labelValueOptions(@RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<ProductFamilyVO> options = productFamilyService.selectProductFamilyOptions();
        return success(getLabelValuePage(options, currentPage,
                item -> new LabelValue<>(item.getProductFamilyName(), String.valueOf(item.getId()))));
    }

    /**
     * 查询产品组详情。
     *
     * @param id 产品组标识
     * @return 产品组详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<?> getInfo(@PathVariable Long id) {
        return success(productFamilyConvert.toVo(productFamilyService.getById(id)));
    }

    /**
     * 新增产品组信息。
     *
     * @param dto 产品组信息
     * @return 操作结果
     */
    @Log(title = "产品组管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult<?> add(@Validated @RequestBody ProductFamilyDTO dto) {
        ProductFamily productFamily = productFamilyConvert.toEntity(dto);
        if (!productFamilyService.checkProductFamilyCodeUnique(dto.getProductFamilyCode())) {
            return error("新增产品组'" + productFamily.getProductFamilyName() + "'失败，产品组编码已存在");
        }
        productFamily.setCreateBy(SecurityUtils.getUsername());
        return toAjax(productFamilyService.save(productFamily));
    }

    /**
     * 修改产品组信息。
     *
     * @param dto 产品组信息
     * @return 操作结果
     */
    @Log(title = "产品组管理", businessType = BusinessType.UPDATE)
    @PutMapping("/edit")
    public AjaxResult<?> edit(@Validated @RequestBody ProductFamilyDTO dto) {
        ProductFamily productFamily = productFamilyConvert.toEntity(dto);
        ProductFamily original = dto.getId() == null ? null
                : productFamilyService.getById(dto.getId());
        if (original == null) {
            return error("待修改的数据不存在");
        }
        if (!Objects.equals(original.getProductFamilyCode(), dto.getProductFamilyCode())
                && !productFamilyService.checkProductFamilyCodeUnique(dto.getProductFamilyCode())) {
            return error("修改产品组'" + productFamily.getProductFamilyName() + "'失败，产品组编码已存在");
        }
        productFamily.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(productFamilyService.updateById(productFamily));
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
        return toAjax(productFamilyService.deleteProductFamilyByIds(ids));
    }
}
