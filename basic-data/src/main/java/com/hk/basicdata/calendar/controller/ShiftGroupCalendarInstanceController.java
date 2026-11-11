package com.hk.basicdata.calendar.controller;

import com.hk.basicdata.calendar.domain.dto.ShiftGroupCalendarInstanceDTO;
import com.hk.basicdata.calendar.domain.vo.ShiftGroupCalendarInstanceVO;
import com.hk.basicdata.calendar.service.IShiftGroupCalendarInstanceService;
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
 * 班组日历实例管理接口。
 *
 * @author hk
 * @date 2026-11-11 09:41:51
 */
@RestController
@RequestMapping("/shiftGroupCalendarInstance")
public class ShiftGroupCalendarInstanceController extends BaseController {

    @Resource
    private IShiftGroupCalendarInstanceService service;

    /**
     * 分页查询班组日历实例。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody ShiftGroupCalendarInstanceDTO query) {
        startPage();
        List<ShiftGroupCalendarInstanceVO> rows = service.selectShiftGroupCalendarInstanceList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询应用页面数据权限的详情。
     *
     * @param id 记录标识
     * @return 业务详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<ShiftGroupCalendarInstanceVO> getInfo(@PathVariable Long id) {
        ShiftGroupCalendarInstanceDTO query = new ShiftGroupCalendarInstanceDTO();
        query.setId(id);
        List<ShiftGroupCalendarInstanceVO> rows = service.selectShiftGroupCalendarInstanceList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 按唯一键保存班组日历实例，存在则更新，否则新增。
     *
     * @param dto 业务数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "班组日历实例", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@RequestBody ShiftGroupCalendarInstanceDTO dto) {
        return toAjax(service.insertShiftGroupCalendarInstance(dto));
    }

    /**
     * 按唯一键保存班组日历实例，未匹配时新增。
     *
     * @param dto 业务数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "班组日历实例", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@RequestBody ShiftGroupCalendarInstanceDTO dto) {
        return toAjax(service.updateShiftGroupCalendarInstance(dto));
    }

    /**
     * 删除指定班组日历实例。
     *
     * @param ids 记录标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "班组日历实例", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(service.removeBatchByIds(Arrays.asList(ids)));
    }
}
