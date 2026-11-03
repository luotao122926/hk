package com.hk.basicdata.service;

import com.hk.basicdata.domain.dto.ItemWarehouseDTO;
import com.hk.basicdata.domain.vo.ItemWarehouseVO;
import com.hk.basicdata.service.impl.ItemWarehouseServiceImpl;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.model.LabelValue;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 仓库物料映射的分组、完整性及权限失败行为测试。
 *
 * @author hk
 * @date 2026-11-03 09:50:00
 */
class ItemWarehouseMappingTest {

    /**
     * 验证一个仓库关联超过十个物料时不截断，同一物料可关联不同仓库。
     */
    @Test
    void groupsAllRowsAndDeduplicatesWithinEachWarehouse() {
        ItemWarehouseServiceImpl service = spy(new ItemWarehouseServiceImpl());
        ItemWarehouseDTO query = new ItemWarehouseDTO();
        List<ItemWarehouseVO> rows = new ArrayList<>();
        for (int index = 1; index <= 12; index++) {
            rows.add(relation("WH-01", "ITEM-" + index));
        }
        rows.add(relation("WH-01", "ITEM-1"));
        rows.add(relation("WH-02", "ITEM-1"));
        doReturn(rows).when(service).selectItemWarehouseList(query);
        var result = service.selectWarehouseItemMap(query);
        assertEquals(List.of("WH-01", "WH-02"), new ArrayList<>(result.keySet()));
        assertEquals(12, result.get("WH-01").size());
        assertEquals(List.of("ITEM-1"), result.get("WH-02").stream().map(LabelValue::getValue).toList());
        assertEquals("物料ITEM-1（ITEM-1）", result.get("WH-01").get(0).getLabel());
        verify(service).selectItemWarehouseList(query);
    }

    /**
     * 验证空结果返回空映射，权限异常直接抛出而不补查未授权数据。
     */
    @Test
    void preservesEmptyResultAndPermissionFailure() {
        ItemWarehouseServiceImpl service = spy(new ItemWarehouseServiceImpl());
        ItemWarehouseDTO query = new ItemWarehouseDTO();
        query.setWarehouseCode("WH-HIDDEN");
        doReturn(List.of()).when(service).selectItemWarehouseList(query);
        assertTrue(service.selectWarehouseItemMap(query).isEmpty());
        doThrow(new ServiceException("无数据访问权限")).when(service).selectItemWarehouseList(query);
        assertThrows(ServiceException.class, () -> service.selectWarehouseItemMap(query));
        verify(service, never()).list();
    }

    /**
     * 构建独立关系记录。
     *
     * @param warehouseCode 仓库编码
     * @param itemCode 物料编码
     * @return 物料仓库关系
     */
    private ItemWarehouseVO relation(String warehouseCode, String itemCode) {
        ItemWarehouseVO row = new ItemWarehouseVO();
        row.setWarehouseCode(warehouseCode);
        row.setItemCode(itemCode);
        row.setItemName("物料" + itemCode);
        return row;
    }
}
