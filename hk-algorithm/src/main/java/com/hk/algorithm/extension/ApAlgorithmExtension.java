package com.hk.algorithm.extension;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.hk.algorithm.domain.AlgorithmExecutionConfig;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import com.hk.algorithm.domain.enums.AlgorithmInputType;
import com.hk.algorithm.domain.model.AlgorithmExecutionContext;
import com.hk.algorithm.domain.model.AlgorithmParseResult;
import com.hk.algorithm.domain.model.AlgorithmProcessSpec;
import com.hk.algorithm.domain.model.AlgorithmWorkspace;
import com.hk.algorithm.service.AlgorithmStorageService;
import com.hk.algorithm.service.AlgorithmWorkspaceManager;
import com.hk.common.core.exception.ServiceException;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;

/**
 * AP算法业务扩展，负责AP输入格式、启动命令和输出解析。
 *
 * @author hk
 * @date 2026-09-01 10:00:00
 */
@Component
public class ApAlgorithmExtension implements AlgorithmBusinessExtension {

    private final ObjectMapper objectMapper;
    private final AlgorithmStorageService storageService;

    /**
     * 创建AP算法业务扩展。
     *
     * @param objectMapper JSON数据转换器
     * @param storageService 算法文件存储服务
     */
    public ApAlgorithmExtension(ObjectMapper objectMapper, AlgorithmStorageService storageService) {
        this.objectMapper = objectMapper;
        this.storageService = storageService;
    }

    @Override
    public AlgorithmBusinessType getBusinessType() {
        return AlgorithmBusinessType.AP;
    }

    @Override
    public AlgorithmWorkspace resolveWorkspace(AlgorithmExecutionLog execution,
                                               AlgorithmExecutionConfig config,
                                               AlgorithmWorkspaceManager workspaceManager) {
        return workspaceManager.resolve(execution, config);
    }

    @Override
    public <T> List<Path> prepareInput(AlgorithmExecutionContext<T> context) throws Exception {
        Path inputDirectory = context.getWorkspace().inputDirectory();
        Files.createDirectories(inputDirectory);
        if (context.getInputType() == AlgorithmInputType.JSON) {
            if (!(context.getBusinessData() instanceof JsonNode businessData)
                    || !businessData.isObject()) {
                throw new ServiceException("AP算法JSON输入必须为对象");
            }
            ObjectNode input = (ObjectNode) businessData.deepCopy();
            input.put("executionId", context.getExecution().getExecutionId());
            input.put("algorithmCode", context.getExecution().getAlgorithmCode());
            input.put("businessType", context.getExecution().getBusinessType());
            Path inputFile = inputDirectory.resolve("input.json");
            objectMapper.writeValue(inputFile.toFile(), input);
            return List.of(inputFile);
        }
        Path inputFile = context.getInputFile();
        if (context.getBusinessData() instanceof MultipartFile file) {
            String localFile = storageService.saveSubmittedFileLocally(
                    context.getExecution().getExecutionId(), file, context.getConfig());
            inputFile = Path.of(localFile);
            context.setInputFile(inputFile);
        }
        if (inputFile == null || !Files.isRegularFile(inputFile)) {
            throw new ServiceException("AP文件输入不存在");
        }
        Path targetFile = inputDirectory.resolve(inputFile.getFileName()).normalize();
        if (!inputFile.toAbsolutePath().normalize().equals(targetFile.toAbsolutePath().normalize())) {
            Files.copy(inputFile, targetFile, StandardCopyOption.REPLACE_EXISTING);
        }
        return List.of(targetFile);
    }

    @Override
    public AlgorithmProcessSpec buildCommand(AlgorithmExecutionContext<?> context) {
        return new AlgorithmProcessSpec(List.of(
                context.getConfig().getAlgorithmCode(),
                context.getWorkspace().inputDirectory().toString(),
                context.getWorkspace().outputDirectory().toString()), Map.of());
    }

    @Override
    public AlgorithmParseResult parseOutput(AlgorithmExecutionContext<?> context) throws Exception {
        Path output = context.getWorkspace().outputDirectory().resolve("output.json");
        if (!Files.isRegularFile(output)) {
            return new AlgorithmParseResult(true, "算法执行未产生输出文件，无需业务解析");
        }
        objectMapper.readTree(output.toFile());
        return new AlgorithmParseResult(true, "算法输出解析完成");
    }
}
