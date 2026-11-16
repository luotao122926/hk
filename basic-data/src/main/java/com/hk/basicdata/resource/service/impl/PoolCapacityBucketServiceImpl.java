package com.hk.basicdata.resource.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.resource.convert.PoolCapacityBucketConvert;
import com.hk.basicdata.resource.domain.PoolCapacityBucket;
import com.hk.basicdata.resource.domain.ResourcePool;
import com.hk.basicdata.resource.domain.dto.PoolCapacityBucketDTO;
import com.hk.basicdata.resource.domain.vo.PoolCapacityBucketVO;
import com.hk.basicdata.resource.mapper.PoolCapacityBucketMapper;
import com.hk.basicdata.resource.mapper.ResourcePoolMapper;
import com.hk.basicdata.resource.service.IPoolCapacityBucketService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import jakarta.annotation.Resource;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 池产能桶业务实现。
 *
 * @author hk
 * @date 2026-10-29 10:00:00
 */
@Service
public class PoolCapacityBucketServiceImpl extends BaseServiceImpl<PoolCapacityBucketMapper, PoolCapacityBucket, PoolCapacityBucketVO> implements IPoolCapacityBucketService {

    @Resource
    private PoolCapacityBucketConvert poolCapacityBucketConvert;

    @Resource
    private ResourcePoolMapper resourcePoolMapper;

    /**
     * 按当前页面数据权限查询主数据。
     *
     * @param query 查询条件
     * @return 业务列表
     */
    @Override
    public List<PoolCapacityBucketVO> selectPoolCapacityBucketList(PoolCapacityBucketDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectPoolCapacityBucketList",
                () -> getBaseMapper().selectPoolCapacityBucketList(query));
    }

    /**
     * 校验关联、字段及组合唯一性后新增池产能桶。
     *
     * @param dto 业务数据
     * @return 是否保存成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertPoolCapacityBucket(PoolCapacityBucketDTO dto) {
        PoolCapacityBucket entity = poolCapacityBucketConvert.toEntity(dto);
        entity.setId(null);
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(CommonStatus.ENABLED.getCode());
        }
        validateAndFill(entity);
        return save(entity);
    }

    /**
     * 校验记录、关联、字段及组合唯一性后更新池产能桶。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updatePoolCapacityBucket(PoolCapacityBucketDTO dto) {
        PoolCapacityBucket original = dto.getId() == null ? null : getById(dto.getId());
        if (original == null) {
            throw new ServiceException("待修改的池产能桶不存在");
        }
        PoolCapacityBucket entity = poolCapacityBucketConvert.toEntity(dto);
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(original.getStatus());
        }
        validateAndFill(entity);
        return updateById(entity);
    }

    /**
     * 统一校验关联并填充快照，再校验字段与组合唯一性。
     *
     * @param entity 待保存或更新的实体，新增时主键为空
     */
    private void validateAndFill(PoolCapacityBucket entity) {
        ResourcePool pool = resourcePoolMapper.selectOne(Wrappers.<ResourcePool>lambdaQuery()
                .eq(ResourcePool::getPoolCode, entity.getPoolCode()));
        if (pool == null) {
            throw new ServiceException("资源池编码不存在");
        }
        entity.setPoolId(pool.getId());
        entity.setPoolCode(pool.getPoolCode());
        entity.setPoolName(pool.getPoolName());
        var violations = validator.validate(poolCapacityBucketConvert.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        if (count(Wrappers.<PoolCapacityBucket>lambdaQuery().eq(PoolCapacityBucket::getPoolId, entity.getPoolId())
                .eq(PoolCapacityBucket::getBucketStartDate, entity.getBucketStartDate())
                .eq(PoolCapacityBucket::getBucketGranularity, entity.getBucketGranularity())
                .ne(entity.getId() != null, PoolCapacityBucket::getId, entity.getId())) > 0) {
            throw new ServiceException("资源池、时桶起始日期与粒度组合已存在");
        }
    }
}
