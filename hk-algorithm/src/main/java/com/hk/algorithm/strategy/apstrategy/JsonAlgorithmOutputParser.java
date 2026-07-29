package com.hk.algorithm.strategy.apstrategy;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.extension.AlgorithmOutputParser;
import org.springframework.stereotype.Component;

import java.nio.file.Path;

/**
 * AP 业务 JSON 算法输出文件解析器。
 *
 * @author hk
 * @date 2026-07-29 14:50:00
 */
@Component
public class JsonAlgorithmOutputParser implements AlgorithmOutputParser<JsonNode> {

    /**
     * JSON 数据转换器。
     */
    private final ObjectMapper objectMapper;

    /**
     * 创建 AP 业务 JSON 算法输出文件解析器。
     *
     * @param objectMapper JSON 数据转换器
     */
    public JsonAlgorithmOutputParser(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * 将算法输出文件解析为 JSON 树。
     *
     * @param execution 当前算法执行日志
     * @param outputDirectory 当前执行任务的受控输出目录
     * @return 算法输出 JSON 树
     * @throws Exception 输出文件读取或 JSON 解析失败时抛出
     */
    @Override
    public JsonNode parse(AlgorithmExecutionLog execution, Path outputDirectory) throws Exception {
        return objectMapper.readTree(outputDirectory.resolve("output.json").toFile());
    }
}
