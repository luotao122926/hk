package com.hk.basicdata.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.basicdata.convert.ItemSubstituteConvert;
import com.hk.basicdata.domain.ItemSubstitute;
import com.hk.basicdata.domain.dto.ItemSubstituteDTO;
import com.hk.basicdata.service.IItemSubstituteService;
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
 * 物料替代料关系管理接口。
 *
 * @author hk
 * @date 2026-08-18 17:18:38
 */
@RestController
@RequestMapping("/itemSubstitute")
public class ItemSubstituteController extends BaseController {

    /**
     * 物料替代料关系服务。
     */
    @Resource
    private IItemSubstituteService itemSubstituteService;

    /**
     * 物料替代料关系模型转换器。
     */
    @Resource
    private ItemSubstituteConvert itemSubstituteConvert;

    /**
     * 分页查询物料替代料关系。
     *
     * @param query 查询条件
     * @return 分页物料替代料关系
     */
    @GetMapping("/list")
    public TableDataInfo list(ItemSubstituteDTO query) {
        ItemSubstitute itemSubstitute = itemSubstituteConvert.toEntity(query);
        startPage();
        List<ItemSubstitute> list = itemSubstituteService.selectItemSubstituteList(itemSubstitute);
        return getDataTable(list, itemSubstituteConvert.toVoList(list));
    }

    /**
     * 查询物料替代料关系详情。
     *
     * @param id 替代关系标识
     * @return 物料替代料关系详情
     */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(itemSubstituteConvert.toVo(itemSubstituteService.getById(id)));
    }

    /**
     * 新增物料替代料关系。
     *
     * @param dto 替代关系
     * @return 操作结果
     */
    @Log(title = "物料替代料管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody ItemSubstituteDTO dto) {
        ItemSubstitute itemSubstitute = itemSubstituteConvert.toEntity(dto);
        itemSubstituteService.normalizeItems(itemSubstitute);
        if (!itemSubstituteService.checkRelationUnique(itemSubstitute)) {
            return error("新增物料替代关系失败，相同生效时间的替代关系已存在");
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
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody ItemSubstituteDTO dto) {
        ItemSubstitute itemSubstitute = itemSubstituteConvert.toEntity(dto);
        itemSubstituteService.normalizeItems(itemSubstitute);
        if (!itemSubstituteService.checkRelationUnique(itemSubstitute)) {
            return error("修改物料替代关系失败，相同生效时间的替代关系已存在");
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
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(itemSubstituteService.deleteItemSubstituteByIds(ids));
    }
}
