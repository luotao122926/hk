package com.hk.basicdata.resource.mapper;

import com.hk.basicdata.resource.domain.ResourcePool;
import com.hk.basicdata.resource.domain.dto.ResourcePoolDTO;
import com.hk.basicdata.resource.domain.vo.ResourcePoolVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;

import java.util.List;

/**
 * 资源池持久化接口。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
public interface ResourcePoolMapper extends BatchMapper<ResourcePool> {

    /**
     * 查询资源池列表。
     *
     * @param query 查询条件
     * @return 资源池列表
     */
    List<ResourcePoolVO> selectResourcePoolList(ResourcePoolDTO query);
}
