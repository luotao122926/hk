package com.hk.basicdata.resource.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.resource.convert.PoolConsumableConvert;
import com.hk.basicdata.material.domain.Item;
import com.hk.basicdata.resource.domain.PoolConsumable;
import com.hk.basicdata.resource.domain.ResourcePool;
import com.hk.basicdata.resource.domain.dto.PoolConsumableDTO;
import com.hk.basicdata.resource.domain.vo.PoolConsumableVO;
import com.hk.basicdata.material.mapper.ItemMapper;
import com.hk.basicdata.resource.mapper.PoolConsumableMapper;
import com.hk.basicdata.resource.mapper.ResourcePoolMapper;
import com.hk.basicdata.resource.service.IPoolConsumableService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import jakarta.annotation.Resource;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 资源池耗材消耗业务实现。
 *
 * @author hk
 * @date 2026-10-30 18:00:00
 */
@Service
public class PoolConsumableServiceImpl extends BaseServiceImpl<PoolConsumableMapper, PoolConsumable, PoolConsumableVO> implements IPoolConsumableService {

    @Resource
    private PoolConsumableConvert poolConsumableConvert;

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
    public List<PoolConsumableVO> selectPoolConsumableList(PoolConsumableDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectPoolConsumableList",
                () -> getBaseMapper().selectPoolConsumableList(query));
    }

    /**
     * 校验关联及字段后新增资源池耗材消耗。
     *
     * @param dto 业务数据
     * @return 是否保存成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertPoolConsumable(PoolConsumableDTO dto) {
        PoolConsumable entity = poolConsumableConvert.toEntity(dto);
        entity.setId(null);
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(CommonStatus.ENABLED.getCode());
        }
        validateAndFill(entity);
        return save(entity);
    }

    /**
     * 校验记录、关联及字段后更新资源池耗材消耗。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updatePoolConsumable(PoolConsumableDTO dto) {
        PoolConsumable original = dto.getId() == null ? null : getById(dto.getId());
        if (original == null) {
            throw new ServiceException("待修改的资源池耗材消耗不存在");
        }
        PoolConsumable entity = poolConsumableConvert.toEntity(dto);
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(original.getStatus());
        }
        validateAndFill(entity);
        return getBaseMapper().batchUpdate(List.of(entity)) > 0;
    }

    /**
     * 统一校验关联并填充快照，再统一执行字段校验。
     *
     * @param entity 待保存或更新的实体，新增时主键为空
     */
    private void validateAndFill(PoolConsumable entity) {
        ResourcePool pool = resourcePoolMapper.selectOne(Wrappers.<ResourcePool>lambdaQuery()
                .eq(ResourcePool::getPoolCode, entity.getPoolCode()));
        if (pool == null) {
            throw new ServiceException("资源池编码不存在");
        }
        entity.setPoolId(pool.getId());
        entity.setPoolCode(pool.getPoolCode());
        entity.setPoolName(pool.getPoolName());
        Set<String> codes = new LinkedHashSet<>();
        if (entity.getOutputItemCode() != null && !entity.getOutputItemCode().isBlank()) {
            codes.add(entity.getOutputItemCode());
        }
        if (entity.getConsumableItemCode() != null && !entity.getConsumableItemCode().isBlank()) {
            codes.add(entity.getConsumableItemCode());
        }
        Map<String, Item> items = new HashMap<>();
        if (!codes.isEmpty()) {
            itemMapper.selectList(Wrappers.<Item>lambdaQuery().in(Item::getItemCode, codes))
                    .forEach(item -> items.put(item.getItemCode().stripTrailing().toLowerCase(Locale.ROOT), item));
        }
        String consumableCode = entity.getConsumableItemCode();
        Item consumable = consumableCode == null ? null : items.get(consumableCode.stripTrailing().toLowerCase(Locale.ROOT));
        if (consumable == null) {
            throw new ServiceException("耗材备件编码不存在");
        }
        entity.setConsumableItemId(consumable.getId());
        entity.setConsumableItemCode(consumable.getItemCode());
        entity.setConsumableItemName(consumable.getItemName());
        String outputCode = entity.getOutputItemCode();
        if (outputCode == null || outputCode.isBlank()) {
            entity.setOutputItemId(null);
            entity.setOutputItemCode(null);
            entity.setOutputItemName(null);
        } else {
            Item output = items.get(outputCode.stripTrailing().toLowerCase(Locale.ROOT));
            if (output == null) {
                throw new ServiceException("产出物料编码不存在");
            }
            entity.setOutputItemId(output.getId());
            entity.setOutputItemCode(output.getItemCode());
            entity.setOutputItemName(output.getItemName());
        }
        var violations = validator.validate(poolConsumableConvert.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
    }
}
