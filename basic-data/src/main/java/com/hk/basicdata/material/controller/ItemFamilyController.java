package com.hk.basicdata.material.controller;

import com.hk.basicdata.material.convert.ItemFamilyConvert;
import com.hk.basicdata.material.domain.ItemFamily;
import com.hk.basicdata.material.domain.dto.ItemFamilyDTO;
import com.hk.basicdata.material.domain.vo.ItemFamilyVO;
import com.hk.basicdata.material.service.IItemFamilyService;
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
 * 物料组管理接口。
 *
 * @author hk
 * @date 2026-09-09 11:00:00
 */
@RestController
@RequestMapping("/itemFamily")
public class ItemFamilyController extends BaseController {

    @Resource
    private IItemFamilyService itemFamilyService;

    @Resource
    private ItemFamilyConvert itemFamilyConvert;

    /**
     * 分页查询物料组信息。
     *
     * @param query 查询条件
     * @return 分页物料组信息
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody ItemFamilyDTO query) {
        startPage();
        List<ItemFamilyVO> list = itemFamilyService.selectItemFamilyList(query);
        return getDataTable(list, list);
    }

    /**
     * 查询可选物料组。
     *
     * @return 可选物料组列表
     */
    @GetMapping("/options")
    public AjaxResult<?> options() {
        return success(itemFamilyService.selectItemFamilyOptions());
    }

    /**
     * 分页查询统一格式的物料组下拉选项，每页十条。
     *
     * @param pageNum 页码
     * @return 物料组下拉选项
     */
    @GetMapping("/labelValueOptions")
    public AjaxResult<LabelValuePage<String>> labelValueOptions(@RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<ItemFamilyVO> options = itemFamilyService.selectItemFamilyOptions();
        return success(getLabelValuePage(options, currentPage,
                item -> new LabelValue<>(item.getItemFamilyName(), String.valueOf(item.getId()))));
    }

    /**
     * 查询物料组详情。
     *
     * @param id 物料组标识
     * @return 物料组详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<?> getInfo(@PathVariable Long id) {
        return success(itemFamilyConvert.toVo(itemFamilyService.getById(id)));
    }

    /**
     * 新增物料组信息。
     *
     * @param dto 物料组信息
     * @return 操作结果
     */
    @Log(title = "物料组管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult<?> add(@Validated @RequestBody ItemFamilyDTO dto) {
        ItemFamily itemFamily = itemFamilyConvert.toEntity(dto);
        if (!itemFamilyService.checkItemFamilyCodeUnique(dto.getItemFamilyCode())) {
            return error("新增物料组'" + itemFamily.getItemFamilyName() + "'失败，物料组编码已存在");
        }
        itemFamily.setCreateBy(SecurityUtils.getUsername());
        return toAjax(itemFamilyService.save(itemFamily));
    }

    /**
     * 修改物料组信息。
     *
     * @param dto 物料组信息
     * @return 操作结果
     */
    @Log(title = "物料组管理", businessType = BusinessType.UPDATE)
    @PutMapping("/edit")
    public AjaxResult<?> edit(@Validated @RequestBody ItemFamilyDTO dto) {
        ItemFamily itemFamily = itemFamilyConvert.toEntity(dto);
        ItemFamily original = dto.getId() == null ? null
                : itemFamilyService.getById(dto.getId());
        if (original == null) {
            return error("待修改的数据不存在");
        }
        if (!Objects.equals(original.getItemFamilyCode(), dto.getItemFamilyCode())
                && !itemFamilyService.checkItemFamilyCodeUnique(dto.getItemFamilyCode())) {
            return error("修改物料组'" + itemFamily.getItemFamilyName() + "'失败，物料组编码已存在");
        }
        itemFamily.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(itemFamilyService.updateById(itemFamily));
    }

    /**
     * 批量删除物料组信息。
     *
     * @param ids 物料组标识数组
     * @return 操作结果
     */
    @Log(title = "物料组管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/remove/{ids}")
    public AjaxResult<?> remove(@PathVariable Long[] ids) {
        return toAjax(itemFamilyService.deleteItemFamilyByIds(ids));
    }
}
