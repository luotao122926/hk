package com.hk.algorithm.component.ap;

import com.hk.algorithm.component.AbstractAlgorithmFileHandler;
import com.hk.algorithm.config.AlgorithmExecutionProperties;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import com.hk.common.core.exception.ServiceException;
import org.springframework.stereotype.Component;

import java.nio.file.Path;

/**
 * AP业务算法文件处理器，负责本地目录规则解析，归档上传、下载和清理复用公共实现模板。
 *
 * @author hk
 * @date 2026-08-14 14:00:00
 */
@Component
public class ApAlgorithmFileHandler extends AbstractAlgorithmFileHandler {

    /**
     * AP算法输入文件目录名称。
     */
    private static final String INPUT_DIRECTORY = "input";

    /**
     * AP算法输出文件目录名称。
     */
    private static final String OUTPUT_DIRECTORY = "output";

    /**
     * AP算法状态文件名称。
     */
    private static final String STATUS_FILE = "status.json";

    /**
     * AP算法运行日志文件名称。
     */
    private static final String LOG_FILE = "run.log";

    /**
     * AP算法文件传输临时目录名称。
     */
    private static final String TRANSFER_DIRECTORY = ".transfer";

    /**
     * 创建AP业务算法文件处理器。
     *
     * @param properties 算法执行配置
     */
    public ApAlgorithmFileHandler(AlgorithmExecutionProperties properties) {
        super(AlgorithmBusinessType.AP, properties);
    }

    /**
     * 获取AP算法执行对应的本地工作目录。
     *
     * @param execution 算法执行日志
     * @return 本地工作目录
     */
    @Override
    public Path resolveWorkDirectory(AlgorithmExecutionLog execution) {
        Path scriptRoot = properties.getScriptRoot().toAbsolutePath().normalize();
        Path workDirectory = scriptRoot.resolve(String.valueOf(execution.getExecutionId())).normalize();
        if (!workDirectory.startsWith(scriptRoot)) {
            throw new ServiceException("AP算法执行目录超出受控根目录");
        }
        return workDirectory;
    }

    /**
     * 获取AP算法输入文件目录。
     *
     * @param execution 算法执行日志
     * @return 输入文件目录
     */
    @Override
    public Path resolveInputDirectory(AlgorithmExecutionLog execution) {
        return resolveWorkDirectory(execution).resolve(INPUT_DIRECTORY);
    }

    /**
     * 获取AP算法输出文件目录。
     *
     * @param execution 算法执行日志
     * @return 输出文件目录
     */
    @Override
    public Path resolveOutputDirectory(AlgorithmExecutionLog execution) {
        return resolveWorkDirectory(execution).resolve(OUTPUT_DIRECTORY);
    }

    /**
     * 获取AP算法状态文件路径。
     *
     * @param execution 算法执行日志
     * @return 状态文件路径
     */
    @Override
    public Path resolveStatusPath(AlgorithmExecutionLog execution) {
        return resolveWorkDirectory(execution).resolve(STATUS_FILE);
    }

    /**
     * 获取AP算法运行日志文件路径。
     *
     * @param execution 算法执行日志
     * @return 运行日志文件路径
     */
    @Override
    public Path resolveLogPath(AlgorithmExecutionLog execution) {
        return resolveWorkDirectory(execution).resolve(LOG_FILE);
    }

    /**
     * 获取AP算法文件传输临时目录。
     *
     * @param execution 算法执行日志
     * @return 文件传输临时目录
     */
    @Override
    public Path resolveTransferDirectory(AlgorithmExecutionLog execution) {
        Path scriptRoot = properties.getScriptRoot().toAbsolutePath().normalize();
        Path transferRoot = scriptRoot.resolve(TRANSFER_DIRECTORY).normalize();
        Path transferDirectory = transferRoot.resolve(String.valueOf(execution.getExecutionId())).normalize();
        if (!transferDirectory.startsWith(transferRoot)) {
            throw new ServiceException("AP算法文件传输目录超出受控根目录");
        }
        return transferDirectory;
    }
}
