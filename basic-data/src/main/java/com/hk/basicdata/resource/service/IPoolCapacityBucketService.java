package com.hk.basicdata.resource.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.resource.domain.PoolCapacityBucket;
import com.hk.basicdata.resource.domain.dto.PoolCapacityBucketDTO;
import com.hk.basicdata.resource.domain.vo.PoolCapacityBucketVO;
import com.hk.common.core.exception.ServiceException;

import java.util.List;

/**
 * 池产能桶业务接口。
 *
 * @author hk
 * @date 2026-10-29 10:00:00
 */
public interface IPoolCapacityBucketService extends IService<PoolCapacityBucket> {

    /**
     * 查询池产能桶列表。
     *
     * @param query 查询条件
     * @return 业务列表
     */
    List<PoolCapacityBucketVO> selectPoolCapacityBucketList(PoolCapacityBucketDTO query);

    /**
     * 校验关联、唯一性及字段后新增池产能桶。
     *
     * @param dto 业务数据
     * @return 是否保存成功
     * @throws ServiceException 关联、字段或唯一性校验失败时抛出
     */
    boolean insertPoolCapacityBucket(PoolCapacityBucketDTO dto);

    /**
     * 校验关联、唯一性及字段后更新池产能桶。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     * @throws ServiceException 记录不存在或校验失败时抛出
     */
    boolean updatePoolCapacityBucket(PoolCapacityBucketDTO dto);
}
