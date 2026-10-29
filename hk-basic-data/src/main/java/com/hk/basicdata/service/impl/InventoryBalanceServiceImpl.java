package com.hk.basicdata.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.InventoryBalanceConvert;
import com.hk.basicdata.domain.InventoryBalance;
import com.hk.basicdata.domain.PlanUnit;
import com.hk.basicdata.domain.Warehouse;
import com.hk.basicdata.domain.dto.InventoryBalanceDTO;
import com.hk.basicdata.domain.vo.InventoryBalanceVO;
import com.hk.basicdata.mapper.InventoryBalanceMapper;
import com.hk.basicdata.mapper.PlanUnitMapper;
import com.hk.basicdata.mapper.WarehouseMapper;
import com.hk.basicdata.service.IInventoryBalanceService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.security.utils.DictUtils;
import jakarta.annotation.Resource;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 库存余额业务实现。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
@Service
public class InventoryBalanceServiceImpl extends BaseServiceImpl<InventoryBalanceMapper, InventoryBalance, InventoryBalanceVO>
        implements IInventoryBalanceService {

    @Resource
    private InventoryBalanceConvert inventoryBalanceConvert;

    @Resource
    private PlanUnitMapper planUnitMapper;

    @Resource
    private WarehouseMapper warehouseMapper;

    @Resource
    private Validator validator;

    /**
     * 对库存余额主查询应用当前页面数据权限。
     *
     * @param query 查询条件
     * @return 库存余额列表
     */
    @Override
    public List<InventoryBalanceVO> selectInventoryBalanceList(InventoryBalanceDTO query) {
        return queryWithDataPermission(InventoryBalanceMapper.class, "selectInventoryBalanceList",
                () -> getBaseMapper().selectInventoryBalanceList(query));
    }

    /**
     * 校验并新增库存余额。
     *
     * @param dto 业务数据
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertInventoryBalance(InventoryBalanceDTO dto) {
        InventoryBalance entity = inventoryBalanceConvert.toEntity(dto);
        entity.setId(null);
        validateAndFill(entity, null);
        return save(entity);
    }

    /**
     * 校验并更新库存余额。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateInventoryBalance(InventoryBalanceDTO dto) {
        InventoryBalance original = dto.getId() == null ? null : getById(dto.getId());
        if (original == null) {
            throw new ServiceException("待修改的库存余额不存在");
        }
        InventoryBalance entity = inventoryBalanceConvert.toEntity(dto);
        validateAndFill(entity, original);
        return updateById(entity);
    }

    /**
     * 统一校验关联、填充数据并检查字段和唯一性约束。
     *
     * @param entity   待新增或更新的数据
     * @param original 原记录，新增时为空
     */
    private void validateAndFill(InventoryBalance entity, InventoryBalance original) {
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
        List<Warehouse> warehouses = warehouseMapper.selectList(Wrappers.<Warehouse>lambdaQuery()
                .eq(entity.getWarehouseId() != null, Warehouse::getId, entity.getWarehouseId())
                .eq(entity.getWarehouseId() == null, Warehouse::getWarehouseCode, entity.getWarehouseCode())
                .eq(entity.getWarehouseId() == null && entity.getOrgCode() != null && !entity.getOrgCode().isBlank(),
                        Warehouse::getOrgCode, entity.getOrgCode()));
        if (warehouses.size() != 1) {
            throw new ServiceException("仓库不存在或编码重复，请选择仓库或填写所属组织编码");
        }
        Warehouse warehouse = warehouses.get(0);
        entity.setWarehouseId(warehouse.getId());
        entity.setWarehouseCode(warehouse.getWarehouseCode());
        entity.setWarehouseName(warehouse.getWarehouseName());
        entity.setOrgId(warehouse.getOrgId());
        entity.setOrgCode(warehouse.getOrgCode());
        entity.setOrgName(warehouse.getOrgName());
        entity.setLotNo(entity.getLotNo() == null ? "" : entity.getLotNo().strip());
        if (count(Wrappers.<InventoryBalance>lambdaQuery()
                .eq(InventoryBalance::getPlanUnitId, entity.getPlanUnitId())
                .eq(InventoryBalance::getWarehouseId, entity.getWarehouseId())
                .eq(InventoryBalance::getLotNo, entity.getLotNo())
                .ne(original != null, InventoryBalance::getId, entity.getId())) > 0) {
            throw new ServiceException("同计划单元、仓库和批次的库存余额已存在");
        }
        if (!DictUtils.getRequiredDictValues(InventoryBalance.INVENTORY_TYPE_DICT).contains(entity.getInventoryType())) {
            throw new ServiceException("库存类型不在启用的数据字典中");
        }
        var violations = validator.validate(inventoryBalanceConvert.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
    }
}



