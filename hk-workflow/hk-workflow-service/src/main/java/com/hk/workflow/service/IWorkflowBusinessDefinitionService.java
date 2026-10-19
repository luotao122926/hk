package com.hk.workflow.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.workflow.domain.WorkflowBusinessDefinition;
import com.hk.workflow.domain.dto.WorkflowBusinessDefinitionDTO;
import com.hk.workflow.domain.vo.WorkflowBusinessDefinitionVO;

import java.util.List;

/**
 * 工作流业务定义服务。
 *
 * @author hk
 * @date 2026-10-08 11:01:10
 */
public interface IWorkflowBusinessDefinitionService extends IService<WorkflowBusinessDefinition> {

    /**
     * 按条件查询业务类型。
     *
     * @param query 查询条件
     * @return 业务类型列表
     */
    List<WorkflowBusinessDefinitionVO> selectList(WorkflowBusinessDefinitionDTO query);

    /**
     * 查询业务类型详情。
     *
     * @param id 记录标识
     * @return 业务类型详情
     */
    WorkflowBusinessDefinitionVO selectDetail(Long id);

    /**
     * 查询并锁定业务定义，保证同一业务类型的发布操作串行执行。
     *
     * @param id 业务类型记录标识
     * @return 被锁定的业务定义，不存在时返回空
     */
    WorkflowBusinessDefinition selectByIdForUpdate(Long id);

    /**
     * 新增业务类型。
     *
     * @param dto 业务类型请求
     * @return 是否新增成功
     */
    boolean createBusinessDefinition(WorkflowBusinessDefinitionDTO dto);

    /**
     * 修改业务类型。
     *
     * @param dto 业务类型请求
     * @return 是否修改成功
     */
    boolean updateBusinessDefinition(WorkflowBusinessDefinitionDTO dto);

    /**
     * 修改业务类型状态。
     *
     * @param id      记录标识
     * @param status  状态
     * @param version 期望版本
     * @return 是否修改成功
     */
    boolean updateStatus(Long id, String status, Integer version);

}
