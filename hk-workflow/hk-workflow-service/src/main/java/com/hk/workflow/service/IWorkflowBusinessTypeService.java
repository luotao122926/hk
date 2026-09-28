package com.hk.workflow.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.workflow.domain.WorkflowBusinessType;
import com.hk.workflow.domain.dto.WorkflowBusinessTypeDTO;
import com.hk.workflow.domain.vo.WorkflowBusinessTypeVO;

import java.util.List;

/**
 * 工作流业务类型服务。
 *
 * @author hk
 * @date 2026-09-28 11:06:37
 */
public interface IWorkflowBusinessTypeService extends IService<WorkflowBusinessType> {

    /**
     * 按条件查询业务类型。
     *
     * @param query 查询条件
     * @return 业务类型列表
     */
    List<WorkflowBusinessTypeVO> selectList(WorkflowBusinessTypeDTO query);

    /**
     * 查询业务类型详情。
     *
     * @param id 记录标识
     * @return 业务类型详情
     */
    WorkflowBusinessTypeVO selectDetail(Long id);

    /**
     * 按稳定业务类型编码查询业务类型。
     *
     * @param businessType 业务类型编码
     * @return 业务类型，不存在时返回空
     */
    WorkflowBusinessTypeVO selectByBusinessType(String businessType);

    /**
     * 新增业务类型。
     *
     * @param dto 业务类型请求
     * @return 是否新增成功
     */
    boolean createBusinessType(WorkflowBusinessTypeDTO dto);

    /**
     * 修改业务类型。
     *
     * @param dto 业务类型请求
     * @return 是否修改成功
     */
    boolean updateBusinessType(WorkflowBusinessTypeDTO dto);

    /**
     * 修改业务类型状态。
     *
     * @param id 记录标识
     * @param status 状态
     * @param version 期望版本
     * @return 是否修改成功
     */
    boolean updateStatus(Long id, String status, Integer version);

    /**
     * 使用乐观锁切换当前发布的表单和流程版本。
     *
     * @param id 业务类型记录标识
     * @param formVersionId 表单版本标识
     * @param processVersionId 流程版本标识
     * @param version 期望版本
     * @return 是否更新成功
     */
    boolean updateCurrentVersions(Long id, Long formVersionId, Long processVersionId, Integer version);
}
