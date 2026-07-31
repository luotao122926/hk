package com.hk.algorithm.component.ap;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.algorithm.component.AlgorithmDataHandler;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import com.hk.algorithm.domain.model.AlgorithmAssemblyContext;
import com.hk.algorithm.domain.model.AlgorithmFileContext;
import com.hk.algorithm.domain.model.AlgorithmParseResult;
import com.hk.algorithm.domain.model.ApAlgorithmInput;
import com.hk.algorithm.support.AlgorithmExecutionPathResolver;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.stream.Stream;

/**
 * AP业务算法数据处理器，负责输入文件生成、输出解析和业务结果处理。
 *
 * @author hk
 * @date 2026-07-29 20:10:00
 */
@Component
public class ApAlgorithmDataHandler implements AlgorithmDataHandler<JsonNode> {

    /**
     * AP业务请求数据类型引用。
     */
    private static final TypeReference<JsonNode> REQUEST_TYPE = new TypeReference<>() {
    };

    /**
     * JSON数据转换器。
     */
    private final ObjectMapper objectMapper;

    /**
     * 算法执行路径解析器。
     */
    private final AlgorithmExecutionPathResolver pathResolver;

    /**
     * 创建AP业务算法数据处理器。
     *
     * @param objectMapper JSON数据转换器
     * @param pathResolver 算法执行路径解析器
     */
    public ApAlgorithmDataHandler(ObjectMapper objectMapper,
                                  AlgorithmExecutionPathResolver pathResolver) {
        this.objectMapper = objectMapper;
        this.pathResolver = pathResolver;
    }

    /**
     * 获取当前处理器支持的业务类型。
     *
     * @return AP业务类型
     */
    @Override
    public AlgorithmBusinessType getBusinessType() {
        return AlgorithmBusinessType.AP;
    }

    /**
     * 获取AP业务请求数据类型。
     *
     * @return AP业务请求数据类型引用
     */
    @Override
    public TypeReference<JsonNode> getRequestType() {
        return REQUEST_TYPE;
    }

    /**
     * 将AP业务请求组装为算法JSON输入文件。
     *
     * @param context 已完成类型绑定和校验的输入组装上下文
     * @throws Exception 输入目录创建或JSON文件写入失败时抛出
     */
    @Override
    public void prepareInput(AlgorithmAssemblyContext<JsonNode> context) throws Exception {
        AlgorithmExecutionLog execution = context.execution();
        ApAlgorithmInput input = new ApAlgorithmInput();
        input.setExecutionId(execution.getExecutionId());
        input.setAlgorithmCode(execution.getAlgorithmCode());
        input.setBusinessType(execution.getBusinessType());
        input.setInputData(context.businessData().deepCopy());
        Path inputDirectory = pathResolver.resolveInputDirectory(execution.getExecutionId());
        Files.createDirectories(inputDirectory);
        objectMapper.writeValue(inputDirectory.resolve("input.json").toFile(), input);
    }

    /**
     * 解析AP算法JSON输出并完成对应业务处理。
     *
     * @param context 算法输出文件上下文
     * @return AP算法输出业务处理结果
     * @throws Exception 输出文件读取或解析失败时抛出
     */
    @Override
    public AlgorithmParseResult processOutput(AlgorithmFileContext context) throws Exception {
        Path outputDirectory = pathResolver.resolveOutputDirectory(context.getExecution().getExecutionId());
        if (!hasFiles(outputDirectory)) {
            return new AlgorithmParseResult(true, "算法执行未产生输出文件，无需业务解析");
        }
        JsonNode output = objectMapper.readTree(outputDirectory.resolve("output.json").toFile());
        return handleResult(context.getExecution(), context.getResultCode(), output);
    }

    /**
     * 承接AP算法输出对象并执行第三方业务数据处理。
     *
     * @param execution 当前算法执行日志
     * @param resultCode 算法进程结果编码
     * @param output 已解析的算法输出JSON树
     * @return AP算法业务处理结果
     */
    private AlgorithmParseResult handleResult(AlgorithmExecutionLog execution,
                                              String resultCode,
                                              JsonNode output) {
        return new AlgorithmParseResult(true, "算法输出解析完成");
    }

    /**
     * 判断目录中是否包含普通文件。
     *
     * @param directory 待检查目录
     * @return 是否包含普通文件
     * @throws Exception 目录遍历失败时抛出
     */
    private boolean hasFiles(Path directory) throws Exception {
        if (!Files.isDirectory(directory, LinkOption.NOFOLLOW_LINKS)) {
            return false;
        }
        try (Stream<Path> paths = Files.walk(directory)) {
            return paths.anyMatch(path -> Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS));
        }
    }
}
