package com.hk.algorithm.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.dto.AlgorithmExecutionLogDTO;
import com.hk.algorithm.convert.AlgorithmExecutionLogConvert;
import com.hk.algorithm.domain.model.AlgorithmSubmitRequest;
import com.hk.algorithm.service.AlgorithmExecutionApplicationService;
import com.hk.algorithm.service.IAlgorithmExecutionService;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.file.domain.FileDownloadResult;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
@RequestMapping("/algorithm/executions")
public class AlgorithmExecutionController extends BaseController {
    /**
     * 算法执行应用服务。
     */
    private final AlgorithmExecutionApplicationService applicationService;
    /**
     * 算法执行标准服务。
     */
    private final IAlgorithmExecutionService executionService;

    /**
     * 算法执行日志数据对象转换器。
     */
    private final AlgorithmExecutionLogConvert executionLogConvert;

    /**
     * 创建算法执行接口。
     *
     * @param applicationService 算法执行应用服务
     * @param executionService 算法执行标准服务
     * @param executionLogConvert 算法执行日志数据对象转换器
     */
    public AlgorithmExecutionController(AlgorithmExecutionApplicationService applicationService,
                                        IAlgorithmExecutionService executionService,
                                        AlgorithmExecutionLogConvert executionLogConvert) {
        this.applicationService = applicationService;
        this.executionService = executionService;
        this.executionLogConvert = executionLogConvert;
    }

    /**
     * 提交算法执行任务，本接口可供页面、Feign 或其他 HTTP 客户端调用。
     *
     * @param request 算法执行提交请求
     * @return 算法执行提交结果
     */
    @PostMapping
    public AjaxResult submit(@Valid @RequestBody AlgorithmSubmitRequest<JsonNode> request) {
        return success(applicationService.submit(request));
    }

    /**
     * 分页查询算法执行日志。
     *
     * @param request 算法执行日志查询条件
     * @return 算法执行日志分页数据
     */
    @GetMapping
    public TableDataInfo list(AlgorithmExecutionLogDTO request) {
        startPage();
        AlgorithmExecutionLog query = executionLogConvert.toEntity(request);
        List<AlgorithmExecutionLog> list = executionService.list(query);
        return getDataTable(list);
    }

    /**
     * 查询算法执行日志详情。
     *
     * @param executionId 执行日志主键
     * @return 算法执行日志详情
     */
    @GetMapping("/{executionId}")
    public AjaxResult detail(@PathVariable Long executionId) {
        return success(executionService.getRequired(executionId));
    }

    /**
     * 请求终止尚未完成的算法运算。
     *
     * @param executionId 执行日志主键
     * @return 终止请求处理结果
     */
    @PostMapping("/{executionId}/terminate")
    public AjaxResult terminate(@PathVariable Long executionId) {
        return success(applicationService.terminate(executionId));
    }

    /**
     * 下载算法执行目录的完整 ZIP 归档，不提供单个文件下载。
     *
     * @param executionId 执行日志主键
     * @param response HTTP 响应
     * @throws Exception 归档读取或响应写入失败时抛出
     */
    @GetMapping("/{executionId}/archive")
    public void download(@PathVariable Long executionId,
                         HttpServletResponse response) throws Exception {
        FileDownloadResult result = executionService.openArchive(executionId);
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
