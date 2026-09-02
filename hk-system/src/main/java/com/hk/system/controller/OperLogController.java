package com.hk.system.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.annotation.ApiWhitelist;
import com.hk.common.log.convert.OperLogConvert;
import com.hk.common.log.domain.OperLog;
import com.hk.common.log.domain.dto.OperLogDTO;
import com.hk.common.log.domain.vo.OperLogVO;
import com.hk.common.log.service.IOperLogService;
import com.hk.common.log.service.excel.OperLogExcelService;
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
        startPage();
        List<OperLog> list = operLogService.selectOperLogList(query);
        List<OperLogVO> voList = operLogConvert.toVoList(list);
        return getDataTable(list, voList);
    }

    @Log(title = "操作日志", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, OperLogDTO query) {
        excelService.export(response, excelService.selectExportData(query));
    }

    @Log(title = "操作日志", businessType = BusinessType.DELETE)
    @DeleteMapping("/remove/{operIds}")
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
    @PostMapping("/add")
    public AjaxResult add(@RequestBody OperLogDTO request) {
        return toAjax(operLogService.save(operLogConvert.toEntity(request)));
    }
}
