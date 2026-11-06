package com.hk.basicdata.calendar.controller;

import com.hk.basicdata.calendar.domain.dto.HolidayRuleDTO;
import com.hk.basicdata.calendar.domain.vo.HolidayRuleVO;
import com.hk.basicdata.calendar.service.IHolidayRuleService;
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
 * 假日规则管理接口。
 *
 * @author hk
 * @date 2026-10-30 15:00:00
 */
@RestController
@RequestMapping("/holidayRule")
public class HolidayRuleController extends BaseController {

    @Resource
    private IHolidayRuleService service;

    /**
     * 分页查询假日规则。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody HolidayRuleDTO query) {
        startPage();
        List<HolidayRuleVO> rows = service.selectHolidayRuleList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询应用页面数据权限的详情。
     *
     * @param id 记录标识
     * @return 业务详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<HolidayRuleVO> getInfo(@PathVariable Long id) {
        HolidayRuleDTO query = new HolidayRuleDTO();
        query.setId(id);
        List<HolidayRuleVO> rows = service.selectHolidayRuleList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 新增假日规则，关联填充与字段校验由业务层统一执行。
     *
     * @param dto 业务数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "假日规则", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@RequestBody HolidayRuleDTO dto) {
        return toAjax(service.insertHolidayRule(dto));
    }

    /**
     * 更新假日规则。
     *
     * @param dto 业务数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "假日规则", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@RequestBody HolidayRuleDTO dto) {
        return toAjax(service.updateHolidayRule(dto));
    }

    /**
     * 删除指定假日规则。
     *
     * @param ids 记录标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "假日规则", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(service.removeBatchByIds(Arrays.asList(ids)));
    }
}
