package com.hk.basicdata.controller;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.hk.basicdata.domain.dto.ItemWarehouseDTO;
import com.hk.basicdata.domain.vo.EquipmentVO;
import com.hk.basicdata.domain.vo.PoolCapacityBucketVO;
import com.hk.basicdata.domain.vo.SalesOrderVO;
import com.hk.basicdata.domain.vo.WarehouseVO;
import com.hk.basicdata.service.IEquipmentService;
import com.hk.basicdata.service.IItemWarehouseService;
import com.hk.basicdata.service.IPoolCapacityBucketService;
import com.hk.basicdata.service.ISalesOrderService;
import com.hk.basicdata.service.IWarehouseService;
import com.hk.common.core.model.LabelValue;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 基础数据下拉分页与仓库物料映射的 HTTP 契约测试。
 *
 * @author hk
 * @date 2026-11-03 09:50:00
 */
class BasicDataOptionsHttpTest {

    /**
     * 独立接口测试入口。
     */
    private MockMvc mvc;

    /**
     * 用于验证映射接口筛选条件的业务依赖。
     */
    private IItemWarehouseService itemWarehouseService;

    /**
     * 注册实际控制器及隔离业务查询依赖。
     */
    @BeforeEach
    void setUp() {
        IEquipmentService equipments = mock(IEquipmentService.class);
        IWarehouseService warehouses = mock(IWarehouseService.class);
        ISalesOrderService orders = mock(ISalesOrderService.class);
        IPoolCapacityBucketService buckets = mock(IPoolCapacityBucketService.class);
        itemWarehouseService = mock(IItemWarehouseService.class);
        EquipmentController equipment = new EquipmentController();
        WarehouseController warehouse = new WarehouseController();
        SalesOrderController order = new SalesOrderController();
        PoolCapacityBucketController bucket = new PoolCapacityBucketController();
        ItemWarehouseController relation = new ItemWarehouseController();
        ReflectionTestUtils.setField(equipment, "equipmentService", equipments);
        ReflectionTestUtils.setField(warehouse, "warehouseService", warehouses);
        ReflectionTestUtils.setField(order, "salesOrderService", orders);
        ReflectionTestUtils.setField(bucket, "poolCapacityBucketService", buckets);
        ReflectionTestUtils.setField(relation, "itemWarehouseService", itemWarehouseService);
        EquipmentVO equipmentRow = new EquipmentVO();
        equipmentRow.setEquipmentCode("EQ-01");
        equipmentRow.setEquipmentName("设备一");
        WarehouseVO warehouseRow = new WarehouseVO();
        warehouseRow.setWarehouseCode("WH-01");
        warehouseRow.setWarehouseName("仓库一");
        SalesOrderVO orderRow = new SalesOrderVO();
        orderRow.setOrderLineId("SO-01-1");
        orderRow.setCustomerName("客户一");
        PoolCapacityBucketVO bucketRow = new PoolCapacityBucketVO();
        bucketRow.setId(501L);
        bucketRow.setPoolCode("POOL-01");
        bucketRow.setPoolName("资源池一");
        bucketRow.setBucketStartDate(LocalDate.of(2026, 11, 3));
        bucketRow.setBucketGranularity("DAY");
        when(equipments.selectEquipmentList(any())).thenAnswer(invocation -> page(equipmentRow));
        when(warehouses.selectWarehouseList(any())).thenAnswer(invocation -> page(warehouseRow));
        when(orders.selectSalesOrderList(any())).thenAnswer(invocation -> page(orderRow));
        when(buckets.selectPoolCapacityBucketList(any())).thenAnswer(invocation -> page(bucketRow));
        mvc = MockMvcBuilders.standaloneSetup(equipment, warehouse, order, bucket, relation)
                .setMessageConverters(new JacksonJsonHttpMessageConverter(JsonMapper.builder().build())).build();
    }

    /**
     * 清理未经过数据库插件消费的分页状态。
     */
    @AfterEach
    void clearPage() {
        PageHelper.clearPage();
    }

