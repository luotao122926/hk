package com.hk.system.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.file.log.FileOperationLogQuery;
import com.hk.common.file.log.FileOperationLogService;
import com.hk.common.file.log.FileOperationLogVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 文件操作日志查询接口。
 *
 * @author hk
 * @date 2026-08-31 11:50:00
 */
@RestController
@RequestMapping("/fileOperationLog")
public class FileOperationLogController extends BaseController {

    /**
     * 文件操作日志服务。
     */
    @Resource
    private FileOperationLogService fileOperationLogService;

    /**
     * 分页查询文件操作日志。
     *
     * @param query 查询条件
     * @return 文件日志分页数据
     */
    @GetMapping("/list")
    public TableDataInfo list(FileOperationLogQuery query) {
        startPage();
        List<FileOperationLogVO> rows = fileOperationLogService.selectList(query);
        return getDataTable(rows);
    }
}
