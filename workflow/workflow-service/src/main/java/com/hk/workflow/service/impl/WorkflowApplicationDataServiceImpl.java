package com.hk.workflow.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.workflow.constant.WorkflowPersistenceConstants;
import com.hk.workflow.core.enums.WorkflowDataNodeType;
import com.hk.workflow.core.model.WorkflowDataNode;
import com.hk.workflow.core.model.WorkflowFieldDefinition;
import com.hk.workflow.domain.WorkflowApplicationData;
import com.hk.workflow.mapper.WorkflowApplicationDataMapper;
import com.hk.workflow.service.IWorkflowApplicationDataService;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 按申请保存字段行，递归过程不访问数据库。
 *
 * @author hk
 * @date 2026-10-13 15:18:19
 */
@Service
public class WorkflowApplicationDataServiceImpl
        extends BaseServiceImpl<WorkflowApplicationDataMapper, WorkflowApplicationData, Void>
        implements IWorkflowApplicationDataService {


    /**
     * 在所属提交事务内批量保存全部数据节点。
     *
     * @param applicationId 申请标识
     * @param nodes         已校验节点
     * @param operator      操作人
     */
    @Override
    public void saveSnapshot(Long applicationId, List<WorkflowDataNode> nodes, String operator) {
        List<WorkflowApplicationData> rows = new ArrayList<>();
        flatten(applicationId, WorkflowPersistenceConstants.ROOT_DATA_PARENT_ID, "", nodes, operator, new Date(), rows);
        if (rows.size() > WorkflowPersistenceConstants.MAX_APPLICATION_DATA_ROWS) {
            throw new ServiceException("申请字段数据超过" + WorkflowPersistenceConstants.MAX_APPLICATION_DATA_ROWS + "条");
        }
        Map<Long, WorkflowApplicationData> parents = new HashMap<>();
        rows.forEach(row -> parents.put(row.getId(), row));
        for (WorkflowApplicationData row : rows) {
            WorkflowApplicationData parent = parents.get(row.getParentId());
            if (parent != null) {
                row.setParentFieldKey(parent.getFieldKey());
                row.setParentFieldLabel(parent.getFieldLabel());
            }
        }
        if (baseMapper.batchInsert(rows) != rows.size()) {
            throw new ServiceException("申请字段数据保存不完整");
        }
    }

    /**
     * 收集父子节点，提前生成主键及完整字段路径。
     *
     * @param applicationId 申请标识
     * @param parentId      父节点标识
     * @param prefix        父路径
     * @param nodes         当前层节点
     * @param operator      操作人
     * @param now           提交时间
     * @param rows          待插入记录
     */
    private void flatten(Long applicationId, Long parentId, String prefix, List<WorkflowDataNode> nodes,
                         String operator, Date now, List<WorkflowApplicationData> rows) {
        for (int index = 0; index < nodes.size(); index++) {
            WorkflowDataNode node = nodes.get(index);
            WorkflowFieldDefinition field = node.field();
            String path = WorkflowDataNodeType.ROW.name().equals(node.nodeType()) ? prefix + "[" + index + "]"
                    : prefix.isEmpty() ? field.key() : prefix + "." + field.key();
            if (path.length() > WorkflowPersistenceConstants.MAX_FIELD_PATH_LENGTH || rows.size() >= WorkflowPersistenceConstants.MAX_APPLICATION_DATA_ROWS) {
                throw new ServiceException("申请字段路径或数据数量超限");
            }
            WorkflowApplicationData row = new WorkflowApplicationData();
            row.setId(IdWorker.getId());
            row.setApplicationId(applicationId);
            row.setParentId(parentId);
            row.setNodeType(node.nodeType());
            row.setFieldKey(field.key());
            row.setFieldPath(path);
            row.setFieldLabel(field.label());
            row.setDataType(field.dataType().name());
            row.setStorageValueJson(JSON.toJSONString(node.storageValue()));
            row.setDisplayValueJson(JSON.toJSONString(node.displayValue()));
            row.setOrderNum(index);
            row.setFieldConfigJson(JSON.toJSONString(field));
            row.setCreateBy(operator);
            row.setUpdateBy(operator);
            row.setCreateTime(now);
            row.setUpdateTime(now);
            rows.add(row);
            flatten(applicationId, row.getId(), path, node.children(), operator, now, rows);
        }
    }

    /**
     * 查询全部字段并按父节点组装，避免循环查询。
     *
     * @param applicationId 申请标识
     * @return 字段树
     */
    @Override
    public List<WorkflowDataNode> readSnapshot(Long applicationId) {
        List<WorkflowApplicationData> rows = list(new LambdaQueryWrapper<WorkflowApplicationData>()
                .eq(WorkflowApplicationData::getApplicationId, applicationId)
                .orderByAsc(WorkflowApplicationData::getOrderNum, WorkflowApplicationData::getId));
        Map<Long, List<WorkflowApplicationData>> grouped = new HashMap<>();
        for (WorkflowApplicationData row : rows) {
            grouped.computeIfAbsent(row.getParentId(), key -> new ArrayList<>()).add(row);
        }
        return tree(WorkflowPersistenceConstants.ROOT_DATA_PARENT_ID, grouped);
    }

    /**
     * 从内存记录重建父子关系。
     *
     * @param parentId 父标识
     * @param grouped  按父标识聚合的记录
     * @return 当前层快照
     */
    private List<WorkflowDataNode> tree(Long parentId, Map<Long, List<WorkflowApplicationData>> grouped) {
        List<WorkflowDataNode> result = new ArrayList<>();
        for (WorkflowApplicationData row : grouped.getOrDefault(parentId, List.of())) {
            result.add(new WorkflowDataNode(JSON.parseObject(row.getFieldConfigJson(), WorkflowFieldDefinition.class),
                    row.getNodeType(), JSON.parse(row.getStorageValueJson()), JSON.parse(row.getDisplayValueJson()),
                    tree(row.getId(), grouped)));
        }
        return List.copyOf(result);
    }


}
