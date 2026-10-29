package com.hk.basicdata.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.ResourceConvert;
import com.hk.basicdata.domain.Resource;
import com.hk.basicdata.domain.ResourcePool;
import com.hk.basicdata.domain.dto.ResourceDTO;
import com.hk.basicdata.domain.vo.ResourceVO;
import com.hk.basicdata.mapper.ResourceMapper;
import com.hk.basicdata.mapper.ResourcePoolMapper;
import com.hk.basicdata.service.IResourceService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import jakarta.validation.Validator;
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

    @Autowired
    private ResourceConvert converter;

    @Autowired
    private ResourcePoolMapper referenceMapper;

    @Autowired
    private Validator validator;

    /**
     * 查询应用当前页面数据权限的主数据。
     *
     * @param query 查询条件
     * @return 查询结果
     */
    @Override
    public List<ResourceVO> selectResourceList(ResourceDTO query) {
        return queryWithDataPermission(ResourceMapper.class, "selectResourceList",
                () -> getBaseMapper().selectResourceList(query));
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
    public boolean saveResource(ResourceDTO dto, boolean update) {
        Resource original = update && dto.getId() != null ? getById(dto.getId()) : null;
        if (update && original == null) {
            throw new ServiceException("待修改的资源不存在");
        }
        Resource entity = converter.toEntity(dto);
        ResourcePool source = referenceMapper.selectOne(Wrappers.<ResourcePool>lambdaQuery()
                .eq(ResourcePool::getPoolCode, dto.getPoolCode()));
        if (source == null) {
            throw new ServiceException("资源池编码不存在");
        }
        entity.setPoolId(source.getId());
        entity.setPoolCode(source.getPoolCode());
        entity.setPoolName(source.getPoolName());
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(update ? original.getStatus() : CommonStatus.ENABLED.getCode());
        }
        var violations = validator.validate(converter.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        if ((!update || !Objects.equals(entity.getResourceCode(), original.getResourceCode()))
                && count(Wrappers.<Resource>lambdaQuery().eq(Resource::getResourceCode, entity.getResourceCode())
                .ne(update, Resource::getId, update ? original.getId() : null)) > 0) {
            throw new ServiceException("资源编码已存在");
        }
        if (update) {
            return updateById(entity);
        }
        entity.setId(null);
        return save(entity);
    }
}
