package com.hk.algorithm.component;

import com.hk.algorithm.domain.model.AlgorithmFileContext;
import com.hk.algorithm.domain.model.AlgorithmParseResult;
import com.hk.common.file.domain.FileDownloadResult;

/**
 * 单个业务类型的算法输入、输出和文件处理能力。
 *
 * @author hk
 * @date 2026-07-29 11:30:00
 */
public interface AlgorithmFileHandler extends AlgorithmBusinessComponent {

    /**
     * 组装算法输入文件。
     *
     * @param context 算法文件上下文
     * @throws Exception 输入数据组装失败时抛出
     */
    void prepareInput(AlgorithmFileContext context) throws Exception;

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
     * 解析算法输出并执行对应业务处理。
     *
     * @param context 算法文件上下文
     * @return 算法输出业务处理结果
     * @throws Exception 输出解析或业务处理失败时抛出
     */
    AlgorithmParseResult processOutput(AlgorithmFileContext context) throws Exception;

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
