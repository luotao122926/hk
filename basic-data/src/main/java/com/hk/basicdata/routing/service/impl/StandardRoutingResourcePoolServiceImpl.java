package com.hk.basicdata.routing.service.impl;

import com.hk.basicdata.routing.convert.StandardRoutingResourcePoolConvert;
import com.hk.basicdata.routing.domain.StandardRouting;
import com.hk.basicdata.resource.domain.ResourcePool;
import com.hk.basicdata.resource.mapper.ResourcePoolMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.routing.domain.StandardRoutingResourcePool;
import com.hk.basicdata.routing.domain.dto.StandardRoutingResourcePoolDTO;
import com.hk.basicdata.routing.domain.vo.StandardRoutingResourcePoolVO;
import com.hk.basicdata.routing.mapper.StandardRoutingMapper;
import com.hk.basicdata.routing.mapper.StandardRoutingResourcePoolMapper;
import com.hk.basicdata.routing.service.IStandardRoutingResourcePoolService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Objects;

/**
 * 标准工序资源池关联字段、位置唯一性及标准工序关联校验
 *
 * @author hk
 * @date 2026-11-16 15:54:45
 */
@Service
public class StandardRoutingResourcePoolServiceImpl extends BaseServiceImpl<StandardRoutingResourcePoolMapper, StandardRoutingResourcePool, StandardRoutingResourcePoolVO> implements IStandardRoutingResourcePoolService {

    @Resource
    private StandardRoutingResourcePoolConvert standardRoutingResourcePoolConvert;

    @Resource
    private StandardRoutingMapper standardRoutingMapper;

    @Resource
    private ResourcePoolMapper resourcePoolMapper;

    /**
     * 按页面数据权限查询标准工序资源池关联。
     *
     * @param query 查询条件
     * @return 标准工序资源池关联列表
     */
    @Override
    public List<StandardRoutingResourcePoolVO> selectStandardRoutingResourcePoolList(StandardRoutingResourcePoolDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectStandardRoutingResourcePoolList",
                () -> getBaseMapper().selectStandardRoutingResourcePoolList(query));
    }

    /**
     * 新增标准工序资源池关联，由公共持久化逻辑生成默认主键。
     *
     * @param dto 新增数据
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertStandardRoutingResourcePool(StandardRoutingResourcePoolDTO dto) {
        StandardRoutingResourcePool entity = standardRoutingResourcePoolConvert.toEntity(dto);
        entity.setId(null);
        validateAssociation(entity, null);
        return save(entity);
    }

    /**
     * 修改已有标准工序资源池关联。
     *
     * @param dto 修改数据
     * @return 是否修改成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStandardRoutingResourcePool(StandardRoutingResourcePoolDTO dto) {
        StandardRoutingResourcePool original = dto.getId() == null ? null : getById(dto.getId());
        if (original == null) {
            throw new ServiceException("待修改的标准工序资源池关联不存在");
        }
        StandardRoutingResourcePool entity = standardRoutingResourcePoolConvert.toEntity(dto);
        validateAssociation(entity, original);
        return updateById(entity);
    }

    /**
     * 校验标准工序、资源池、主备优先级及组合唯一性。
     *
     * @param entity 待保存关联
     * @param original 原记录，新增时为空
     */
    private void validateAssociation(StandardRoutingResourcePool entity, StandardRoutingResourcePool original) {
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(original == null ? CommonStatus.ENABLED.getCode() : original.getStatus());
        }
        StandardRoutingResourcePoolDTO query = standardRoutingResourcePoolConvert.toDto(entity);
        var violations = validator.validate(query);
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        StandardRoutingResourcePoolVO existing = getBaseMapper().selectByStandardRoutingAndPool(query);
        if (existing != null && (original == null || !Objects.equals(existing.getId(), original.getId()))) {
            throw new ServiceException("该标准工序已关联此资源池");
        }
        StandardRouting standardRouting = standardRoutingMapper.selectById(entity.getStandardRoutingId());
        if (standardRouting == null) {
            throw new ServiceException("所选标准工序不存在");
        }
        entity.setStandardRoutingCode(standardRouting.getStandardRoutingCode());
        entity.setStandardRoutingName(standardRouting.getStandardRoutingName());
        ResourcePool pool = resourcePoolMapper.selectOne(Wrappers.<ResourcePool>lambdaQuery()
                .eq(ResourcePool::getPoolCode, entity.getPoolCode()));
        if (pool == null) {
            throw new ServiceException("所选资源池不存在");
        }
        entity.setPoolId(pool.getId());
        entity.setPoolCode(pool.getPoolCode());
        entity.setPoolName(pool.getPoolName());
    }
}
