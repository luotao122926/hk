package com.hk.basicdata.material.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.material.domain.Item;
import com.hk.basicdata.organization.domain.Warehouse;
import com.hk.basicdata.material.domain.dto.ItemWarehouseDTO;
import com.hk.basicdata.material.domain.vo.ItemWarehouseVO;
import com.hk.basicdata.material.mapper.ItemMapper;
import com.hk.basicdata.organization.mapper.WarehouseMapper;
import com.hk.basicdata.material.service.IItemWarehouseService;
import com.hk.common.core.web.domain.LabelValue;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 物料仓库关系管理接口。
 *
 * @author hk
 * @date 2026-10-28 00:00:00
 */
@RestController
@RequestMapping("/itemWarehouse")
public class ItemWarehouseController extends BaseController {

    @Resource
    private IItemWarehouseService itemWarehouseService;

    @Resource
    private ItemMapper itemMapper;

    @Resource
    private WarehouseMapper warehouseMapper;

    /**
     * 分页查询物料仓库关系。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody ItemWarehouseDTO query) {
        startPage();
        List<ItemWarehouseVO> rows = itemWarehouseService.selectItemWarehouseList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询仓库编码到物料选项集合的映射，不进行分页。
     *
     * @param query 关系筛选条件，空对象表示查询全部可访问关系
     * @return 各仓库关联的物料选项，物料选项值为物料编码
     */
    @PostMapping("/warehouseItemMap")
    public AjaxResult<Map<String, List<LabelValue<String>>>> warehouseItemMap(@RequestBody ItemWarehouseDTO query) {
        return success(itemWarehouseService.selectWarehouseItemMap(query));
    }

    /**
     * 查询经过数据权限过滤的关系详情。
     *
     * @param id 关系标识
     * @return 关系详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<ItemWarehouseVO> getInfo(@PathVariable Long id) {
        ItemWarehouseDTO query = new ItemWarehouseDTO();
        query.setId(id);
        List<ItemWarehouseVO> rows = itemWarehouseService.selectItemWarehouseList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 新增物料仓库关系。
     *
     * @param dto 关系数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "物料仓库关系", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@Validated @RequestBody ItemWarehouseDTO dto) {
        return toAjax(itemWarehouseService.insertItemWarehouse(dto));
    }

    /**
     * 修改物料仓库关系。
     *
     * @param dto 关系数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "物料仓库关系", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@Validated @RequestBody ItemWarehouseDTO dto) {
        return toAjax(itemWarehouseService.updateItemWarehouse(dto));
    }

    /**
     * 批量删除关系。
     *
     * @param ids 关系标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "物料仓库关系", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(itemWarehouseService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 分页查询物料选项，每页十条。
     *
     * @param pageNum 页码
     * @return 名称与编码选项
     */
    @GetMapping("/itemOptions")
    public AjaxResult<?> itemOptions(@RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<Item> rows = itemMapper.selectList(Wrappers.emptyWrapper());
        return success(getLabelValuePage(rows, currentPage,
                row -> new LabelValue<>(row.getItemName() + "（" + row.getItemCode() + "）", row.getItemCode())));
    }

    /**
     * 分页查询具体仓库选项，每页十条。
     *
     * @param pageNum 页码
     * @return 仓库名称与仓库标识选项
     */
    @GetMapping("/warehouseOptions")
    public AjaxResult<?> warehouseOptions(@RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<Warehouse> rows = warehouseMapper.selectList(Wrappers.emptyWrapper());
        return success(getLabelValuePage(rows, currentPage,
                row -> new LabelValue<>(row.getWarehouseName() + "（" + row.getWarehouseCode() + " / "
                        + (row.getOrgName() == null ? "未设置组织" : row.getOrgName()) + "）", row.getId())));
    }
}
