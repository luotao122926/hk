package com.hk.system.log.controller;

import com.hk.common.core.excel.importer.domain.ImportLogQuery;
import com.hk.common.core.excel.importer.domain.ImportLogVO;
import com.hk.common.core.excel.importer.service.ImportLogService;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.page.TableDataInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 导入日志查询接口。
 *
 * @author hk
 * @date 2026-08-31 11:50:00
 */
@RestController
@RequestMapping("/importLog")
public class ImportLogController extends BaseController {

    @Resource
    private ImportLogService importLogService;

    /**
     * 分页查询导入日志。
     *
     * @param query 查询条件
     * @return 导入日志分页数据
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody ImportLogQuery query) {
        startPage();
        List<ImportLogVO> rows = importLogService.selectList(query);
        return getDataTable(rows);
    }
}
