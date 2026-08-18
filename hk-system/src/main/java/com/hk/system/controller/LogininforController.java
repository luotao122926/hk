package com.hk.system.controller;

import com.hk.common.core.constant.CacheConstants;
import com.hk.common.core.utils.DateUtils;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.redis.service.RedisService;
import com.hk.common.security.annotation.ApiWhitelist;
import com.hk.system.api.convert.LogininforConvert;
import com.hk.system.api.domain.Logininfor;
import com.hk.system.api.domain.dto.LogininforDTO;
import com.hk.system.service.ILogininforService;
import com.hk.system.service.excel.LogininforExcelService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统访问记录
 *
 * @author hk
 */
@RestController
@RequestMapping("/logininfor")
public class LogininforController extends BaseController {
    @Resource
    private ILogininforService logininforService;
    @Resource
    private LogininforExcelService excelService;

    @Resource
    private LogininforConvert logininforConvert;

    @Resource
    private RedisService redisService;

    @GetMapping("/list")
    public TableDataInfo list(LogininforDTO query) {
        Logininfor logininfor = logininforConvert.toEntity(query);
        startPage();
        List<Logininfor> list = logininforService.selectLogininforList(logininfor);
        return getDataTable(list, logininforConvert.toVoList(list));
    }

    @Log(title = "登录日志", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, LogininforDTO query) {
        excelService.export(response, excelService.selectExportData(logininforConvert.toEntity(query)));
    }

    @Log(title = "登录日志", businessType = BusinessType.DELETE)
    @DeleteMapping("/{infoIds}")
    public AjaxResult remove(@PathVariable Long[] infoIds) {
        return toAjax(logininforService.removeBatchByIds(List.of(infoIds)));
    }

    @Log(title = "登录日志", businessType = BusinessType.DELETE)
    @DeleteMapping("/clean")
    public AjaxResult clean() {
        logininforService.cleanLogininfor();
        return success();
    }

    @Log(title = "账户解锁", businessType = BusinessType.OTHER)
    @GetMapping("/unlock/{userName}")
    public AjaxResult unlock(@PathVariable String userName) {
        redisService.deleteObject(CacheConstants.PWD_ERR_CNT_KEY + userName);
        return success();
    }

    @ApiWhitelist
    @PostMapping
    public AjaxResult add(@RequestBody LogininforDTO request) {
        Logininfor logininfor = logininforConvert.toEntity(request);
        if (logininfor.getAccessTime() == null) {
            logininfor.setAccessTime(DateUtils.getNowDate());
        }
        return toAjax(logininforService.save(logininfor));
    }
}
