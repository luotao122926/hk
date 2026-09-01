package com.hk.algorithm.extension;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import com.hk.algorithm.domain.enums.AlgorithmInputType;
import com.hk.algorithm.domain.model.AlgorithmExecutionContext;
import com.hk.algorithm.domain.model.AlgorithmParseResult;
import com.hk.algorithm.domain.model.AlgorithmProcessSpec;
import com.hk.algorithm.domain.model.ApAlgorithmInput;
import com.hk.common.core.exception.ServiceException;
import org.springframework.stereotype.Component;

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

    /**
     * 创建AP算法业务扩展。
     *
     * @param objectMapper JSON数据转换器
     */
    public ApAlgorithmExtension(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public AlgorithmBusinessType getBusinessType() {
        return AlgorithmBusinessType.AP;
    }

    @Override
    public void prepareInput(AlgorithmExecutionContext context) throws Exception {
        Path inputDirectory = context.getWorkspace().inputDirectory();
        Files.createDirectories(inputDirectory);
        if (context.getInputType() == AlgorithmInputType.JSON) {
            ApAlgorithmInput input = new ApAlgorithmInput();
            input.setExecutionId(context.getExecution().getExecutionId());
            input.setAlgorithmCode(context.getExecution().getAlgorithmCode());
            input.setBusinessType(context.getExecution().getBusinessType());
            input.setInputData(context.getBusinessData().deepCopy());
            objectMapper.writeValue(inputDirectory.resolve("input.json").toFile(), input);
            return;
        }
        Path inputFile = context.getInputFile();
        if (inputFile == null || !Files.isRegularFile(inputFile)) {
            throw new ServiceException("AP文件输入不存在");
        }
        Path targetFile = inputDirectory.resolve(inputFile.getFileName()).normalize();
        if (!inputFile.toAbsolutePath().normalize().equals(targetFile.toAbsolutePath().normalize())) {
            Files.copy(inputFile, targetFile, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    @Override
    public AlgorithmProcessSpec buildCommand(AlgorithmExecutionContext context) {
        return new AlgorithmProcessSpec(List.of(
                context.getConfig().getAlgorithmCode(),
                context.getWorkspace().inputDirectory().toString(),
                context.getWorkspace().outputDirectory().toString()), Map.of());
    }

    @Override
    public AlgorithmParseResult parseOutput(AlgorithmExecutionContext context) throws Exception {
        Path output = context.getWorkspace().outputDirectory().resolve("output.json");
        if (!Files.isRegularFile(output)) {
            return new AlgorithmParseResult(true, "算法执行未产生输出文件，无需业务解析");
        }
        objectMapper.readTree(output.toFile());
        return new AlgorithmParseResult(true, "算法输出解析完成");
    }
}