    /**
     * 验证实际 GET 路由、选项值类型及分页总数，调用者不能改写固定页大小。
     *
     * @param resource 资源接口路径
     * @param expectedValue 预期业务选项值
     * @throws Exception 请求或响应解析失败时抛出
     */
    @ParameterizedTest
    @CsvSource({"equipment,EQ-01", "warehouse,WH-01", "salesOrder,SO-01-1", "poolCapacityBucket,501"})
    void preservesDatabasePaginationAndOptionValue(String resource, String expectedValue) throws Exception {
        String body = mvc.perform(get("/" + resource + "/labelValueOptions")
                        .param("pageNum", "2").param("pageSize", "999"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        var data = JsonMapper.builder().build().readTree(body).get("data");
        assertEquals(21, data.get("total").asInt());
        assertEquals(2, data.get("pageNum").asInt());
        assertEquals(10, data.get("pageSize").asInt());
        assertTrue(data.get("hasMore").asBoolean());
        assertEquals(expectedValue, data.get("rows").get(0).get("value").asText());
        assertFalse(data.get("rows").get(0).get("label").asText().isBlank());
        assertEquals(resource.equals("poolCapacityBucket"), data.get("rows").get(0).get("value").isNumber());
        String lastBody = mvc.perform(get("/" + resource + "/labelValueOptions").param("pageNum", "3"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertFalse(JsonMapper.builder().build().readTree(lastBody).get("data").get("hasMore").asBoolean());
    }

    /**
     * 验证缺省页码与非法非正页码规范化为第一页。
     *
     * @throws Exception 请求失败时抛出
     */
    @Test
    void defaultsAndNormalizesFirstPage() throws Exception {
        for (String pageNum : List.of("", "0", "-1")) {
            var request = get("/equipment/labelValueOptions");
            if (!pageNum.isEmpty()) {
                request.param("pageNum", pageNum);
            }
            String body = mvc.perform(request).andExpect(status().isOk())
                    .andReturn().getResponse().getContentAsString();
            assertEquals(1, JsonMapper.builder().build().readTree(body).get("data").get("pageNum").asInt());
        }
    }

    /**
     * 验证映射接口使用 JSON 条件且不启动分页，空对象可查询全部可访问关系。
     *
     * @throws Exception 请求失败时抛出
     */
    @Test
    void bindsWarehouseFiltersWithoutPaging() throws Exception {
        when(itemWarehouseService.selectWarehouseItemMap(any())).thenAnswer(invocation -> {
            assertNull(PageHelper.getLocalPage());
            return Map.of("WH-01", List.of(new LabelValue<>("物料一（ITEM-01）", "ITEM-01")));
        });
        String body = mvc.perform(post("/itemWarehouse/warehouseItemMap")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"warehouseCode\":\"WH-01\",\"orgCode\":\"ORG-01\",\"status\":\"0\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        var option = JsonMapper.builder().build().readTree(body).get("data").get("WH-01").get(0);
        assertEquals("ITEM-01", option.get("value").asText());
        ArgumentCaptor<ItemWarehouseDTO> query = ArgumentCaptor.forClass(ItemWarehouseDTO.class);
        verify(itemWarehouseService).selectWarehouseItemMap(query.capture());
        assertEquals("WH-01", query.getValue().getWarehouseCode());
        assertEquals("ORG-01", query.getValue().getOrgCode());
        assertEquals("0", query.getValue().getStatus());
        mvc.perform(post("/itemWarehouse/warehouseItemMap").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isOk());
        mvc.perform(get("/itemWarehouse/warehouseItemMap")).andExpect(status().isMethodNotAllowed());
    }

    /**
     * 模拟数据库插件返回的分页集合，验证查询在转换选项之前已开启固定分页。
     *
     * @param row 分页记录
     * @param <T> 记录类型
     * @return 保留总数的数据库分页集合
     */
    private <T> Page<T> page(T row) {
        Page<?> pagination = PageHelper.getLocalPage();
        assertNotNull(pagination);
        assertEquals(10, pagination.getPageSize());
        Page<T> rows = new Page<>(pagination.getPageNum(), pagination.getPageSize());
        rows.setTotal(21);
        rows.add(row);
        PageHelper.clearPage();
        return rows;
    }
}
