package com.hk.basicdata.resource.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.resource.convert.PoolItemMatrixConvert;
import com.hk.basicdata.material.domain.Item;
import com.hk.basicdata.resource.domain.PoolItemMatrix;
import com.hk.basicdata.resource.domain.ResourcePool;
import com.hk.basicdata.resource.domain.dto.PoolItemMatrixDTO;
import com.hk.basicdata.resource.domain.vo.PoolItemMatrixVO;
import com.hk.basicdata.material.mapper.ItemMapper;
import com.hk.basicdata.resource.mapper.PoolItemMatrixMapper;
import com.hk.basicdata.resource.mapper.ResourcePoolMapper;
import com.hk.basicdata.resource.service.IPoolItemMatrixService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import jakarta.annotation.Resource;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 消耗矩阵业务实现。
 *
 * @author hk
 * @date 2026-10-29 10:00:00
 */
@Service
public class PoolItemMatrixServiceImpl extends BaseServiceImpl<PoolItemMatrixMapper, PoolItemMatrix, PoolItemMatrixVO> implements IPoolItemMatrixService {

    @Resource
    private PoolItemMatrixConvert poolItemMatrixConvert;

    @Resource
    private ResourcePoolMapper resourcePoolMapper;

    @Resource
    private ItemMapper itemMapper;

    /**
     * 按当前页面数据权限查询主数据。
     *
     * @param query 查询条件
     * @return 业务列表
     */
    @Override
    public List<PoolItemMatrixVO> selectPoolItemMatrixList(PoolItemMatrixDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectPoolItemMatrixList",
                () -> getBaseMapper().selectPoolItemMatrixList(query));
    }

    /**
     * 校验关联、字段及组合唯一性后新增消耗矩阵。
     *
     * @param dto 业务数据
     * @return 是否保存成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertPoolItemMatrix(PoolItemMatrixDTO dto) {
        PoolItemMatrix entity = poolItemMatrixConvert.toEntity(dto);
        entity.setId(null);
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(CommonStatus.ENABLED.getCode());
        }
        validateAndFill(entity);
        return save(entity);
    }

    /**
     * 校验记录、关联、字段及组合唯一性后更新消耗矩阵。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updatePoolItemMatrix(PoolItemMatrixDTO dto) {
        PoolItemMatrix original = dto.getId() == null ? null : getById(dto.getId());
        if (original == null) {
            throw new ServiceException("待修改的消耗矩阵不存在");
        }
        PoolItemMatrix entity = poolItemMatrixConvert.toEntity(dto);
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
    private void validateAndFill(PoolItemMatrix entity) {
        ResourcePool pool = resourcePoolMapper.selectOne(Wrappers.<ResourcePool>lambdaQuery()
                .eq(ResourcePool::getPoolCode, entity.getPoolCode()));
        if (pool == null) {
            throw new ServiceException("资源池编码不存在");
        }
        entity.setPoolId(pool.getId());
        entity.setPoolCode(pool.getPoolCode());
        entity.setPoolName(pool.getPoolName());
        Item item = itemMapper.selectOne(Wrappers.<Item>lambdaQuery().eq(Item::getItemCode, entity.getItemCode()));
        if (item == null) {
            throw new ServiceException("物料编码不存在");
        }
        entity.setItemId(item.getId());
        entity.setItemCode(item.getItemCode());
        entity.setItemName(item.getItemName());
        var violations = validator.validate(poolItemMatrixConvert.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        if (count(Wrappers.<PoolItemMatrix>lambdaQuery().eq(PoolItemMatrix::getPoolId, entity.getPoolId())
                .eq(PoolItemMatrix::getItemId, entity.getItemId())
                .ne(entity.getId() != null, PoolItemMatrix::getId, entity.getId())) > 0) {
            throw new ServiceException("资源池与物料组合已存在");
        }
    }
}
