package com.hk.basicdata.resource.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.resource.convert.ResourceConvert;
import com.hk.basicdata.resource.domain.Resource;
import com.hk.basicdata.resource.domain.ResourcePool;
import com.hk.basicdata.resource.domain.dto.ResourceDTO;
import com.hk.basicdata.resource.domain.vo.ResourceVO;
import com.hk.basicdata.resource.mapper.ResourceMapper;
import com.hk.basicdata.resource.mapper.ResourcePoolMapper;
import com.hk.basicdata.resource.service.IResourceService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * 资源业务实现，校验关联来源并保存快照。
 *
 * @author hk
 * @date 2026-10-28 17:00:00
 */
@Service
public class ResourceServiceImpl extends BaseServiceImpl<ResourceMapper, Resource, ResourceVO>
        implements IResourceService {

    @jakarta.annotation.Resource
    private ResourceConvert converter;

    @jakarta.annotation.Resource
    private ResourcePoolMapper referenceMapper;

    @jakarta.annotation.Resource
    private Validator validator;

    /**
     * 查询应用当前页面数据权限的主数据。
     *
     * @param query 查询条件
     * @return 查询结果
     */
    @Override
    public List<ResourceVO> selectResourceList(ResourceDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectResourceList",
                () -> getBaseMapper().selectResourceList(query));
    }

    /**
     * 校验并新增资源。
     *
     * @param dto 业务数据
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertResource(ResourceDTO dto) {
        Resource entity = converter.toEntity(dto);
        entity.setId(null);
        validateAndFill(entity, null);
        return save(entity);
    }

    /**
     * 校验并更新资源。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateResource(ResourceDTO dto) {
        Resource original = dto.getId() == null ? null : getById(dto.getId());
        if (original == null) {
            throw new ServiceException("待修改的资源不存在");
        }
        Resource entity = converter.toEntity(dto);
        validateAndFill(entity, original);
        return updateById(entity);
    }

    /**
     * 统一校验关联、填充数据并检查字段和唯一性约束。
     *
     * @param entity   待新增或更新的数据
     * @param original 原记录，新增时为空
     */
    private void validateAndFill(Resource entity, Resource original) {
        ResourcePool source = referenceMapper.selectOne(Wrappers.<ResourcePool>lambdaQuery()
                .eq(ResourcePool::getPoolCode, entity.getPoolCode()));
        if (source == null) {
            throw new ServiceException("资源池编码不存在");
        }
        entity.setPoolId(source.getId());
        entity.setPoolCode(source.getPoolCode());
        entity.setPoolName(source.getPoolName());
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(original != null ? original.getStatus() : CommonStatus.ENABLED.getCode());
        }
        var violations = validator.validate(converter.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        if ((original == null || !Objects.equals(entity.getResourceCode(), original.getResourceCode()))
                && count(Wrappers.<Resource>lambdaQuery().eq(Resource::getResourceCode, entity.getResourceCode())
                .ne(original != null, Resource::getId, entity.getId())) > 0) {
            throw new ServiceException("资源编码已存在");
        }
    }
}
