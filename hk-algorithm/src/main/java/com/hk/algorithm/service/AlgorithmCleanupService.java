package com.hk.algorithm.service;

import com.hk.algorithm.domain.AlgorithmExecutionConfig;
import com.hk.algorithm.domain.enums.AlgorithmLocalFilePolicy;
import com.hk.algorithm.domain.model.AlgorithmWorkspace;
import org.springframework.stereotype.Service;

/**
 * 算法本地文件清理服务，按照执行阶段和配置策略统一释放工作空间。
 *
 * @author hk
 * @date 2026-09-01 10:00:00
 */
@Service
public class AlgorithmCleanupService {

    private final AlgorithmWorkspaceManager workspaceManager;

    /**
     * 创建算法本地文件清理服务。
     *
     * @param workspaceManager 算法工作空间管理服务
     */
    public AlgorithmCleanupService(AlgorithmWorkspaceManager workspaceManager) {
        this.workspaceManager = workspaceManager;
    }

    /**
     * 清理已经上传的输入组装工作空间。
     *
     * @param workspace 算法工作空间
     */
    public void cleanupInputWorkspace(AlgorithmWorkspace workspace) {
        workspaceManager.delete(workspace);
    }

    /**
     * 清理已经完成结果交接的执行节点工作空间。
     *
     * @param workspace 算法工作空间
     */
    public void cleanupExecutionWorkspace(AlgorithmWorkspace workspace) {
        workspaceManager.delete(workspace);
    }

    /**
     * 根据配置和结果处理状态决定是否删除本地结果文件。
     *
     * @param workspace 算法工作空间
     * @param config 算法执行配置
     * @param success 结果解析和上传是否成功
     */
    public void cleanupResultWorkspace(AlgorithmWorkspace workspace,
                                       AlgorithmExecutionConfig config,
                                       boolean success) {
        AlgorithmLocalFilePolicy policy = config.getLocalFilePolicy() == null
                ? AlgorithmLocalFilePolicy.DELETE : config.getLocalFilePolicy();
        if (policy == AlgorithmLocalFilePolicy.DELETE
                || (policy == AlgorithmLocalFilePolicy.KEEP_ON_FAILURE && success)) {
            workspaceManager.delete(workspace);
        }
    }
}
