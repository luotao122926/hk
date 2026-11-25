package com.hk.basicdata.routing.mapper;

import com.hk.basicdata.routing.domain.StandardRoutingStep;
import com.hk.basicdata.routing.domain.dto.StandardRoutingStepDTO;
import com.hk.basicdata.routing.domain.vo.StandardRoutingStepVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import java.util.List;

/**
 * 标准工艺路径步骤持久化映射接口
 *
 * @author hk
 * @date 2026-11-16 15:35:19
 */
public interface StandardRoutingStepMapper extends BatchMapper<StandardRoutingStep> {

    /**
     * 按条件查询路径步骤。
     *
     * @param query 查询条件
     * @return 路径步骤列表
     */
    List<StandardRoutingStepVO> selectStandardRoutingStepList(StandardRoutingStepDTO query);

    /**
     * 按路径编号与顺序号查询唯一位置。
     *
     * @param query 路径编号与顺序号
     * @return 已有步骤，不存在时为空
     */
    StandardRoutingStepVO selectByPathAndSequence(StandardRoutingStepDTO query);
}
