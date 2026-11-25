package com.hk.basicdata.routing.mapper;

import com.hk.basicdata.routing.domain.StandardRoutingResourcePool;
import com.hk.basicdata.routing.domain.dto.StandardRoutingResourcePoolDTO;
import com.hk.basicdata.routing.domain.vo.StandardRoutingResourcePoolVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import java.util.List;

/**
 * 标准工序与资源池关联持久化映射。
 *
 * @author hk
 * @date 2026-11-16 15:54:45
 */
public interface StandardRoutingResourcePoolMapper extends BatchMapper<StandardRoutingResourcePool> {

    /**
     * 按条件查询标准工序资源池关联。
     *
     * @param query 查询条件
     * @return 关联列表
     */
    List<StandardRoutingResourcePoolVO> selectStandardRoutingResourcePoolList(StandardRoutingResourcePoolDTO query);

    /**
     * 按标准工序标识及资源池编码查询唯一关联。
     *
     * @param query 标准工序标识及资源池编码
     * @return 已有关联，不存在时为空
     */
    StandardRoutingResourcePoolVO selectByStandardRoutingAndPool(StandardRoutingResourcePoolDTO query);
}
