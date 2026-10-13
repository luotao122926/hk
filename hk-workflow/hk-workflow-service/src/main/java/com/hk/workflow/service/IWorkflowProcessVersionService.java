package com.hk.workflow.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.domain.WorkflowProcessVersion;
import com.hk.workflow.domain.dto.WorkflowProcessPublishDTO;
import com.hk.workflow.domain.dto.WorkflowProcessVersionDTO;
import com.hk.workflow.domain.dto.WorkflowProcessVersionQueryDTO;
import com.hk.workflow.domain.vo.WorkflowProcessVersionVO;

import java.util.List;

/**
 * 工作流流程版本服务。
 *
 * @author hk
 * @date 2026-10-08 11:01:10
 */
public interface IWorkflowProcessVersionService extends IService<WorkflowProcessVersion> {

    /**
     * 保存并校验流程版本草稿。
     *
     * @param dto 流程版本草稿请求
     * @return 保存后的流程版本
     */
    WorkflowProcessVersionVO saveDraft(WorkflowProcessVersionDTO dto);

    /**
     * 分页查询流程设计版本及流程定义核心字段。
     *
     * @param query 流程版本查询条件
     * @return 流程版本列表
     */
    List<WorkflowProcessVersionVO> selectList(WorkflowProcessVersionQueryDTO query);

    /**
     * 按稳定定义编码查询流程版本，避免前端雪花主键精度损失。
     *
     * @param definitionCode 流程定义编码
     * @return 流程版本列表
     */
    List<WorkflowProcessVersionVO> selectVersionListByDefinitionCode(String definitionCode);

    /**
     * 查询指定流程定义的流程版本列表。
     *
     * @param definitionId 流程定义标识
     * @return 流程版本列表
     */
    List<WorkflowProcessVersionVO> selectVersionList(Long definitionId);

    /**
     * 查询所有可发起的已发布流程版本。
     *
     * @return 已发布流程版本列表
     */
    List<WorkflowProcessVersionVO> selectPublishedList();

    /**
     * 查询指定业务类型当前生效的已发布流程版本。
     *
     * @param businessType 工作流业务类型
     * @return 当前生效流程版本
     * @throws ServiceException 业务类型未配置已发布流程时抛出
     */
    WorkflowProcessVersion selectCurrentPublishedByBusinessType(String businessType);

    /**
     * 查询流程版本详情。
     *
     * @param id 流程版本标识
     * @return 流程版本详情
     */
    WorkflowProcessVersionVO selectDetail(Long id);

    /**
     * 校验并发布流程画布版本，同时部署对应的 BPMN 定义。
     *
     * @param dto 流程版本发布请求
     * @throws ServiceException 流程不存在、版本状态不正确或乐观锁冲突时抛出
     */
    void publish(WorkflowProcessPublishDTO dto);

    /**
     * 更新流程版本的发布信息。
     *
     * @param version 待发布流程版本
     * @throws ServiceException 乐观锁冲突时抛出
     */
    void publishVersion(WorkflowProcessVersion version);
}
