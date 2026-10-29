package com.hk.basicdata.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.WipInventoryConvert;

import com.hk.basicdata.domain.PlanUnit;

import com.hk.basicdata.mapper.PlanUnitMapper;

import com.hk.basicdata.domain.WipInventory;
import com.hk.basicdata.domain.dto.WipInventoryDTO;
import com.hk.basicdata.domain.vo.WipInventoryVO;

import com.hk.basicdata.mapper.WipInventoryMapper;
import com.hk.basicdata.service.IWipInventoryService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import jakarta.annotation.Resource;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 在制库存业务实现。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
@Service
public class WipInventoryServiceImpl extends BaseServiceImpl<WipInventoryMapper, WipInventory, WipInventoryVO>
        implements IWipInventoryService {

    @Resource
    private WipInventoryConvert wipInventoryConvert;

    @Resource
    private PlanUnitMapper planUnitMapper;

    @Resource
    private Validator validator;

    /**
     * 对在制库存主查询应用当前页面数据权限。
     *
     * @param query 查询条件
     * @return 在制库存列表
     */
    @Override
    public List<WipInventoryVO> selectWipInventoryList(WipInventoryDTO query) {
        return queryWithDataPermission(WipInventoryMapper.class, "selectWipInventoryList",
                () -> getBaseMapper().selectWipInventoryList(query));
    }

    /**
     * 校验关联来源、填充快照及校验字段后保存。
     *
     * @param dto 在制库存数据
     * @param update 是否更新
     * @return 是否保存成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveWipInventory(WipInventoryDTO dto, boolean update) {
        WipInventory original = update && dto.getId() != null ? getById(dto.getId()) : null;
        if (update && original == null) {
            throw new ServiceException("待修改的在制库存不存在");
        }
        WipInventory entity = wipInventoryConvert.toEntity(dto);
        PlanUnit unit = planUnitMapper.selectOne(Wrappers.<PlanUnit>lambdaQuery()
                .eq(PlanUnit::getId, dto.getPlanUnitId()));
        if (unit == null) {
            throw new ServiceException("计划单元标识不存在");
        }
        entity.setPlanUnitId(unit.getId());
        entity.setItemId(unit.getItemId());
        entity.setItemCode(unit.getItemCode());
        entity.setItemName(unit.getItemName());
        entity.setPlanLocationId(unit.getPlanLocationId());
        entity.setPlanLocationCode(unit.getPlanLocationCode());
        entity.setPlanLocationName(unit.getPlanLocationName());
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(original == null ? CommonStatus.ENABLED.getCode() : original.getStatus());
        }
        var violations = validator.validate(wipInventoryConvert.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        if (update) {
            return updateById(entity);
        }
        entity.setId(null);
        return save(entity);
    }
}



