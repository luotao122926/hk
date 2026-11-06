package com.hk.basicdata.resource.mapper;

import com.hk.basicdata.resource.domain.PoolCapacityBucket;
import com.hk.basicdata.resource.domain.dto.PoolCapacityBucketDTO;
import com.hk.basicdata.resource.domain.vo.PoolCapacityBucketVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;

import java.util.List;

/**
 * 池产能桶数据映射接口。
 *
 * @author hk
 * @date 2026-10-29 10:00:00
 */
public interface PoolCapacityBucketMapper extends BatchMapper<PoolCapacityBucket> {

    /**
     * 查询池产能桶列表。
     *
     * @param query 查询条件
     * @return 业务列表
     */
    List<PoolCapacityBucketVO> selectPoolCapacityBucketList(PoolCapacityBucketDTO query);
}
