package com.hk.basicdata.routing.mapper;

import com.hk.basicdata.routing.domain.RoutingStep;
import com.hk.basicdata.routing.domain.dto.RoutingStepDTO;
import com.hk.basicdata.routing.domain.vo.RoutingStepVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import java.util.List;

/**
 * 工艺路径步骤数据访问接口。
 *
 * @author hk
 * @date 2026-11-27 10:20:00
 */
public interface RoutingStepMapper extends BatchMapper<RoutingStep> {

    /**
     * 按条件查询路径步骤。
     *
     * @param query 查询条件
     * @return 步骤列表
     */
    List<RoutingStepVO> selectRoutingStepList(RoutingStepDTO query);

    /**
     * 按路径和顺序号查询唯一步骤。
     *
     * @param query 路径主键及顺序号
     * @return 已有步骤，不存在时为空
     */
    RoutingStepVO selectByPathAndSequence(RoutingStepDTO query);
    /**
     * 按路径和工序查询已关联步骤。
     *
     * @param query 路径及工序主键
     * @return 已有步骤，不存在时为空
     */
    RoutingStepVO selectByPathAndOperation(RoutingStepDTO query);
}
