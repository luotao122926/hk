package com.hk.basicdata.calendar.controller;

import com.hk.basicdata.calendar.domain.dto.ResourceCalendarInstanceDTO;
import com.hk.basicdata.calendar.domain.vo.ResourceCalendarInstanceVO;
import com.hk.basicdata.calendar.service.IResourceCalendarInstanceService;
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
 * 资源日历实例管理接口。
 *
 * @author hk
 * @date 2026-11-11 09:41:51
 */
@RestController
@RequestMapping("/resourceCalendarInstance")
public class ResourceCalendarInstanceController extends BaseController {

    @Resource
    private IResourceCalendarInstanceService service;

    /**
     * 空闲时按当前计划周期直接全量刷新，繁忙时入队等待前序任务完成。
     *
     * @return 是否直接完成及对应提示
     */
    @PostMapping("/refreshAll")
    @Log(title = "资源日历全量刷新", businessType = BusinessType.UPDATE)
    public AjaxResult<Boolean> refreshAll() {
        boolean completed = service.refreshAll();
        return AjaxResult.success(completed ? "资源日历全量刷新完成" : "全量刷新已排队，将在前序任务完成后执行", completed);
    }

    /**
     * 分页查询资源日历实例。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody ResourceCalendarInstanceDTO query) {
        startPage();
        List<ResourceCalendarInstanceVO> rows = service.selectResourceCalendarInstanceList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询应用页面数据权限的详情。
     *
     * @param id 记录标识
     * @return 业务详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<ResourceCalendarInstanceVO> getInfo(@PathVariable Long id) {
        ResourceCalendarInstanceDTO query = new ResourceCalendarInstanceDTO();
        query.setId(id);
        List<ResourceCalendarInstanceVO> rows = service.selectResourceCalendarInstanceList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 按唯一键保存资源日历实例，存在则更新，否则新增。
     *
     * @param dto 业务数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "资源日历实例", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@RequestBody ResourceCalendarInstanceDTO dto) {
        return toAjax(service.insertResourceCalendarInstance(dto));
    }

    /**
     * 按唯一键保存资源日历实例，未匹配时新增。
     *
     * @param dto 业务数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "资源日历实例", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@RequestBody ResourceCalendarInstanceDTO dto) {
        return toAjax(service.updateResourceCalendarInstance(dto));
    }

    /**
     * 删除指定资源日历实例。
     *
     * @param ids 记录标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "资源日历实例", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(service.removeBatchByIds(Arrays.asList(ids)));
    }
}
