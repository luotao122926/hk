package com.hk.algorithm.controller;

import com.hk.algorithm.convert.AlgorithmExecutionLogConvert;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.dto.AlgorithmExecutionLogDTO;
import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import com.hk.algorithm.domain.vo.AlgorithmExecutionLogVO;
import com.hk.algorithm.service.AlgorithmExecutionApplicationService;
import com.hk.algorithm.service.AlgorithmExecutionCoordinator;
import com.hk.algorithm.service.IAlgorithmExecutionService;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.file.domain.FileDownloadResult;
import com.hk.common.security.web.annotation.ApiWhitelist;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.JsonNode;

import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 算法执行提交、查询和文件下载接口。
 *
 * @author hk
 * @date 2026-07-28 15:52:43
 */
@RestController
@RequestMapping("/executions")
public class AlgorithmExecutionController extends BaseController {
    /**
     * 算法执行应用服务。
     */
    private final AlgorithmExecutionApplicationService applicationService;
    /**
     * 算法执行标准服务。
     */
    private final IAlgorithmExecutionService executionService;

    private final AlgorithmExecutionCoordinator executionCoordinator;

    private final AlgorithmExecutionLogConvert executionLogConvert;

    /**
     * 创建算法执行接口。
     *
     * @param applicationService   算法执行应用服务
     * @param executionService     算法执行标准服务
     * @param executionCoordinator 算法执行协调器
     * @param executionLogConvert  执行日志转换器
     */
    public AlgorithmExecutionController(AlgorithmExecutionApplicationService applicationService,
                                        IAlgorithmExecutionService executionService,
                                        AlgorithmExecutionCoordinator executionCoordinator,
                                        AlgorithmExecutionLogConvert executionLogConvert) {
        this.applicationService = applicationService;
        this.executionService = executionService;
        this.executionCoordinator = executionCoordinator;
        this.executionLogConvert = executionLogConvert;
    }

    /**
     * 接收内部服务通过Feign提交的动态算法输入。
     *
     * @param businessType 算法业务类型
     * @param businessData 算法业务输入数据
     * @return 算法提交结果
     */
    @PostMapping(value = "/submit", consumes = MediaType.APPLICATION_JSON_VALUE)
    public AjaxResult<?> submitInternal(@RequestParam("businessType") AlgorithmBusinessType businessType,
                                        @RequestBody JsonNode businessData) {
        return success(applicationService.submitJson(businessType, businessData));
    }

    /**
     * 使用上传文件提交算法执行任务。
     *
     * @param businessType 算法业务类型
     * @param file         算法输入文件
     * @return 算法执行提交结果
     */

    @PostMapping(value = "/submitFile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ApiWhitelist
    public AjaxResult<?> submitFile(@RequestParam("businessType") AlgorithmBusinessType businessType,
                                    @RequestPart("file") MultipartFile file) {
        return success(applicationService.submitFile(businessType, file));
    }

    /**
     * 分页查询算法执行日志。
     *
     * @param request 算法执行日志查询条件
     * @return 算法执行日志分页数据
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody AlgorithmExecutionLogDTO request) {
        startPage();
        List<AlgorithmExecutionLog> list = executionService.list(request);
        List<AlgorithmExecutionLogVO> voList = executionLogConvert.toVoList(list);
        return getDataTable(list, voList);
    }

    /**
     * 查询算法执行日志详情。
     *
     * @param executionId 执行日志主键
     * @return 算法执行日志详情
     */
    @GetMapping("/detail/{executionId}")
    public AjaxResult<?> detail(@PathVariable Long executionId) {
        return success(executionLogConvert.toVo(executionService.getRequired(executionId)));
    }

    /**
     * 请求终止尚未完成的算法运算。
     *
     * @param executionId 执行日志主键
     * @return 终止请求处理结果
     */
    @PostMapping("/terminate/{executionId}")
    public AjaxResult<?> terminate(@PathVariable Long executionId) {
        return success(executionCoordinator.terminate(executionId));
    }

    /**
     * 下载算法执行目录的完整 ZIP 归档，不提供单个文件下载。
     *
     * @param executionId 执行日志主键
     * @param response    HTTP 响应
     * @throws Exception 归档读取或响应写入失败时抛出
     */
    @GetMapping("/download/{executionId}")
    public void download(@PathVariable Long executionId,
                         HttpServletResponse response) throws Exception {
        FileDownloadResult result = applicationService.openArchive(executionId);
        if (result.getInputStream() == null) {
            response.sendRedirect(result.getDownloadUrl());
            return;
        }
        String fileName = "algorithm-execution-" + executionId + ".zip";
        response.setContentType("application/zip");
        if (result.getFileSize() != null && result.getFileSize() >= 0) {
            response.setContentLengthLong(result.getFileSize());
        }
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''"
                + URLEncoder.encode(fileName, StandardCharsets.UTF_8).replace("+", "%20"));
        try (InputStream inputStream = result.getInputStream()) {
            inputStream.transferTo(response.getOutputStream());
        }
    }
}
