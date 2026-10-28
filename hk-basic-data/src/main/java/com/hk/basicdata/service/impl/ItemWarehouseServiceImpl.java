package com.hk.basicdata.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.ItemWarehouseConvert;
import com.hk.basicdata.domain.Item;
import com.hk.basicdata.domain.ItemWarehouse;
import com.hk.basicdata.domain.Warehouse;
import com.hk.basicdata.domain.dto.ItemWarehouseDTO;
import com.hk.basicdata.domain.vo.ItemWarehouseVO;
import com.hk.basicdata.mapper.ItemMapper;
import com.hk.basicdata.mapper.ItemWarehouseMapper;
import com.hk.basicdata.mapper.WarehouseMapper;
import com.hk.basicdata.service.IItemWarehouseService;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.security.utils.SecurityUtils;
import jakarta.annotation.Resource;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 物料仓库关系业务实现。
 *
 * @author hk
 * @date 2026-10-28 00:00:00
 */
@Service
public class ItemWarehouseServiceImpl extends BaseServiceImpl<ItemWarehouseMapper, ItemWarehouse, ItemWarehouseVO>
        implements IItemWarehouseService {

    @Resource
    private ItemWarehouseConvert itemWarehouseConvert;

    @Resource
    private ItemMapper itemMapper;

    @Resource
    private WarehouseMapper warehouseMapper;

    @Resource
    private Validator validator;

    /**
     * 对主数据查询执行当前页面的数据权限过滤。
     *
     * @param query 查询条件
     * @return 物料仓库关系
     */
    @Override
    public List<ItemWarehouseVO> selectItemWarehouseList(ItemWarehouseDTO query) {
        return queryWithDataPermission(ItemWarehouseMapper.class, "selectItemWarehouseList",
                () -> getBaseMapper().selectItemWarehouseList(query));
    }

    /**
     * 校验真实关联来源后新增或修改物料仓库关系。
     *
     * @param dto 关系数据
     * @param update 是否修改现有关系
     * @return 是否保存成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveRelation(ItemWarehouseDTO dto, boolean update) {
        ItemWarehouse original = update && dto.getId() != null ? getById(dto.getId()) : null;
        if (update && original == null) {
            throw new ServiceException("待修改的物料仓库关系不存在");
        }
        List<Item> items = itemMapper.selectList(Wrappers.<Item>lambdaQuery()
                .eq(Item::getItemCode, dto.getItemCode()));
        if (items.size() != 1) {
            throw new ServiceException("物料编码不存在或不唯一");
        }
        List<Warehouse> warehouses = warehouseMapper.selectList(Wrappers.<Warehouse>lambdaQuery()
                .eq(Warehouse::getWarehouseCode, dto.getWarehouseCode())
                .eq(dto.getWarehouseId() != null, Warehouse::getId, dto.getWarehouseId())
                .eq(dto.getOrgCode() != null && !dto.getOrgCode().isBlank(), Warehouse::getOrgCode, dto.getOrgCode()));
        if (warehouses.size() != 1) {
            throw new ServiceException(warehouses.isEmpty() ? "仓库编码不存在" : "仓库编码对应多个组织，请选择具体仓库");
        }
        Warehouse warehouse = warehouses.get(0);
        if (getBaseMapper().selectCount(Wrappers.<ItemWarehouse>lambdaQuery()
                .eq(ItemWarehouse::getItemId, items.get(0).getId())
                .eq(ItemWarehouse::getWarehouseId, warehouse.getId())
                .ne(update, ItemWarehouse::getId, update ? original.getId() : null)) > 0) {
            throw new ServiceException("该物料与仓库的关系已存在");
        }
        ItemWarehouse relation = itemWarehouseConvert.toEntity(dto);
        relation.setItemId(items.get(0).getId());
        relation.setItemCode(items.get(0).getItemCode());
        relation.setItemName(items.get(0).getItemName());
        relation.setWarehouseId(warehouse.getId());
        relation.setWarehouseCode(warehouse.getWarehouseCode());
        relation.setWarehouseName(warehouse.getWarehouseName());
        relation.setOrgId(warehouse.getOrgId());
        relation.setOrgCode(warehouse.getOrgCode());
        relation.setOrgName(warehouse.getOrgName());
        if (relation.getStatus() == null || relation.getStatus().isBlank()) {
            relation.setStatus(update ? original.getStatus() : CommonStatus.ENABLED.getCode());
        }
        var statusViolations = validator.validateProperty(relation, "status");
        if (!statusViolations.isEmpty()) {
            throw new ServiceException(statusViolations.iterator().next().getMessage());
        }
        if (update) {
            relation.setUpdateBy(SecurityUtils.getUsername());
            return updateById(relation);
        }
        relation.setCreateBy(SecurityUtils.getUsername());
        return save(relation);
    }
}
