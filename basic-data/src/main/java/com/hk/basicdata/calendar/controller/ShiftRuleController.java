package com.hk.basicdata.calendar.controller;

import com.hk.basicdata.calendar.domain.dto.ShiftRuleDTO;
import com.hk.basicdata.calendar.domain.vo.ShiftRuleVO;
import com.hk.basicdata.calendar.service.IShiftRuleService;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import com.hk.common.core.web.domain.LabelValue;
import com.hk.common.core.web.domain.LabelValuePage;

import java.util.Arrays;
import java.util.List;

/**
 * 班次规则管理接口。
 *
 * @author hk
 * @date 2026-11-11 10:11:36
 */
@RestController
@RequestMapping("/shiftRule")
public class ShiftRuleController extends BaseController {

    @Resource
    private IShiftRuleService service;

    /**
     * 分页查询班次规则。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody ShiftRuleDTO query) {
        startPage();
        List<ShiftRuleVO> rows = service.selectShiftRuleList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询应用页面数据权限的详情。
     *
     * @param id 记录标识
     * @return 业务详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<ShiftRuleVO> getInfo(@PathVariable Long id) {
        ShiftRuleDTO query = new ShiftRuleDTO();
        query.setId(id);
        List<ShiftRuleVO> rows = service.selectShiftRuleList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 新增班次规则，字段校验由业务层统一执行。
     *
     * @param dto 业务数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "班次规则", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@RequestBody ShiftRuleDTO dto) {
        return toAjax(service.insertShiftRule(dto));
    }

    /**
     * 更新班次规则。
     *
     * @param dto 业务数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "班次规则", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@RequestBody ShiftRuleDTO dto) {
        return toAjax(service.updateShiftRule(dto));
    }

    /**
     * 删除指定班次规则。
     *
     * @param ids 记录标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "班次规则", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(service.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 分页查询规则选项，描述不包含技术标识。
     *
     * @param pageNum 页码
     * @return 已授权规则选项
     */
    @GetMapping("/labelValueOptions")
    public AjaxResult<LabelValuePage<Long>> labelValueOptions(@RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<ShiftRuleVO> rows = service.selectShiftRuleList(new ShiftRuleDTO());
        return success(getLabelValuePage(rows, currentPage, row -> new LabelValue<>(row.getShiftName() + "（" + row.getShiftCode() + "）", row.getId())));
    }
}
