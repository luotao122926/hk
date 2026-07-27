package com.hk.algorithm.controller;

import com.hk.algorithm.domain.AlgorithmExecutionArtifact;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmArtifactType;
import com.hk.algorithm.domain.model.AlgorithmSubmitRequest;
import com.hk.algorithm.service.AlgorithmArtifactService;
import com.hk.algorithm.service.AlgorithmExecutionApplicationService;
import com.hk.algorithm.service.AlgorithmExecutionStateService;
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
 * @date 2026-07-27 20:30:00
 */
@RestController
@RequestMapping("/algorithm/executions")
public class AlgorithmExecutionController extends BaseController {
    /**
     * 算法执行应用服务。
     */
    private final AlgorithmExecutionApplicationService applicationService;
    /**
     * 算法执行状态服务。
     */
    private final AlgorithmExecutionStateService stateService;
    /**
     * 算法文件制品服务。
     */
    private final AlgorithmArtifactService artifactService;

    /**
     * 创建算法执行接口。
     *
     * @param applicationService 算法执行应用服务
     * @param stateService 算法执行状态服务
     * @param artifactService 算法文件制品服务
     */
    public AlgorithmExecutionController(AlgorithmExecutionApplicationService applicationService,
                                        AlgorithmExecutionStateService stateService,
                                        AlgorithmArtifactService artifactService) {
        this.applicationService = applicationService;
        this.stateService = stateService;
        this.artifactService = artifactService;
    }

    /**
     * 提交算法执行任务，本接口可供页面、Feign 或其他 HTTP 客户端调用。
     *
     * @param request 算法执行提交请求
     * @return 算法执行提交结果
     */
    @PostMapping
    public AjaxResult submit(@Valid @RequestBody AlgorithmSubmitRequest request) {
        return success(applicationService.submit(request));
    }

    /**
     * 分页查询算法执行日志。
     *
     * @param query 算法执行日志查询条件
     * @return 算法执行日志分页数据
     */
    @GetMapping
    public TableDataInfo list(AlgorithmExecutionLog query) {
        startPage();
        List<AlgorithmExecutionLog> list = stateService.list(query);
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
        return success(stateService.getRequired(executionId));
    }

    /**
     * 查询指定执行任务的全部文件制品。
     *
     * @param executionId 执行日志主键
     * @return 文件制品列表
     */
    @GetMapping("/{executionId}/artifacts")
    public AjaxResult artifacts(@PathVariable Long executionId) {
        stateService.getRequired(executionId);
        return success(artifactService.listByExecutionId(executionId));
    }

    /**
     * 按制品类型下载算法输入、输出、状态或运行日志文件。
     *
     * @param executionId 执行日志主键
     * @param artifactType 文件制品类型
     * @param response HTTP 响应
     * @throws Exception 文件读取或响应写入失败时抛出
     */
    @GetMapping("/{executionId}/files/{artifactType}")
    public void download(@PathVariable Long executionId,
                         @PathVariable AlgorithmArtifactType artifactType,
                         HttpServletResponse response) throws Exception {
        AlgorithmExecutionArtifact artifact = artifactService.getRequired(executionId, artifactType);
        FileDownloadResult result = artifactService.download(artifact);
        if (result.getInputStream() == null && result.getDownloadUrl() != null) {
            response.sendRedirect(result.getDownloadUrl());
            return;
        }
        String fileName = result.getFileName() == null ? artifact.getFileName() : result.getFileName();
        if (fileName == null || fileName.isBlank()) {
            fileName = "artifact-" + artifact.getArtifactId();
        }
        response.setContentType(result.getContentType() == null
                ? "application/octet-stream" : result.getContentType());
        if (result.getFileSize() != null) {
            response.setContentLengthLong(result.getFileSize());
        }
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''"
                + URLEncoder.encode(fileName, StandardCharsets.UTF_8).replace("+", "%20"));
        try (InputStream inputStream = result.getInputStream()) {
            inputStream.transferTo(response.getOutputStream());
        }
    }
}
