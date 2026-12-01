package com.hk.basicdata.material.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.material.enums.ItemMakeOrBuy;
import com.hk.basicdata.material.enums.MaterialCategory;
import com.hk.basicdata.material.convert.ItemConvert;
import com.hk.basicdata.material.domain.Item;
import com.hk.basicdata.api.domain.dto.ItemSnapshotQueryApiDTO;
import com.hk.basicdata.api.domain.vo.ItemSnapshotApiVO;
import com.hk.basicdata.material.domain.dto.ItemDTO;
import com.hk.basicdata.material.domain.vo.ItemVO;
import com.hk.basicdata.material.service.IItemService;
import com.hk.common.core.enums.BaseCodeEnum;
import com.hk.common.core.web.domain.LabelValue;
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
 * 物料管理接口。
 *
 * @author hk
 * @date 2026-09-09 11:00:00
 */
@RestController
@RequestMapping("/item")
public class ItemController extends BaseController {

    @Resource
    private IItemService itemService;

    @Resource
    private ItemConvert itemConvert;

    /**
     * 声明物料请求参数需要绑定的业务枚举。
     *
     * @return 物料类别及获取方式枚举类型
     */
    @Override
    protected List<Class<? extends BaseCodeEnum>> getBindableEnumTypes() {
        return List.of(MaterialCategory.class, ItemMakeOrBuy.class);
    }

    /**
     * 分页查询物料主数据。
     *
     * @param query 查询条件
     * @return 分页物料主数据
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody ItemDTO query) {
        startPage();
        List<ItemVO> list = itemService.selectItemList(query);
        return getDataTable(list, list);
    }

    /**
     * 查询可选物料。
     *
     * @return 可选物料列表
     */
    @GetMapping("/options")
    public AjaxResult<?> options() {
        return success(itemService.selectItemOptions());
    }

    /**
     * 查询统一格式的物料下拉选项。
     *
     * @return 物料下拉选项
     */
    @GetMapping("/labelValueOptions")
    public AjaxResult<?> labelValueOptions() {
        List<LabelValue<Long>> options = itemService.selectItemOptions().stream()
                .map(item -> new LabelValue<>(item.getItemName(), item.getId()))
                .toList();
        return success(options);
    }

    /**
     * 分页查询以物料编码作为值的关联选项，保留原标识选项接口。
     *
     * @param pageNum 选项页码
     * @return 物料名称与编码选项
     */
    @GetMapping("/codeOptions")
    public AjaxResult<?> codeOptions(@RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<Item> rows = itemService.list(Wrappers.emptyWrapper());
        return success(getLabelValuePage(rows, currentPage,
                row -> new LabelValue<>(row.getItemName() + "（" + row.getItemCode() + "）", row.getItemCode())));
    }

    /**
     * 查询物料主数据详情。
     *
     * @param id 物料标识
     * @return 物料主数据详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<?> getInfo(@PathVariable Long id) {
        ItemDTO query = new ItemDTO();
        query.setId(id);
        List<ItemVO> items = itemService.selectItemList(query);
        return success(items.isEmpty() ? null : items.get(0));
    }

    /**
     * 新增物料主数据。
     *
     * @param dto 物料主数据
     * @return 操作结果
     */
    @Log(title = "物料主数据管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult<?> add(@Validated @RequestBody ItemDTO dto) {
        itemService.validateReferences(dto);
        Item item = itemConvert.toEntity(dto);
        if (!itemService.checkItemCodeUnique(dto.getItemCode())) {
            return error("新增物料'" + item.getItemName() + "'失败，物料代码已存在");
        }
        item.setCreateBy(SecurityUtils.getUsername());
        return toAjax(itemService.save(item));
    }

    /**
     * 修改物料主数据。
     *
     * @param dto 物料主数据
     * @return 操作结果
     */
    @Log(title = "物料主数据管理", businessType = BusinessType.UPDATE)
    @PutMapping("/edit")
    public AjaxResult<?> edit(@Validated @RequestBody ItemDTO dto) {
        itemService.validateReferences(dto);
        Item item = itemConvert.toEntity(dto);
        Item original = dto.getId() == null ? null
                : itemService.getById(dto.getId());
        if (original == null) {
            return error("待修改的数据不存在");
        }
        if (!Objects.equals(original.getItemCode(), dto.getItemCode())
                && !itemService.checkItemCodeUnique(dto.getItemCode())) {
            return error("修改物料'" + item.getItemName() + "'失败，物料代码已存在");
        }
        item.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(itemService.updateById(item));
    }

    /**
     * 批量删除物料主数据。
     *
     * @param ids 物料标识数组
     * @return 操作结果
     */
    @Log(title = "物料主数据管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/remove/{ids}")
    public AjaxResult<?> remove(@PathVariable Long[] ids) {
        return toAjax(itemService.deleteItemByIds(ids));
    }

    /**
     * 提供批量物料关联快照，空请求禁止查询全量。
     *
     * @param query 物料编码集合
     * @return 物料标识、编码及名称
     */
    @PostMapping("/snapshots")
    public AjaxResult<List<ItemSnapshotApiVO>> snapshots(@Validated @RequestBody ItemSnapshotQueryApiDTO query) {
        return success(itemService.selectItemSnapshots(query));
    }
}
