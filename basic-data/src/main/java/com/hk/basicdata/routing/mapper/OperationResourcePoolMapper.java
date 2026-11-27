package com.hk.basicdata.routing.mapper;

import com.hk.basicdata.routing.domain.OperationResourcePool;
import com.hk.basicdata.routing.domain.dto.OperationResourcePoolDTO;
import com.hk.basicdata.routing.domain.vo.OperationResourcePoolVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import java.util.List;

/**
 * 工序与资源池关联持久化映射。
 *
 * @author hk
 * @date 2026-11-16 15:54:45
 */
public interface OperationResourcePoolMapper extends BatchMapper<OperationResourcePool> {

    /**
     * 按条件查询工序资源池关联。
     *
     * @param query 查询条件
     * @return 关联列表
     */
    List<OperationResourcePoolVO> selectOperationResourcePoolList(OperationResourcePoolDTO query);

    /**
     * 按工序标识及资源池编码查询唯一关联。
     *
     * @param query 工序标识及资源池编码
     * @return 已有关联，不存在时为空
     */
    OperationResourcePoolVO selectByOperationAndPool(OperationResourcePoolDTO query);
}
