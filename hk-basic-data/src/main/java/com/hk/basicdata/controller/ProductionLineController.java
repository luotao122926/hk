package com.hk.basicdata.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.basicdata.convert.ProductionLineConvert;
import com.hk.basicdata.domain.ProductionLine;
import com.hk.basicdata.domain.dto.ProductionLineDTO;
import com.hk.basicdata.service.IProductionLineService;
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
 * 产线信息管理接口。
 *
 * @author hk
 * @date 2026-08-18 00:00:00
 */
@RestController
@RequestMapping("/productionLine")
public class ProductionLineController extends BaseController {

    /**
     * 产线信息服务。
     */
    @Resource
    private IProductionLineService productionLineService;

    /**
     * 产线信息模型转换器。
     */
    @Resource
    private ProductionLineConvert productionLineConvert;

    /**
     * 分页查询产线信息。
     *
     * @param query 查询条件
     * @return 分页产线信息
     */
    @GetMapping("/list")
    public TableDataInfo list(ProductionLineDTO query) {
        ProductionLine productionLine = productionLineConvert.toEntity(query);
        startPage();
        List<ProductionLine> list = productionLineService.selectProductionLineList(productionLine);
        return getDataTable(list, productionLineConvert.toVoList(list));
    }

    /**
     * 查询产线详情。
     *
     * @param id 产线标识
     * @return 产线详情
     */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(productionLineConvert.toVo(productionLineService.getById(id)));
    }

    /**
     * 新增产线信息。
     *
     * @param dto 产线信息
     * @return 操作结果
     */
    @Log(title = "产线管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody ProductionLineDTO dto) {
        ProductionLine productionLine = productionLineConvert.toEntity(dto);
        if (!productionLineService.checkLineCodeUnique(productionLine)) {
            return error("新增产线'" + productionLine.getLineName() + "'失败，产线编码已存在");
        }
        productionLine.setCreateBy(SecurityUtils.getUsername());
        return toAjax(productionLineService.save(productionLine));
    }

    /**
     * 修改产线信息。
     *
     * @param dto 产线信息
     * @return 操作结果
     */
    @Log(title = "产线管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody ProductionLineDTO dto) {
        ProductionLine productionLine = productionLineConvert.toEntity(dto);
        if (!productionLineService.checkLineCodeUnique(productionLine)) {
            return error("修改产线'" + productionLine.getLineName() + "'失败，产线编码已存在");
        }
        productionLine.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(productionLineService.updateById(productionLine));
    }

    /**
     * 批量删除产线信息。
     *
     * @param ids 产线标识数组
     * @return 操作结果
     */
    @Log(title = "产线管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(productionLineService.deleteProductionLineByIds(ids));
    }
}
