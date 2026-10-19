package com.hk.workflow.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.workflow.core.model.WorkflowDataNode;
import com.hk.workflow.domain.WorkflowApplicationData;

import java.util.List;

/**
 * 申请字段快照的批量保存与聚合读取服务。
 *
 * @author hk
 * @date 2026-10-12 15:00:00
 */
public interface IWorkflowApplicationDataService extends IService<WorkflowApplicationData> {

    /**
     * 收集树节点并一次批量持久化。
     *
     * @param applicationId 申请标识
     * @param nodes         已校验节点
     * @param operator      操作人
     */
    void saveSnapshot(Long applicationId, List<WorkflowDataNode> nodes, String operator);

    /**
     * 一次读取当前申请的全部字段并重建层级。
     *
     * @param applicationId 申请标识
     * @return 字段树
     */
    List<WorkflowDataNode> readSnapshot(Long applicationId);
}

