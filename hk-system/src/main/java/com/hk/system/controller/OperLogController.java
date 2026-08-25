package com.hk.system.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.annotation.ApiWhitelist;
import com.hk.system.convert.OperLogConvert;
import com.hk.system.domain.OperLog;
import com.hk.system.api.domain.dto.OperLogDTO;
import com.hk.system.service.IOperLogService;
import com.hk.system.service.excel.OperLogExcelService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 操作日志记录
 *
 * @author hk
 */
@RestController
@RequestMapping("/operlog")
public class OperLogController extends BaseController {

    @Resource
    private IOperLogService operLogService;

    @Resource
    private OperLogExcelService excelService;

    @Resource
    private OperLogConvert operLogConvert;

    @GetMapping("/list")
    public TableDataInfo list(OperLogDTO query) {
        OperLog operLog = operLogConvert.toEntity(query);
        startPage();
        List<OperLog> list = operLogService.selectOperLogList(operLog);
        return getDataTable(list, operLogConvert.toVoList(list));
    }

    @Log(title = "操作日志", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, OperLogDTO query) {
        excelService.export(response, excelService.selectExportData(operLogConvert.toEntity(query)));
    }

    @Log(title = "操作日志", businessType = BusinessType.DELETE)
    @DeleteMapping("/{operIds}")
    public AjaxResult remove(@PathVariable Long[] operIds) {
        return toAjax(operLogService.removeBatchByIds(List.of(operIds)));
    }

    @Log(title = "操作日志", businessType = BusinessType.CLEAN)
    @DeleteMapping("/clean")
    public AjaxResult clean() {
        operLogService.cleanOperLog();
        return success();
    }

    @ApiWhitelist
    @PostMapping
    public AjaxResult add(@RequestBody OperLogDTO request) {
        return toAjax(operLogService.save(operLogConvert.toEntity(request)));
    }
}
