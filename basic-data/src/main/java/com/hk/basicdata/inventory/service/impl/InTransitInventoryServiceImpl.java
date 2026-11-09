package com.hk.basicdata.inventory.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.inventory.convert.InTransitInventoryConvert;
import com.hk.basicdata.inventory.domain.InTransitInventory;
import com.hk.basicdata.planning.domain.PlanUnit;
import com.hk.basicdata.inventory.domain.dto.InTransitInventoryDTO;
import com.hk.basicdata.inventory.domain.vo.InTransitInventoryVO;
import com.hk.basicdata.inventory.mapper.InTransitInventoryMapper;
import com.hk.basicdata.planning.mapper.PlanUnitMapper;
import com.hk.basicdata.inventory.service.IInTransitInventoryService;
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

    /**
     * 对在途库存主查询应用当前页面数据权限。
     *
     * @param query 查询条件
     * @return 在途库存列表
     */
    @Override
    public List<InTransitInventoryVO> selectInTransitInventoryList(InTransitInventoryDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectInTransitInventoryList",
                () -> getBaseMapper().selectInTransitInventoryList(query));
    }

    /**
     * 校验并新增在途库存。
     *
     * @param dto 业务数据
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertInTransitInventory(InTransitInventoryDTO dto) {
        InTransitInventory entity = inTransitInventoryConvert.toEntity(dto);
        entity.setId(null);
        validateAndFill(entity, null);
        return save(entity);
    }

    /**
     * 校验并更新在途库存。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateInTransitInventory(InTransitInventoryDTO dto) {
        InTransitInventory original = dto.getId() == null ? null : getById(dto.getId());
        if (original == null) {
            throw new ServiceException("待修改的在途库存不存在");
        }
        InTransitInventory entity = inTransitInventoryConvert.toEntity(dto);
        validateAndFill(entity, original);
        return updateById(entity);
    }

    /**
     * 统一校验关联、填充数据并检查字段和唯一性约束。
     *
     * @param entity   待新增或更新的数据
     * @param original 原记录，新增时为空
     */
    private void validateAndFill(InTransitInventory entity, InTransitInventory original) {
        PlanUnit unit = planUnitMapper.selectOne(Wrappers.<PlanUnit>lambdaQuery()
                .eq(PlanUnit::getId, entity.getPlanUnitId()));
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
    }
}



