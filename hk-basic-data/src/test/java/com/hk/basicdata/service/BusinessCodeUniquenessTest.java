package com.hk.basicdata.service;

import com.hk.basicdata.controller.ItemController;
import com.hk.basicdata.controller.ProductionLineController;
import com.hk.basicdata.convert.ItemConvert;
import com.hk.basicdata.convert.ProductionLineConvert;
import com.hk.basicdata.domain.Item;
import com.hk.basicdata.domain.ProductionLine;
import com.hk.basicdata.domain.dto.ItemDTO;
import com.hk.basicdata.domain.dto.ProductionLineDTO;
import com.hk.basicdata.domain.vo.ItemVO;
import com.hk.basicdata.mapper.ItemMapper;
import com.hk.basicdata.service.impl.ItemServiceImpl;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.security.utils.SecurityUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 验证新增与更新的单字段、组合编码唯一性校验边界。
 *
 * @author hk
 * @date 2026-10-27 11:30:00
 */
class BusinessCodeUniquenessTest {

    /**
     * 唯一性方法仅查询编码是否存在，不读取或比较主键。
     */
    @Test
    void checksOnlyTheCode() {
        ItemMapper mapper = mock(ItemMapper.class);
        ItemServiceImpl service = new ItemServiceImpl();
        ReflectionTestUtils.setField(service, "itemMapper", mapper);
        when(mapper.selectByItemCode("NEW")).thenReturn(null);
        ItemVO existing = new ItemVO();
        existing.setId(100L);
        when(mapper.selectByItemCode("USED")).thenReturn(existing);

        assertTrue(service.checkItemCodeUnique("NEW"));
        assertFalse(service.checkItemCodeUnique("USED"));
        verify(mapper).selectByItemCode("NEW");
        verify(mapper).selectByItemCode("USED");
        verifyNoMoreInteractions(mapper);
    }

    /**
     * 新增时直接查询编码，已存在时不保存。
     *
     * @param unique 编码是否可用
     */
    @ParameterizedTest
    @CsvSource({"true", "false"})
    void validatesTheCodeBeforeCreating(boolean unique) {
        IItemService service = mock(IItemService.class);
        ItemController controller = controller(service);
        ItemDTO dto = request("NEW");
        when(service.checkItemCodeUnique("NEW")).thenReturn(unique);
        when(service.save(any(Item.class))).thenReturn(true);

        try (var security = mockStatic(SecurityUtils.class)) {
            security.when(SecurityUtils::getUsername).thenReturn("admin");
            assertEquals(unique, AjaxResult.isSuccess(controller.add(dto)));
        }

        verify(service).checkItemCodeUnique("NEW");
        verify(service, times(unique ? 1 : 0)).save(any(Item.class));
        verify(service, never()).getById(any());
    }

    /**
     * 原编码不变时跳过校验，新编码可用时更新，已占用时拒绝更新。
     *
     * @param code       提交的物料代码
     * @param unique     新编码是否可用
     * @param successful 是否应更新成功
     */
    @ParameterizedTest
    @CsvSource({"OLD,false,true", "NEW,true,true", "USED,false,false"})
    void validatesOnlyChangedCodes(String code, boolean unique, boolean successful) {
        IItemService service = mock(IItemService.class);
        ItemController controller = controller(service);
        Item original = new Item();
        original.setId(100L);
        original.setItemCode("OLD");
        when(service.getById(100L)).thenReturn(original);
        if (!"OLD".equals(code)) {
            when(service.checkItemCodeUnique(code)).thenReturn(unique);
        }
        when(service.updateById(any(Item.class))).thenReturn(true);
        ItemDTO dto = request(code);
        dto.setId(100L);

        try (var security = mockStatic(SecurityUtils.class)) {
            security.when(SecurityUtils::getUsername).thenReturn("admin");
            assertEquals(successful, AjaxResult.isSuccess(controller.edit(dto)));
        }

        verify(service).getById(100L);
        verify(service, times("OLD".equals(code) ? 0 : 1)).checkItemCodeUnique(code);
        verify(service, times(successful ? 1 : 0)).updateById(any(Item.class));
    }

    /**
     * 组合编码中任意字段变更都重新校验，原字段组合不变时跳过。
     *
     * @param lineCode   产线编码
     * @param orgCode    组织编码
     * @param unique     新组合是否可用
     * @param successful 是否应更新成功
     */
    @ParameterizedTest
    @CsvSource({"LINE,ORG,false,true", "NEW,ORG,true,true", "LINE,OTHER,false,false"})
    void validatesChangedCompositeCodes(String lineCode, String orgCode, boolean unique, boolean successful) {
        IProductionLineService service = mock(IProductionLineService.class);
        ProductionLineController controller = new ProductionLineController();
        ReflectionTestUtils.setField(controller, "productionLineService", service);
        ReflectionTestUtils.setField(controller, "productionLineConvert", Mappers.getMapper(ProductionLineConvert.class));
        ProductionLine original = new ProductionLine();
        original.setId(100L);
        original.setLineCode("LINE");
        original.setOrgCode("ORG");
        when(service.getById(100L)).thenReturn(original);
        boolean changed = !"LINE".equals(lineCode) || !"ORG".equals(orgCode);
        if (changed) {
            when(service.checkLineCodeUnique(lineCode, orgCode)).thenReturn(unique);
        }
        when(service.updateById(any(ProductionLine.class))).thenReturn(true);
        ProductionLineDTO dto = new ProductionLineDTO();
        dto.setId(100L);
        dto.setLineCode(lineCode);
        dto.setOrgCode(orgCode);

        try (var security = mockStatic(SecurityUtils.class)) {
            security.when(SecurityUtils::getUsername).thenReturn("admin");
            assertEquals(successful, AjaxResult.isSuccess(controller.edit(dto)));
        }

        verify(service, times(changed ? 1 : 0)).checkLineCodeUnique(lineCode, orgCode);
        verify(service, times(successful ? 1 : 0)).updateById(any(ProductionLine.class));
    }

    /**
     * 创建使用真实转换器的接口实例。
     *
     * @param service 隔离的物料服务
     * @return 物料接口实例
     */
    private ItemController controller(IItemService service) {
        ItemController controller = new ItemController();
        ReflectionTestUtils.setField(controller, "itemService", service);
        ReflectionTestUtils.setField(controller, "itemConvert", Mappers.getMapper(ItemConvert.class));
        return controller;
    }

    /**
     * 创建接口方法直接调用所需的请求。
     *
     * @param code 物料代码
     * @return 物料请求
     */
    private ItemDTO request(String code) {
        ItemDTO dto = new ItemDTO();
        dto.setItemCode(code);
        dto.setItemName("测试物料");
        return dto;
    }
}
