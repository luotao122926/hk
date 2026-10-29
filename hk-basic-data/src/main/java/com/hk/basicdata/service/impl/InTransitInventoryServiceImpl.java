package com.hk.basicdata.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.InTransitInventoryConvert;

import com.hk.basicdata.domain.PlanUnit;

import com.hk.basicdata.mapper.PlanUnitMapper;

import com.hk.basicdata.domain.InTransitInventory;
import com.hk.basicdata.domain.dto.InTransitInventoryDTO;
import com.hk.basicdata.domain.vo.InTransitInventoryVO;

import com.hk.basicdata.mapper.InTransitInventoryMapper;
import com.hk.basicdata.service.IInTransitInventoryService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import jakarta.annotation.Resource;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 在途库存业务实现。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
@Service
public class InTransitInventoryServiceImpl extends BaseServiceImpl<InTransitInventoryMapper, InTransitInventory, InTransitInventoryVO>
        implements IInTransitInventoryService {

    @Resource
    private InTransitInventoryConvert inTransitInventoryConvert;

    @Resource
    private PlanUnitMapper planUnitMapper;

    @Resource
    private Validator validator;

    /**
     * 对在途库存主查询应用当前页面数据权限。
     *
     * @param query 查询条件
     * @return 在途库存列表
     */
    @Override
    public List<InTransitInventoryVO> selectInTransitInventoryList(InTransitInventoryDTO query) {
        return queryWithDataPermission(InTransitInventoryMapper.class, "selectInTransitInventoryList",
                () -> getBaseMapper().selectInTransitInventoryList(query));
    }

    /**
     * 校验关联来源、填充快照及校验字段后保存。
     *
     * @param dto 在途库存数据
     * @param update 是否更新
     * @return 是否保存成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveInTransitInventory(InTransitInventoryDTO dto, boolean update) {
        InTransitInventory original = update && dto.getId() != null ? getById(dto.getId()) : null;
        if (update && original == null) {
            throw new ServiceException("待修改的在途库存不存在");
        }
        InTransitInventory entity = inTransitInventoryConvert.toEntity(dto);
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
        var violations = validator.validate(inTransitInventoryConvert.toDto(entity));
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



