package com.hk.algorithm.component;

import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.model.AlgorithmFileContext;
import com.hk.common.file.domain.FileDownloadResult;

import java.nio.file.Path;

/**
 * 单个业务类型的算法输入、输出和文件处理能力。
 *
 * @author hk
 * @date 2026-07-31 10:00:00
 */
public interface AlgorithmFileHandler extends AlgorithmBusinessComponent {

    /**
     * 获取当前业务算法执行对应的本地工作目录。
     *
     * @param execution 算法执行日志
     * @return 本地工作目录
     */
    Path resolveWorkDirectory(AlgorithmExecutionLog execution);

    /**
     * 获取当前业务算法的输入文件目录。
     *
     * @param execution 算法执行日志
     * @return 输入文件目录
     */
    Path resolveInputDirectory(AlgorithmExecutionLog execution);

    /**
     * 获取当前业务算法的输出文件目录。
     *
     * @param execution 算法执行日志
     * @return 输出文件目录
     */
    Path resolveOutputDirectory(AlgorithmExecutionLog execution);

    /**
     * 获取当前业务算法的状态文件路径。
     *
     * @param execution 算法执行日志
     * @return 状态文件路径
     */
    Path resolveStatusPath(AlgorithmExecutionLog execution);

    /**
     * 获取当前业务算法的运行日志文件路径。
     *
     * @param execution 算法执行日志
     * @return 运行日志文件路径
     */
    Path resolveLogPath(AlgorithmExecutionLog execution);

    /**
     * 获取当前业务算法归档上传和下载使用的临时目录。
     *
     * @param execution 算法执行日志
     * @return 文件传输临时目录
     */
    Path resolveTransferDirectory(AlgorithmExecutionLog execution);

    /**
     * 上传当前文件场景对应的业务文件。
     *
     * @param context 算法文件上下文
     * @throws Exception 文件上传失败时抛出
     */
    void upload(AlgorithmFileContext context) throws Exception;

    /**
     * 下载并准备当前文件场景对应的本地文件。
     *
     * @param context 算法文件上下文
     * @throws Exception 文件下载或本地准备失败时抛出
     */
    void download(AlgorithmFileContext context) throws Exception;

    /**
     * 打开前端下载使用的最终归档。
     *
     * @param context 算法文件上下文
     * @return 文件下载结果
     * @throws Exception 文件读取失败时抛出
     */
    FileDownloadResult openArchive(AlgorithmFileContext context) throws Exception;

    /**
     * 清理当前执行任务不再需要的临时文件。
     *
     * @param context 算法文件上下文
     * @throws Exception 文件清理失败时抛出
     */
    void cleanup(AlgorithmFileContext context) throws Exception;
}
