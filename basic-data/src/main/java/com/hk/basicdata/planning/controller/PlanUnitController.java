package com.hk.basicdata.planning.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.material.domain.Item;
import com.hk.basicdata.planning.domain.PlanUnit;
import com.hk.basicdata.planning.domain.dto.PlanUnitDTO;
import com.hk.basicdata.planning.domain.vo.PlanUnitVO;
import com.hk.basicdata.material.mapper.ItemMapper;
import com.hk.basicdata.planning.service.IPlanUnitService;
import com.hk.common.core.web.domain.LabelValue;
import com.hk.common.core.web.domain.LabelValuePage;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 计划单元管理接口。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
@RestController
@RequestMapping("/planUnit")
public class PlanUnitController extends BaseController {

    @Resource
    private IPlanUnitService planUnitService;

    @Resource
    private ItemMapper itemMapper;

    /**
     * 分页查询计划单元。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody PlanUnitDTO query) {
        startPage();
        List<PlanUnitVO> rows = planUnitService.selectPlanUnitList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询经过页面数据权限过滤的计划单元详情。
     *
     * @param id 计划单元标识
     * @return 记录详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<PlanUnitVO> getInfo(@PathVariable Long id) {
        PlanUnitDTO query = new PlanUnitDTO();
        query.setId(id);
        List<PlanUnitVO> rows = planUnitService.selectPlanUnitList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 新增计划单元。
     *
     * @param dto 计划单元数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "计划单元", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@RequestBody PlanUnitDTO dto) {
        return toAjax(planUnitService.insertPlanUnit(dto));
    }

    /**
     * 修改计划单元。
     *
     * @param dto 计划单元数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "计划单元", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@RequestBody PlanUnitDTO dto) {
        return toAjax(planUnitService.updatePlanUnit(dto));
    }

    /**
     * 删除计划单元。
     *
     * @param ids 记录标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "计划单元", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(planUnitService.removePlanUnits(Arrays.asList(ids)));
    }

    /**
     * 分页提供物料编码选项。
     *
     * @param pageNum 页码
     * @return 物料选项
     */
    @GetMapping("/itemOptions")
    public AjaxResult<LabelValuePage<String>> itemOptions(@RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<Item> rows = itemMapper.selectList(Wrappers.emptyWrapper());
        return success(getLabelValuePage(rows, currentPage,
                row -> new LabelValue<>(row.getItemName() + "（" + row.getItemCode() + "）", row.getItemCode())));
    }

    /**
     * 分页提供以默认主键为值的计划单元选项。
     *
     * @param pageNum 页码
     * @return 计划单元选项
     */
    @GetMapping("/labelValueOptions")
    public AjaxResult<LabelValuePage<Long>> labelValueOptions(@RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<PlanUnit> rows = planUnitService.list(Wrappers.emptyWrapper());
        return success(getLabelValuePage(rows, currentPage,
                row -> new LabelValue<>(row.getItemName()
                        + " · " + row.getPlanLocationName(), row.getId())));
    }
}

