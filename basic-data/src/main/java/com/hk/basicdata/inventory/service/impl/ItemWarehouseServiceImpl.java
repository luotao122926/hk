package com.hk.basicdata.inventory.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.inventory.convert.ItemWarehouseConvert;
import com.hk.basicdata.material.domain.Item;
import com.hk.basicdata.inventory.domain.ItemWarehouse;
import com.hk.basicdata.inventory.domain.Warehouse;
import com.hk.basicdata.inventory.domain.dto.ItemWarehouseDTO;
import com.hk.basicdata.inventory.domain.vo.ItemWarehouseVO;
import com.hk.basicdata.material.mapper.ItemMapper;
import com.hk.basicdata.inventory.mapper.ItemWarehouseMapper;
import com.hk.basicdata.inventory.mapper.WarehouseMapper;
import com.hk.basicdata.inventory.service.IItemWarehouseService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.web.domain.LabelValue;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.security.auth.utils.SecurityUtils;
import jakarta.annotation.Resource;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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

    /**
     * 对主数据查询执行当前页面的数据权限过滤。
     *
     * @param query 查询条件
     * @return 物料仓库关系
     */
    @Override
    public List<ItemWarehouseVO> selectItemWarehouseList(ItemWarehouseDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectItemWarehouseList",
                () -> getBaseMapper().selectItemWarehouseList(query));
    }

    /**
     * 将权限过滤后的关系按仓库编码分组，同一仓库中的物料按编码去重。
     *
     * @param query 关系筛选条件
     * @return 仓库编码到物料名称与编码选项集合的映射
     */
    @Override
    public Map<String, List<LabelValue<String>>> selectWarehouseItemMap(ItemWarehouseDTO query) {
        List<ItemWarehouseVO> rows = selectItemWarehouseList(query);
        Map<String, Map<String, LabelValue<String>>> grouped = new LinkedHashMap<>();
        for (ItemWarehouseVO row : rows) {
            grouped.computeIfAbsent(row.getWarehouseCode(), key -> new LinkedHashMap<>())
                    .putIfAbsent(row.getItemCode(), new LabelValue<>(
                            row.getItemName() + "（" + row.getItemCode() + "）", row.getItemCode()));
        }
        Map<String, List<LabelValue<String>>> result = new LinkedHashMap<>();
        grouped.forEach((warehouseCode, items) -> {
            result.put(warehouseCode, new ArrayList<>(items.values()));
        });
        return result;
    }

    /**
     * 校验并新增物料仓库关系。
     *
     * @param dto 业务数据
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertItemWarehouse(ItemWarehouseDTO dto) {
        ItemWarehouse relation = itemWarehouseConvert.toEntity(dto);
        relation.setId(null);
        validateAndFill(relation, null);
        relation.setCreateBy(SecurityUtils.getUsername());
        return save(relation);
    }

    /**
     * 校验并更新物料仓库关系。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateItemWarehouse(ItemWarehouseDTO dto) {
        ItemWarehouse original = dto.getId() == null ? null : getById(dto.getId());
        if (original == null) {
            throw new ServiceException("待修改的物料仓库关系不存在");
        }
        ItemWarehouse relation = itemWarehouseConvert.toEntity(dto);
        validateAndFill(relation, original);
        relation.setUpdateBy(SecurityUtils.getUsername());
        return updateById(relation);
    }

    /**
     * 统一校验关联、填充数据并检查字段和唯一性约束。
     *
     * @param relation 待新增或更新的数据
     * @param original 原记录，新增时为空
     */
    private void validateAndFill(ItemWarehouse relation, ItemWarehouse original) {
        List<Item> items = itemMapper.selectList(Wrappers.<Item>lambdaQuery()
                .eq(Item::getItemCode, relation.getItemCode()));
        if (items.size() != 1) {
            throw new ServiceException("物料编码不存在或不唯一");
        }
        List<Warehouse> warehouses = warehouseMapper.selectList(Wrappers.<Warehouse>lambdaQuery()
                .eq(Warehouse::getWarehouseCode, relation.getWarehouseCode())
                .eq(relation.getWarehouseId() != null, Warehouse::getId, relation.getWarehouseId())
                .eq(relation.getOrgCode() != null && !relation.getOrgCode().isBlank(), Warehouse::getOrgCode, relation.getOrgCode()));
        if (warehouses.size() != 1) {
            throw new ServiceException(warehouses.isEmpty() ? "仓库编码不存在" : "仓库编码对应多个组织，请选择具体仓库");
        }
        Warehouse warehouse = warehouses.get(0);
        if (getBaseMapper().selectCount(Wrappers.<ItemWarehouse>lambdaQuery()
                .eq(ItemWarehouse::getItemId, items.get(0).getId())
                .eq(ItemWarehouse::getWarehouseId, warehouse.getId())
                .ne(original != null, ItemWarehouse::getId, relation.getId())) > 0) {
            throw new ServiceException("该物料与仓库的关系已存在");
        }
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
            relation.setStatus(original != null ? original.getStatus() : CommonStatus.ENABLED.getCode());
        }
        var statusViolations = validator.validateProperty(relation, "status");
        if (!statusViolations.isEmpty()) {
            throw new ServiceException(statusViolations.iterator().next().getMessage());
        }
    }
}
