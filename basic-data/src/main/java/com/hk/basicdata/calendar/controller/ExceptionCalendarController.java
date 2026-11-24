package com.hk.basicdata.calendar.controller;

import com.hk.basicdata.calendar.domain.dto.ExceptionCalendarDTO;
import com.hk.basicdata.calendar.domain.vo.ExceptionCalendarVO;
import com.hk.basicdata.calendar.service.IExceptionCalendarService;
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
 * 异常日历管理接口。
 *
 * @author hk
 * @date 2026-10-30 15:00:00
 */
@RestController
@RequestMapping("/exceptionCalendar")
public class ExceptionCalendarController extends BaseController {

    @Resource
    private IExceptionCalendarService service;

    /**
     * 分页查询异常日历。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody ExceptionCalendarDTO query) {
        startPage();
        List<ExceptionCalendarVO> rows = service.selectExceptionCalendarList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询应用页面数据权限的详情。
     *
     * @param id 记录标识
     * @return 业务详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<ExceptionCalendarVO> getInfo(@PathVariable Long id) {
        ExceptionCalendarDTO query = new ExceptionCalendarDTO();
        query.setId(id);
        List<ExceptionCalendarVO> rows = service.selectExceptionCalendarList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 新增异常日历，关联填充与字段校验由业务层统一执行。
     *
     * @param dto 业务数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "异常日历", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@RequestBody ExceptionCalendarDTO dto) {
        return toAjax(service.insertExceptionCalendar(dto));
    }

    /**
     * 更新异常日历。
     *
     * @param dto 业务数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "异常日历", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@RequestBody ExceptionCalendarDTO dto) {
        return toAjax(service.updateExceptionCalendar(dto));
    }

    /**
     * 批量新增异常日历，每批仅提交一个刷新任务。
     *
     * @param rows 新增数据
     * @return 操作结果
     */
    @PostMapping("/addBatch")
    @Log(title = "异常日历", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> addBatch(@RequestBody List<ExceptionCalendarDTO> rows) {
        return toAjax(service.insertExceptionCalendarBatch(rows));
    }

    /**
     * 批量修改异常日历，合并修改前后范围进行刷新。
     *
     * @param rows 修改数据
     * @return 操作结果
     */
    @PutMapping("/editBatch")
    @Log(title = "异常日历", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> editBatch(@RequestBody List<ExceptionCalendarDTO> rows) {
        return toAjax(service.updateExceptionCalendarBatch(rows));
    }

    /**
     * 删除指定异常日历。
     *
     * @param ids 记录标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "异常日历", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(service.deleteExceptionCalendarByIds(Arrays.asList(ids)));
    }
}
