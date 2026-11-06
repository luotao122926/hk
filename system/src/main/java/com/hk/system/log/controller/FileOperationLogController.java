package com.hk.system.log.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.core.mybatis.service.BaseServiceImpl.PermissionQueryExecutor;
import com.hk.common.file.log.FileOperationLogQuery;
import com.hk.common.file.log.FileOperationLogService;
import com.hk.common.file.log.FileOperationLogVO;
import com.hk.common.file.mapper.FileOperationLogMapper;
import org.apache.ibatis.session.SqlSessionFactory;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 文件操作日志查询接口。
 *
 * @author hk
 * @date 2026-08-31 11:50:00
 */
@RestController
@RequestMapping("/fileOperationLog")
public class FileOperationLogController extends BaseController {

    @Resource
    private FileOperationLogService fileOperationLogService;

    @Resource
    private PermissionQueryExecutor permissionQueryExecutor;

    @Resource
    private SqlSessionFactory sqlSessionFactory;

    /**
     * 分页查询文件操作日志。
     *
     * @param query 查询条件
     * @return 文件日志分页数据
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody FileOperationLogQuery query) {
        startPage();
        List<FileOperationLogVO> rows = permissionQueryExecutor.execute(sqlSessionFactory.getConfiguration(),
                FileOperationLogMapper.class, "selectFileOperationLogList", null, null, Map.of(),
                () -> fileOperationLogService.selectList(query));
        return getDataTable(rows);
    }
}
