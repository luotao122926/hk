package com.hk.job.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.job.convert.SysJobLogConvert;
import com.hk.job.domain.SysJobLog;
import com.hk.job.domain.dto.SysJobLogDTO;
import com.hk.job.service.ISysJobLogService;
import com.hk.job.service.excel.SysJobLogExcelService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 调度日志操作处理
 *
 * @author hk
 */
@RestController
@RequestMapping("/job/log")
public class SysJobLogController extends BaseController {

    @Resource
    private ISysJobLogService jobLogService;

    @Resource
    private SysJobLogExcelService excelService;

    @Resource
    private SysJobLogConvert jobLogConvert;

    @GetMapping("/list")
    public TableDataInfo list(SysJobLogDTO query) {
        SysJobLog sysJobLog = jobLogConvert.toEntity(query);
        startPage();
        List<SysJobLog> list = jobLogService.selectJobLogList(sysJobLog);
        return getDataTable(list, jobLogConvert.toVoList(list));
    }

    @Log(title = "任务调度日志", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, SysJobLogDTO query) {
        excelService.export(response, excelService.selectExportData(jobLogConvert.toEntity(query)));
    }

    @GetMapping(value = "/{jobLogId}")
    public AjaxResult getInfo(@PathVariable Long jobLogId) {
        return success(jobLogConvert.toVo(jobLogService.getById(jobLogId)));
    }

    @Log(title = "定时任务调度日志", businessType = BusinessType.DELETE)
    @DeleteMapping("/{jobLogIds}")
    public AjaxResult remove(@PathVariable Long[] jobLogIds) {
        return toAjax(jobLogService.deleteJobLogByIds(jobLogIds));
    }

    @Log(title = "调度日志", businessType = BusinessType.CLEAN)
    @DeleteMapping("/clean")
    public AjaxResult clean() {
        jobLogService.cleanJobLog();
        return success();
    }
}
