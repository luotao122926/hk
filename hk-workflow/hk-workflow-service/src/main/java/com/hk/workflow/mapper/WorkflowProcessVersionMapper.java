package com.hk.workflow.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.workflow.domain.WorkflowProcessVersion;
import com.hk.workflow.domain.dto.WorkflowProcessVersionQueryDTO;
import com.hk.workflow.domain.vo.WorkflowProcessVersionVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 工作流流程版本数据访问层。
 *
 * @author hk
 * @date 2026-10-08 11:01:10
 */
public interface WorkflowProcessVersionMapper extends BatchMapper<WorkflowProcessVersion> {

    /**
     * 查询流程设计表中的版本数据及绑定的定义、表单信息。
     *
     * @param query 流程版本查询条件
     * @return 流程设计版本列表
     */
    List<WorkflowProcessVersionVO> selectProcessVersionList(WorkflowProcessVersionQueryDTO query);

    /**
     * 查询所有启用流程定义下的已发布流程版本。
     *
     * @return 已发布流程版本列表
     */
    List<WorkflowProcessVersionVO> selectPublishedList();

    /**
     * 查询指定业务类型当前生效的已发布流程版本。
     *
     * @param businessType 工作流业务类型
     * @return 当前生效流程版本，不存在时返回空
     */
    WorkflowProcessVersion selectCurrentPublishedByBusinessType(String businessType);

    /**
     * 将同一业务类型的其他已发布版本标记为已替代。
     *
     * @param businessType     工作流业务类型
     * @param currentVersionId 当前发布版本标识
     * @param status           替代后的状态编码
     * @return 更新记录数
     */
    int supersedePublishedVersions(@Param("businessType") String businessType,
                                   @Param("currentVersionId") Long currentVersionId,
                                   @Param("status") String status);
}
