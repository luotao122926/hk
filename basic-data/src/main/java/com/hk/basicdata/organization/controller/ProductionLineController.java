package com.hk.basicdata.organization.controller;

import com.hk.basicdata.organization.convert.ProductionLineConvert;
import com.hk.basicdata.organization.domain.ProductionLine;
import com.hk.basicdata.organization.domain.dto.ProductionLineDTO;
import com.hk.basicdata.organization.domain.vo.ProductionLineVO;
import com.hk.basicdata.organization.service.IProductionLineService;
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
 * 产线管理接口。
 *
 * @author hk
 * @date 2026-09-09 11:00:00
 */
@RestController
@RequestMapping("/productionLine")
public class ProductionLineController extends BaseController {

    @Resource
    private IProductionLineService productionLineService;
    @Resource
    private ProductionLineConvert productionLineConvert;

    /**
     * 分页查询产线信息。
     *
     * @param query 查询条件
     * @return 分页产线信息
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody ProductionLineDTO query) {
        startPage();
        List<ProductionLineVO> list = productionLineService.selectProductionLineList(query);
        return getDataTable(list, list);
    }

    /**
     * 查询产线详情。
     *
     * @param id 产线标识
     * @return 产线详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<?> getInfo(@PathVariable Long id) {
        return success(productionLineConvert.toVo(productionLineService.getById(id)));
    }

    /**
     * 新增产线信息。
     *
     * @param dto 产线信息
     * @return 操作结果
     */
    @Log(title = "产线管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult<?> add(@Validated @RequestBody ProductionLineDTO dto) {
        ProductionLine productionLine = productionLineConvert.toEntity(dto);
        if (!productionLineService.checkLineCodeUnique(dto.getLineCode(), dto.getOrgCode())) {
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
    @PutMapping("/edit")
    public AjaxResult<?> edit(@Validated @RequestBody ProductionLineDTO dto) {
        ProductionLine productionLine = productionLineConvert.toEntity(dto);
        ProductionLine original = dto.getId() == null ? null
                : productionLineService.getById(dto.getId());
        if (original == null) {
            return error("待修改的数据不存在");
        }
        if ((!Objects.equals(original.getLineCode(), dto.getLineCode()) || !Objects.equals(original.getOrgCode(), dto.getOrgCode()))
                && !productionLineService.checkLineCodeUnique(dto.getLineCode(), dto.getOrgCode())) {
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
    @DeleteMapping("/remove/{ids}")
    public AjaxResult<?> remove(@PathVariable Long[] ids) {
        return toAjax(productionLineService.deleteProductionLineByIds(ids));
    }
}
