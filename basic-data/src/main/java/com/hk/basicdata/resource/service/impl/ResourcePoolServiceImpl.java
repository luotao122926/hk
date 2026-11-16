package com.hk.basicdata.resource.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.resource.convert.ResourcePoolConvert;
import com.hk.basicdata.planning.domain.PlanLocation;
import com.hk.basicdata.resource.domain.ResourcePool;
import com.hk.basicdata.resource.domain.dto.ResourcePoolDTO;
import com.hk.basicdata.resource.domain.vo.ResourcePoolVO;
import com.hk.basicdata.planning.mapper.PlanLocationMapper;
import com.hk.basicdata.resource.mapper.ResourcePoolMapper;
import com.hk.basicdata.resource.service.IResourcePoolService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.enums.YesOrNo;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import jakarta.annotation.Resource;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * 资源池业务实现，校验关联来源并保存快照。
 *
 * @author hk
 * @date 2026-10-28 17:00:00
 */
@Service
public class ResourcePoolServiceImpl extends BaseServiceImpl<ResourcePoolMapper, ResourcePool, ResourcePoolVO>
        implements IResourcePoolService {

    @Resource
    private ResourcePoolConvert converter;

    @Resource
    private PlanLocationMapper referenceMapper;

    /**
     * 查询应用当前页面数据权限的主数据。
     *
     * @param query 查询条件
     * @return 查询结果
     */
    @Override
    public List<ResourcePoolVO> selectResourcePoolList(ResourcePoolDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectResourcePoolList",
                () -> getBaseMapper().selectResourcePoolList(query));
    }

    /**
     * 校验并新增资源池。
     *
     * @param dto 业务数据
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertResourcePool(ResourcePoolDTO dto) {
        ResourcePool entity = converter.toEntity(dto);
        entity.setId(null);
        validateAndFill(entity, null);
        return save(entity);
    }

    /**
     * 校验并更新资源池。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateResourcePool(ResourcePoolDTO dto) {
        ResourcePool original = dto.getId() == null ? null : getById(dto.getId());
        if (original == null) {
            throw new ServiceException("待修改的资源池不存在");
        }
        ResourcePool entity = converter.toEntity(dto);
        validateAndFill(entity, original);
        return updateById(entity);
    }

    /**
     * 统一校验关联、填充数据并检查字段和唯一性约束。
     *
     * @param entity   待新增或更新的数据
     * @param original 原记录，新增时为空
     */
    private void validateAndFill(ResourcePool entity, ResourcePool original) {
        PlanLocation source = referenceMapper.selectOne(Wrappers.<PlanLocation>lambdaQuery()
                .eq(PlanLocation::getPlanLocationCode, entity.getPlanLocationCode()));
        if (source == null) {
            throw new ServiceException("计划地点编码不存在");
        }
        entity.setPlanLocationId(source.getId());
        entity.setPlanLocationCode(source.getPlanLocationCode());
        entity.setPlanLocationName(source.getLocationName());
        if (entity.getCriticalResourceFlag() == null || entity.getCriticalResourceFlag().isBlank()) {
            entity.setCriticalResourceFlag(YesOrNo.NO.getValue());
        }
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(original != null ? original.getStatus() : CommonStatus.ENABLED.getCode());
        }
        var violations = validator.validate(converter.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        if ((original == null || !Objects.equals(entity.getPoolCode(), original.getPoolCode()))
                && count(Wrappers.<ResourcePool>lambdaQuery().eq(ResourcePool::getPoolCode, entity.getPoolCode())
                .ne(original != null, ResourcePool::getId, entity.getId())) > 0) {
            throw new ServiceException("资源池编码已存在");
        }
    }
}
