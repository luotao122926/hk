package com.hk.algorithm.component.ap;

import com.hk.algorithm.component.AbstractFileDataHandler;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import com.hk.algorithm.domain.model.AlgorithmDataContext;
import com.hk.algorithm.domain.model.AlgorithmParseResult;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * 生产计划业务文件输入处理器，将上传文件放入标准输入目录并复用业务输出处理逻辑。
 *
 * @author hk
 * @date 2026-08-28 10:00:00
 */
@Component
public class ApAlgorithmFileDataHandler extends AbstractFileDataHandler {

    private final ApAlgorithmJsonDataHandler jsonDataHandler;

    /**
     * 创建生产计划业务文件输入处理器。
     *
     * @param fileHandler            生产计划业务算法文件处理器
     * @param jsonDataHandler       生产计划业务JSON输入和输出处理器
     */
    public ApAlgorithmFileDataHandler(ApAlgorithmFileHandler fileHandler,
                                      ApAlgorithmJsonDataHandler jsonDataHandler) {
        super(fileHandler);
        this.jsonDataHandler = jsonDataHandler;
    }

    /**
     * 获取当前处理器支持的业务类型。
     *
     * @return 生产计划业务类型
     */
    @Override
    public AlgorithmBusinessType getBusinessType() {
        return AlgorithmBusinessType.AP;
    }

    /**
     * 将上传文件按原始名称复制到算法标准输入目录。
     *
     * @param execution      当前算法执行日志
     * @param localFile      已下载的本地暂存文件
     * @param inputDirectory 算法标准输入目录
     * @throws Exception 输入目录创建或文件复制失败时抛出
     */
    @Override
    protected void prepareFileInput(AlgorithmExecutionLog execution,
                                    Path localFile,
                                    Path inputDirectory) throws Exception {
        Files.createDirectories(inputDirectory);
        Files.copy(localFile, inputDirectory.resolve(localFile.getFileName()),
                StandardCopyOption.REPLACE_EXISTING);
    }

    /**
     * 复用生产计划业务处理器解析算法输出文件。
     *
     * @param context 算法输出文件上下文
     * @return 算法输出业务处理结果
     * @throws Exception 输出解析或业务数据处理失败时抛出
     */
    @Override
    public AlgorithmParseResult processOutput(AlgorithmDataContext<?> context) throws Exception {
        return jsonDataHandler.processOutput(context);
    }
}
