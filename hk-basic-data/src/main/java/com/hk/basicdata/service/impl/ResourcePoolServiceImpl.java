package com.hk.basicdata.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.ResourcePoolConvert;
import com.hk.basicdata.domain.ResourcePool;
import com.hk.basicdata.domain.PlanLocation;
import com.hk.basicdata.domain.dto.ResourcePoolDTO;
import com.hk.basicdata.domain.vo.ResourcePoolVO;
import com.hk.basicdata.mapper.ResourcePoolMapper;
import com.hk.basicdata.mapper.PlanLocationMapper;
import com.hk.basicdata.service.IResourcePoolService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.enums.YesOrNo;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import jakarta.validation.Validator;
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

    @Autowired
    private ResourcePoolConvert converter;

    @Autowired
    private PlanLocationMapper referenceMapper;

    @Autowired
    private Validator validator;

    /**
     * 查询应用当前页面数据权限的主数据。
     *
     * @param query 查询条件
     * @return 查询结果
     */
    @Override
    public List<ResourcePoolVO> selectResourcePoolList(ResourcePoolDTO query) {
        return queryWithDataPermission(ResourcePoolMapper.class, "selectResourcePoolList",
                () -> getBaseMapper().selectResourcePoolList(query));
    }

    /**
     * 先校验关联并填充数据，再执行字段约束及唯一性校验。
     *
     * @param dto 保存数据
     * @param update 是否更新
     * @return 是否保存成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveResourcePool(ResourcePoolDTO dto, boolean update) {
        ResourcePool original = update && dto.getId() != null ? getById(dto.getId()) : null;
        if (update && original == null) {
            throw new ServiceException("待修改的资源池不存在");
        }
        ResourcePool entity = converter.toEntity(dto);
        PlanLocation source = referenceMapper.selectOne(Wrappers.<PlanLocation>lambdaQuery()
                .eq(PlanLocation::getPlanLocationCode, dto.getPlanLocationCode()));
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
            entity.setStatus(update ? original.getStatus() : CommonStatus.ENABLED.getCode());
        }
        var violations = validator.validate(converter.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        if ((!update || !Objects.equals(entity.getPoolCode(), original.getPoolCode()))
                && count(Wrappers.<ResourcePool>lambdaQuery().eq(ResourcePool::getPoolCode, entity.getPoolCode())
                .ne(update, ResourcePool::getId, update ? original.getId() : null)) > 0) {
            throw new ServiceException("资源池编码已存在");
        }
        if (update) {
            return updateById(entity);
        }
        entity.setId(null);
        return save(entity);
    }
}
