package com.hk.basicdata.material.controller;

import com.hk.basicdata.material.convert.BomConvert;
import com.hk.basicdata.material.domain.Bom;
import com.hk.basicdata.material.domain.dto.BomDTO;
import com.hk.basicdata.material.domain.vo.BomVO;
import com.hk.basicdata.material.service.IBomService;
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
 * 标准BOM数据管理接口。
 *
 * @author hk
 * @date 2026-09-09 11:00:00
 */
@RestController
@RequestMapping("/bom")
public class BomController extends BaseController {

    @Resource
    private IBomService bomService;

    @Resource
    private BomConvert bomConvert;

    /**
     * 分页查询标准BOM数据。
     *
     * @param query 查询条件
     * @return 分页标准BOM数据
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody BomDTO query) {
        startPage();
        List<BomVO> list = bomService.selectBomList(query);
        return getDataTable(list, list);
    }

    /**
     * 查询标准BOM数据详情。
     *
     * @param id BOM标识
     * @return 标准BOM数据详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<?> getInfo(@PathVariable Long id) {
        return success(bomConvert.toVo(bomService.getById(id)));
    }

    /**
     * 新增标准BOM数据。
     *
     * @param dto 标准BOM数据
     * @return 操作结果
     */
    @Log(title = "标准BOM数据", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult<?> add(@Validated @RequestBody BomDTO dto) {
        Bom bom = bomConvert.toEntity(dto);
        if (!bomService.checkBusinessKeyUnique(dto.getParentMaterialCode(), dto.getMaterialCode(), dto.getVersion())) {
            return error("新增标准BOM数据失败，相同父件、物料和版本的数据已存在");
        }
        bom.setCreateBy(SecurityUtils.getUsername());
        return toAjax(bomService.save(bom));
    }

    /**
     * 修改标准BOM数据。
     *
     * @param dto 标准BOM数据
     * @return 操作结果
     */
    @Log(title = "标准BOM数据", businessType = BusinessType.UPDATE)
    @PutMapping("/edit")
    public AjaxResult<?> edit(@Validated @RequestBody BomDTO dto) {
        Bom bom = bomConvert.toEntity(dto);
        Bom original = dto.getId() == null ? null
                : bomService.getById(dto.getId());
        if (original == null) {
            return error("待修改的数据不存在");
        }
        if ((!Objects.equals(original.getParentMaterialCode(), dto.getParentMaterialCode()) || !Objects.equals(original.getMaterialCode(), dto.getMaterialCode()) || !Objects.equals(original.getVersion(), dto.getVersion()))
                && !bomService.checkBusinessKeyUnique(dto.getParentMaterialCode(), dto.getMaterialCode(), dto.getVersion())) {
            return error("修改标准BOM数据失败，相同父件、物料和版本的数据已存在");
        }
        bom.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(bomService.updateById(bom));
    }

    /**
     * 批量删除标准BOM数据。
     *
     * @param ids BOM标识数组
     * @return 操作结果
     */
    @Log(title = "标准BOM数据", businessType = BusinessType.DELETE)
    @DeleteMapping("/remove/{ids}")
    public AjaxResult<?> remove(@PathVariable Long[] ids) {
        return toAjax(bomService.deleteBomByIds(ids));
    }
}
