package com.hk.basicdata.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.basicdata.convert.WarehouseConvert;
import com.hk.basicdata.domain.Warehouse;
import com.hk.basicdata.domain.dto.WarehouseDTO;
import com.hk.basicdata.service.IWarehouseService;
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
 * 仓库信息管理接口。
 *
 * @author hk
 * @date 2026-08-18 16:36:00
 */
@RestController
@RequestMapping("/warehouse")
public class WarehouseController extends BaseController {

    /**
     * 仓库信息服务。
     */
    @Resource
    private IWarehouseService warehouseService;

    /**
     * 仓库信息模型转换器。
     */
    @Resource
    private WarehouseConvert warehouseConvert;

    /**
     * 分页查询仓库信息。
     *
     * @param query 查询条件
     * @return 分页仓库信息
     */
    @GetMapping("/list")
    public TableDataInfo list(WarehouseDTO query) {
        Warehouse warehouse = warehouseConvert.toEntity(query);
        startPage();
        List<Warehouse> list = warehouseService.selectWarehouseList(warehouse);
        return getDataTable(list, warehouseConvert.toVoList(list));
    }

    /**
     * 查询仓库详情。
     *
     * @param id 仓库标识
     * @return 仓库详情
     */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(warehouseConvert.toVo(warehouseService.getById(id)));
    }

    /**
     * 新增仓库信息。
     *
     * @param dto 仓库信息
     * @return 操作结果
     */
    @Log(title = "仓库管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody WarehouseDTO dto) {
        Warehouse warehouse = warehouseConvert.toEntity(dto);
        if (!warehouseService.checkWarehouseCodeUnique(warehouse)) {
            return error("新增仓库'" + warehouse.getWarehouseName() + "'失败，仓库代码已存在");
        }
        warehouseService.normalizeOrganization(warehouse);
        warehouse.setCreateBy(SecurityUtils.getUsername());
        return toAjax(warehouseService.save(warehouse));
    }

    /**
     * 修改仓库信息。
     *
     * @param dto 仓库信息
     * @return 操作结果
     */
    @Log(title = "仓库管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody WarehouseDTO dto) {
        Warehouse warehouse = warehouseConvert.toEntity(dto);
        if (!warehouseService.checkWarehouseCodeUnique(warehouse)) {
            return error("修改仓库'" + warehouse.getWarehouseName() + "'失败，仓库代码已存在");
        }
        warehouseService.normalizeOrganization(warehouse);
        warehouse.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(warehouseService.updateById(warehouse));
    }

    /**
     * 批量删除仓库信息。
     *
     * @param ids 仓库标识数组
     * @return 操作结果
     */
    @Log(title = "仓库管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(warehouseService.deleteWarehouseByIds(ids));
    }
}
