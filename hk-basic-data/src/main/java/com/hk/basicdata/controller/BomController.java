package com.hk.basicdata.controller;

import com.hk.basicdata.convert.BomConvert;
import com.hk.basicdata.domain.Bom;
import com.hk.basicdata.domain.dto.BomDTO;
import com.hk.basicdata.service.IBomService;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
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
 * 标准BOM数据管理接口。
 *
 * @author hk
 * @date 2026-08-26 16:00:00
 */
@RestController
@RequestMapping("/bom")
public class BomController extends BaseController {

    /**
     * 标准BOM数据服务。
     */
    @Resource
    private IBomService bomService;

    /**
     * 标准BOM数据模型转换器。
     */
    @Resource
    private BomConvert bomConvert;

    /**
     * 分页查询标准BOM数据。
     *
     * @param query 查询条件
     * @return 分页标准BOM数据
     */
    @GetMapping("/list")
    public TableDataInfo list(BomDTO query) {
        Bom bom = bomConvert.toEntity(query);
        startPage();
        List<Bom> list = bomService.selectBomList(bom);
        return getDataTable(list, bomConvert.toVoList(list));
    }

    /**
     * 查询标准BOM数据详情。
     *
     * @param id BOM标识
     * @return 标准BOM数据详情
     */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(bomConvert.toVo(bomService.getById(id)));
    }

    /**
     * 新增标准BOM数据。
     *
     * @param dto 标准BOM数据
     * @return 操作结果
     */
    @Log(title = "标准BOM数据", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody BomDTO dto) {
        Bom bom = bomConvert.toEntity(dto);
        if (!bomService.checkBusinessKeyUnique(bom)) {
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
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody BomDTO dto) {
        Bom bom = bomConvert.toEntity(dto);
        if (!bomService.checkBusinessKeyUnique(bom)) {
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
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(bomService.deleteBomByIds(ids));
    }
}
