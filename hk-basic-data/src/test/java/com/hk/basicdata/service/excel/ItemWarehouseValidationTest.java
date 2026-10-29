package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.hk.basicdata.convert.ItemWarehouseConvert;
import com.hk.basicdata.domain.Item;
import com.hk.basicdata.domain.ItemWarehouse;
import com.hk.basicdata.domain.Warehouse;
import com.hk.basicdata.mapper.ItemMapper;
import com.hk.basicdata.mapper.WarehouseMapper;
import com.hk.basicdata.service.IItemWarehouseService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService.ValidationData;
import jakarta.validation.Validation;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 物料仓库关系批次导入校验测试。
 *
 * @author hk
 * @date 2026-10-28 00:00:00
 */
class ItemWarehouseValidationTest {

    /**
     * 验证批量映射可解析，并为整个批次生成单条插入和更新语句。
     *
     * @throws Exception 映射资源无法读取时抛出
     */
    @Test
    void parsesBatchMappingsAndBuildsSingleStatements() throws Exception {
        MybatisConfiguration configuration = new MybatisConfiguration();
        String resource = "mapper/basicdata/ItemWarehouseMapper.xml";
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(resource)) {
            assertNotNull(input);
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        ItemWarehouse first = relation("ITEM-A", "STORE", "ORG-A");
        first.setId(1L);
        ItemWarehouse second = relation("ITEM-B", "STORE", "ORG-A");
        second.setId(2L);
        Map<String, Object> parameters = Map.of("list", List.of(first, second));
        String namespace = "com.hk.basicdata.mapper.ItemWarehouseMapper.";
        var insert = configuration.getMappedStatement(namespace + "executeBatchInsert").getBoundSql(parameters);
        assertEquals(32, insert.getParameterMappings().size());
        assertEquals(1, insert.getSql().split("insert into", -1).length - 1);
        var update = configuration.getMappedStatement(namespace + "executeBatchUpdate").getBoundSql(parameters);
        assertEquals(1, update.getSql().split("update item_warehouse", -1).length - 1);
        assertTrue(update.getSql().contains("case id"));
        assertEquals(54, update.getParameterMappings().size());
    }

    /**
     * 校验外键、同编码仓库、批次重复和更新主键，逐行校验不重复访问数据库。
     */
    @Test
    void validatesReferencesAndUpdatesWithoutRowQueries() {
        ItemMapper items = mock(ItemMapper.class);
        WarehouseMapper warehouses = mock(WarehouseMapper.class);
        IItemWarehouseService persistence = mock(IItemWarehouseService.class);
        Item material = new Item();
        material.setId(1L);
        material.setItemCode("ITEM");
        material.setItemName("物料");
        Warehouse first = warehouse(10L, "ORG-A");
        Warehouse second = warehouse(20L, "ORG-B");
        ItemWarehouse existing = relation("ITEM", "STORE", "ORG-A");
        existing.setId(100L);
        existing.setWarehouseId(10L);
        when(items.selectList(any())).thenReturn(List.of(material));
        when(warehouses.selectList(any())).thenReturn(List.of(first, second));
        when(persistence.list(any(Wrapper.class))).thenReturn(List.of(existing));
        ItemWarehouseExcelService service = new ItemWarehouseExcelService();
        ReflectionTestUtils.setField(service, "itemMapper", items);
        ReflectionTestUtils.setField(service, "warehouseMapper", warehouses);
        ReflectionTestUtils.setField(service, "itemWarehouseService", persistence);
        ReflectionTestUtils.setField(service, "itemWarehouseConvert", Mappers.getMapper(ItemWarehouseConvert.class));
        var validationData = new ValidationData<Item, Long, Void, Warehouse>();
        List<ItemWarehouse> rows = List.of(relation("item", "store", "org-a"));
        service.prepareValidation(rows, true, "admin", validationData);
        ImportValidationContext<ItemWarehouse, ValidationData<Item, Long, Void, Warehouse>> context = new ImportValidationContext<>(2, true, "admin", rows, validationData);
        List<String> errors = new ArrayList<>();
        ReflectionTestUtils.invokeMethod(service, "validateBatchUnique", rows.get(0), context, errors);
        service.validateForeignKey(rows.get(0), context, errors);
        service.validateUniqueness(rows.get(0), context, errors);
        assertTrue(errors.isEmpty());
        assertEquals(100L, rows.get(0).getId());
        assertEquals(1L, rows.get(0).getItemId());
        assertEquals(10L, rows.get(0).getWarehouseId());
        assertEquals("物料", rows.get(0).getItemName());
        ReflectionTestUtils.invokeMethod(service, "validateBatchUnique", relation("ITEM", "STORE", "ORG-A"), context, errors);
        assertTrue(errors.stream().anyMatch(error -> error.contains("重复")));
        errors.clear();
        service.validateForeignKey(relation("MISSING", "STORE", ""), context, errors);
        assertTrue(errors.contains("物料编码不存在"));
        assertTrue(errors.contains("仓库编码对应多个组织，请填写组织编码"));
        errors.clear();
        ImportValidationContext<ItemWarehouse, ValidationData<Item, Long, Void, Warehouse>> insert = new ImportValidationContext<>(3, false, "admin", rows, validationData);
        service.validateUniqueness(rows.get(0), insert, errors);
        assertTrue(errors.contains("物料和仓库关系已存在"));
        verify(items, times(1)).selectList(any());
        verify(warehouses, times(1)).selectList(any());
        verify(persistence, times(1)).list(any(Wrapper.class));
        verifyNoMoreInteractions(items, warehouses, persistence);
    }

