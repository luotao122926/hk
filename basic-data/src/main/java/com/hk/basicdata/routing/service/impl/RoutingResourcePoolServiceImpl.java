package com.hk.basicdata.routing.service.impl;

import com.hk.basicdata.routing.convert.RoutingResourcePoolConvert;
import com.hk.basicdata.routing.domain.Routing;
import com.hk.basicdata.resource.domain.ResourcePool;
import com.hk.basicdata.resource.mapper.ResourcePoolMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.routing.domain.RoutingResourcePool;
import com.hk.basicdata.routing.domain.dto.RoutingResourcePoolDTO;
import com.hk.basicdata.routing.domain.vo.RoutingResourcePoolVO;
import com.hk.basicdata.routing.mapper.RoutingMapper;
import com.hk.basicdata.routing.mapper.RoutingResourcePoolMapper;
import com.hk.basicdata.routing.service.IRoutingResourcePoolService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Objects;

/**
 * 工序资源池关联字段、位置唯一性及工序关联校验
 *
 * @author hk
 * @date 2026-11-16 15:54:45
 */
@Service
public class RoutingResourcePoolServiceImpl extends BaseServiceImpl<RoutingResourcePoolMapper, RoutingResourcePool, RoutingResourcePoolVO> implements IRoutingResourcePoolService {

    @Resource
    private RoutingResourcePoolConvert routingResourcePoolConvert;

    @Resource
    private RoutingMapper routingMapper;

    @Resource
    private ResourcePoolMapper resourcePoolMapper;

    /**
     * 按页面数据权限查询工序资源池关联。
     *
     * @param query 查询条件
     * @return 工序资源池关联列表
     */
    @Override
    public List<RoutingResourcePoolVO> selectRoutingResourcePoolList(RoutingResourcePoolDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectRoutingResourcePoolList",
                () -> getBaseMapper().selectRoutingResourcePoolList(query));
    }

    /**
     * 新增工序资源池关联，由公共持久化逻辑生成默认主键。
     *
     * @param dto 新增数据
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertRoutingResourcePool(RoutingResourcePoolDTO dto) {
        RoutingResourcePool entity = routingResourcePoolConvert.toEntity(dto);
        entity.setId(null);
        validateAssociation(entity, null);
        return save(entity);
    }

    /**
     * 修改已有工序资源池关联。
     *
     * @param dto 修改数据
     * @return 是否修改成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateRoutingResourcePool(RoutingResourcePoolDTO dto) {
        RoutingResourcePool original = dto.getId() == null ? null : getById(dto.getId());
        if (original == null) {
            throw new ServiceException("待修改的工序资源池关联不存在");
        }
        RoutingResourcePool entity = routingResourcePoolConvert.toEntity(dto);
        validateAssociation(entity, original);
        return updateById(entity);
    }

    /**
     * 校验工序、资源池、主备优先级及组合唯一性。
     *
     * @param entity 待保存关联
     * @param original 原记录，新增时为空
     */
    private void validateAssociation(RoutingResourcePool entity, RoutingResourcePool original) {
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(original == null ? CommonStatus.ENABLED.getCode() : original.getStatus());
        }
        RoutingResourcePoolDTO query = routingResourcePoolConvert.toDto(entity);
        var violations = validator.validate(query);
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        RoutingResourcePoolVO existing = getBaseMapper().selectByRoutingAndPool(query);
        if (existing != null && (original == null || !Objects.equals(existing.getId(), original.getId()))) {
            throw new ServiceException("该工序已关联此资源池");
        }
        Routing routing = routingMapper.selectById(entity.getRoutingId());
        if (routing == null) {
            throw new ServiceException("所选工序不存在");
        }
        entity.setRoutingCode(routing.getRoutingCode());
        entity.setRoutingName(routing.getRoutingName());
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
