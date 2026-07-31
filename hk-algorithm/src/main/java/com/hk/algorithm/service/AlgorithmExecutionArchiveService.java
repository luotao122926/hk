package com.hk.algorithm.service;

import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.component.AlgorithmBusinessComponentRegistry;
import com.hk.algorithm.domain.enums.AlgorithmFileScene;
import com.hk.algorithm.domain.model.AlgorithmFileContext;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.file.domain.FileDownloadResult;
import org.springframework.stereotype.Service;

/**
 * 算法执行归档下载服务，按执行日志定位 hk-common-file 中的最终归档。
 *
 * @author hk
 * @date 2026-07-29 10:30:00
 */
@Service
public class AlgorithmExecutionArchiveService {

    /**
     * 算法执行状态服务。
     */
    private final AlgorithmExecutionStateService stateService;

    /**
     * 算法执行文件传输服务。
     */
    private final AlgorithmBusinessComponentRegistry componentRegistry;

    /**
     * 创建算法执行归档下载服务。
     *
     * @param stateService 算法执行状态服务
     * @param componentRegistry 算法业务组件注册中心
     */
    public AlgorithmExecutionArchiveService(AlgorithmExecutionStateService stateService,
                                            AlgorithmBusinessComponentRegistry componentRegistry) {
        this.stateService = stateService;
        this.componentRegistry = componentRegistry;
    }

    /**
     * 打开指定执行任务在 hk-common-file 中保存的最终 ZIP 归档。
     *
     * @param executionId 执行日志主键
     * @return hk-common-file 文件下载结果
     * @throws Exception 文件存储读取失败时抛出
     */
    public FileDownloadResult openArchive(Long executionId) throws Exception {
        AlgorithmExecutionLog execution = stateService.getRequired(executionId);
        FileDownloadResult result = componentRegistry.getRequired(execution).fileHandler().openArchive(
                AlgorithmFileContext.builder()
                        .execution(execution)
                        .scene(AlgorithmFileScene.FINAL_ARCHIVE)
                        .build());
        if (result == null || (result.getInputStream() == null && isBlank(result.getDownloadUrl()))) {
            throw new ServiceException("hk-common-file 未返回可下载的算法执行归档: " + executionId);
        }
        return result;
    }

    /**
     * 判断文本是否为空。
     *
     * @param value 待判断文本
     * @return 文本是否为空
     */
    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
