package com.hk.algorithm.strategy.defaultstrategy;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.model.DefaultAlgorithmInput;
import com.hk.algorithm.extension.AlgorithmInputFileGenerator;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * 默认 JSON 算法输入文件生成器。
 *
 * @author hk
 * @date 2026-07-28 15:52:43
 */
@Component
public class JsonAlgorithmInputFileGenerator implements AlgorithmInputFileGenerator<DefaultAlgorithmInput> {

    /**
     * JSON 数据转换器。
     */
    private final ObjectMapper objectMapper;

    /**
     * 创建默认 JSON 算法输入文件生成器。
     *
     * @param objectMapper JSON 数据转换器
     */
    public JsonAlgorithmInputFileGenerator(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * 将默认算法输入对象写入独立 JSON 文件。
     *
     * @param execution 当前算法执行日志
     * @param input 已组装的算法输入对象
     * @param inputDirectory 当前执行任务的受控输入目录
     * @return 已生成的输入文件路径列表
     * @throws Exception 目录创建或文件写入失败时抛出
     */
    @Override
    public List<Path> generate(AlgorithmExecutionLog execution,
                               DefaultAlgorithmInput input,
                               Path inputDirectory) throws Exception {
        Path inputPath = inputDirectory.resolve("input.json").toAbsolutePath().normalize();
        Files.createDirectories(inputDirectory);
        objectMapper.writeValue(inputPath.toFile(), input);
        return List.of(inputPath);
    }
}
