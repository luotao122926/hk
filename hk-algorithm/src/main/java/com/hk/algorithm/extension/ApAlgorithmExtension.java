package com.hk.algorithm.extension;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.algorithm.domain.AlgorithmExecutionConfig;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import com.hk.algorithm.domain.enums.AlgorithmInputType;
import com.hk.algorithm.domain.model.AlgorithmExecutionContext;
import com.hk.algorithm.domain.model.AlgorithmParseResult;
import com.hk.algorithm.domain.model.ApAlgorithmInput;
import com.hk.common.core.exception.ServiceException;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * AP 算法业务扩展，统一处理 JSON 和文件输入以及输出解析。
 *
 * @author hk
 * @date 2026-08-31 10:00:00
 */
@Component
public class ApAlgorithmExtension implements AlgorithmBusinessExtension {

    private final ObjectMapper objectMapper;

    /**
     * 创建 AP 算法业务扩展。
     *
     * @param objectMapper JSON 数据转换器
     */
    public ApAlgorithmExtension(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public AlgorithmBusinessType getBusinessType() {
        return AlgorithmBusinessType.AP;
    }

    @Override
    public Path resolveInputDirectory(AlgorithmExecutionLog execution, AlgorithmExecutionConfig config) {
        return Path.of(config.getAlgorithmRoot()).toAbsolutePath().normalize().resolve("input")
                .resolve(String.valueOf(execution.getExecutionId()));
    }

    @Override
    public Path resolveOutputDirectory(AlgorithmExecutionLog execution, AlgorithmExecutionConfig config) {
        return Path.of(config.getAlgorithmRoot()).toAbsolutePath().normalize().resolve("output")
                .resolve(String.valueOf(execution.getExecutionId()));
    }

    @Override
    public void prepareInput(AlgorithmExecutionContext context) throws Exception {
        Files.createDirectories(context.getInputDirectory());
        if (context.getInputType() == AlgorithmInputType.JSON) {
            ApAlgorithmInput input = new ApAlgorithmInput();
            input.setExecutionId(context.getExecution().getExecutionId());
            input.setAlgorithmCode(context.getExecution().getAlgorithmCode());
            input.setBusinessType(context.getExecution().getBusinessType());
            input.setInputData(context.getBusinessData().deepCopy());
            objectMapper.writeValue(context.getInputDirectory().resolve("input.json").toFile(), input);
            return;
        }
        Path staged = context.getStagedInputFile();
        if (staged == null || !Files.isRegularFile(staged)) {
            throw new ServiceException("AP 文件输入暂存文件不存在");
        }
        Path inputFile = context.getInputDirectory().resolve(staged.getFileName()).normalize();
        if (!staged.toAbsolutePath().normalize().equals(inputFile.toAbsolutePath().normalize())) {
            Files.copy(staged, inputFile, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    @Override
    public AlgorithmParseResult parseOutput(AlgorithmExecutionContext context) throws Exception {
        Path output = context.getOutputDirectory().resolve("output.json");
        if (!Files.isRegularFile(output)) {
            return new AlgorithmParseResult(true, "算法执行未产生输出文件，无需业务解析");
        }
        objectMapper.readTree(output.toFile());
        return new AlgorithmParseResult(true, "算法输出解析完成");
    }
}
