package com.hk.basicdata.organization.controller;

import com.hk.basicdata.organization.convert.WarehouseConvert;
import com.hk.basicdata.organization.domain.Warehouse;
import com.hk.basicdata.organization.domain.dto.WarehouseDTO;
import com.hk.basicdata.organization.domain.vo.WarehouseVO;
import com.hk.basicdata.organization.service.IWarehouseService;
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
 * 仓库管理接口。
 *
 * @author hk
 * @date 2026-09-09 11:00:00
 */
@RestController
@RequestMapping("/warehouse")
public class WarehouseController extends BaseController {

    @Resource
    private IWarehouseService warehouseService;
    @Resource
    private WarehouseConvert warehouseConvert;

    /**
     * 分页查询仓库信息。
     *
     * @param query 查询条件
     * @return 分页仓库信息
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody WarehouseDTO query) {
        startPage();
        List<WarehouseVO> list = warehouseService.selectWarehouseList(query);
        return getDataTable(list, list);
    }

    /**
     * 分页查询仓库选项，选项值为仓库编码。
     *
     * @param pageNum 页码
     * @return 每页十条的仓库名称与编码选项
     */
    @GetMapping("/labelValueOptions")
    public AjaxResult<LabelValuePage<String>> labelValueOptions(@RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<WarehouseVO> rows = warehouseService.selectWarehouseList(new WarehouseDTO());
        return success(getLabelValuePage(rows, currentPage,
                row -> new LabelValue<>(row.getWarehouseName() + "（" + row.getWarehouseCode() + "）",
                        row.getWarehouseCode())));
    }

    /**
     * 查询仓库详情。
     *
     * @param id 仓库标识
     * @return 仓库详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<?> getInfo(@PathVariable Long id) {
        return success(warehouseConvert.toVo(warehouseService.getById(id)));
    }

    /**
     * 新增仓库信息。
     *
     * @param dto 仓库信息
     * @return 操作结果
     */
    @Log(title = "仓库管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult<?> add(@Validated @RequestBody WarehouseDTO dto) {
        Warehouse warehouse = warehouseConvert.toEntity(dto);
        if (!warehouseService.checkWarehouseCodeUnique(dto.getWarehouseCode())) {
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
    @PutMapping("/edit")
    public AjaxResult<?> edit(@Validated @RequestBody WarehouseDTO dto) {
        Warehouse warehouse = warehouseConvert.toEntity(dto);
        Warehouse original = dto.getId() == null ? null
                : warehouseService.getById(dto.getId());
        if (original == null) {
            return error("待修改的数据不存在");
        }
        if (!Objects.equals(original.getWarehouseCode(), dto.getWarehouseCode())
                && !warehouseService.checkWarehouseCodeUnique(dto.getWarehouseCode())) {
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
    @DeleteMapping("/remove/{ids}")
    public AjaxResult<?> remove(@PathVariable Long[] ids) {
        return toAjax(warehouseService.deleteWarehouseByIds(ids));
    }
}
