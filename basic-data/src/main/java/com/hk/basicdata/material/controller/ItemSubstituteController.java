package com.hk.basicdata.material.controller;

import com.hk.basicdata.material.convert.ItemSubstituteConvert;
import com.hk.basicdata.material.domain.ItemSubstitute;
import com.hk.basicdata.material.domain.dto.ItemSubstituteDTO;
import com.hk.basicdata.material.domain.vo.ItemSubstituteVO;
import com.hk.basicdata.material.service.IItemSubstituteService;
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
 * 物料替代料管理接口。
 *
 * @author hk
 * @date 2026-09-09 11:00:00
 */
@RestController
@RequestMapping("/itemSubstitute")
public class ItemSubstituteController extends BaseController {

    @Resource
    private IItemSubstituteService itemSubstituteService;

    @Resource
    private ItemSubstituteConvert itemSubstituteConvert;

    /**
     * 分页查询物料替代料关系。
     *
     * @param query 查询条件
     * @return 分页物料替代料关系
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody ItemSubstituteDTO query) {
        startPage();
        List<ItemSubstituteVO> list = itemSubstituteService.selectItemSubstituteList(query);
        return getDataTable(list, list);
    }

    /**
     * 查询物料替代料关系详情。
     *
     * @param id 替代关系标识
     * @return 物料替代料关系详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<?> getInfo(@PathVariable Long id) {
        return success(itemSubstituteConvert.toVo(itemSubstituteService.getById(id)));
    }

    /**
     * 新增物料替代料关系。
     *
     * @param dto 替代关系
     * @return 操作结果
     */
    @Log(title = "物料替代料管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult<?> add(@Validated @RequestBody ItemSubstituteDTO dto) {
        ItemSubstitute itemSubstitute = itemSubstituteConvert.toEntity(dto);
        itemSubstituteService.normalizeItems(itemSubstitute);
        if (!itemSubstituteService.checkRelationUnique(dto.getPrimaryItemCode(), dto.getSubstituteItemCode())) {
            return error("新增物料替代关系失败，主物料与替代物料关系已存在");
        }
        itemSubstitute.setCreateBy(SecurityUtils.getUsername());
        return toAjax(itemSubstituteService.save(itemSubstitute));
    }

    /**
     * 修改物料替代料关系。
     *
     * @param dto 替代关系
     * @return 操作结果
     */
    @Log(title = "物料替代料管理", businessType = BusinessType.UPDATE)
    @PutMapping("/edit")
    public AjaxResult<?> edit(@Validated @RequestBody ItemSubstituteDTO dto) {
        ItemSubstitute itemSubstitute = itemSubstituteConvert.toEntity(dto);
        itemSubstituteService.normalizeItems(itemSubstitute);
        ItemSubstitute original = dto.getId() == null ? null
                : itemSubstituteService.getById(dto.getId());
        if (original == null) {
            return error("待修改的数据不存在");
        }
        if ((!Objects.equals(original.getPrimaryItemCode(), dto.getPrimaryItemCode())
                || !Objects.equals(original.getSubstituteItemCode(), dto.getSubstituteItemCode()))
                && !itemSubstituteService.checkRelationUnique(dto.getPrimaryItemCode(), dto.getSubstituteItemCode())) {
            return error("修改物料替代关系失败，主物料与替代物料关系已存在");
        }
        itemSubstitute.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(itemSubstituteService.updateById(itemSubstitute));
    }

    /**
     * 批量删除物料替代料关系。
     *
     * @param ids 替代关系标识数组
     * @return 操作结果
     */
    @Log(title = "物料替代料管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/remove/{ids}")
    public AjaxResult<?> remove(@PathVariable Long[] ids) {
        return toAjax(itemSubstituteService.deleteItemSubstituteByIds(ids));
    }
}