    /**
     * 校验必填、编码长度、非法状态，以及空批次不触发数据库查询。
     */
    @Test
    void validatesFieldsAndSkipsEmptyBatchQueries() {
        ItemMapper items = mock(ItemMapper.class);
        WarehouseMapper warehouses = mock(WarehouseMapper.class);
        IItemWarehouseService persistence = mock(IItemWarehouseService.class);
        ItemWarehouseExcelService service = new ItemWarehouseExcelService();
        ReflectionTestUtils.setField(service, "itemMapper", items);
        ReflectionTestUtils.setField(service, "warehouseMapper", warehouses);
        ReflectionTestUtils.setField(service, "itemWarehouseService", persistence);
        ReflectionTestUtils.setField(service, "itemWarehouseConvert", Mappers.getMapper(ItemWarehouseConvert.class));
        service.prepareValidation(List.of(), false, "admin", new ValidationData<Item, Long, Void, Warehouse>());
        verifyNoInteractions(items, warehouses, persistence);
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            ReflectionTestUtils.setField(service, "validator", factory.getValidator());
            ItemWarehouse row = relation("", "X".repeat(21), "");
            row.setStatus("INVALID");
            List<String> errors = new ArrayList<>();
            service.validateFieldLegal(row, new ImportValidationContext<>(2, false, "admin",
                    List.of(row), new ValidationData<Item, Long, Void, Warehouse>()), errors);
            assertTrue(errors.contains("物料编码不能为空"));
            assertTrue(errors.contains("仓库编码不能超过20个字符"));
            assertTrue(errors.contains("状态只能为0（启用）或1（停用）"));
        }
    }

    /**
     * 创建指定组织的同编码仓库。
     *
     * @param id      仓库标识
     * @param orgCode 组织编码
     * @return 仓库
     */
    private Warehouse warehouse(Long id, String orgCode) {
        Warehouse row = new Warehouse();
        row.setId(id);
        row.setWarehouseCode("STORE");
        row.setWarehouseName("仓库");
        row.setOrgCode(orgCode);
        row.setOrgName("组织");
        return row;
    }

    /**
     * 创建导入关系。
     *
     * @param itemCode      物料编码
     * @param warehouseCode 仓库编码
     * @param orgCode       组织编码
     * @return 关系
     */
    private ItemWarehouse relation(String itemCode, String warehouseCode, String orgCode) {
        ItemWarehouse row = new ItemWarehouse();
        row.setItemCode(itemCode);
        row.setWarehouseCode(warehouseCode);
        row.setOrgCode(orgCode);
        return row;
    }
}
