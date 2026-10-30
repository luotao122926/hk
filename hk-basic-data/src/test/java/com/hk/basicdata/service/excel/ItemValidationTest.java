package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.hk.basicdata.api.enums.ItemMakeOrBuy;
import com.hk.basicdata.api.enums.MaterialCategory;
import com.hk.basicdata.constant.ItemConstants;
import com.hk.basicdata.controller.ItemController;
import com.hk.basicdata.convert.ItemConvert;
import com.hk.basicdata.domain.Item;
import com.hk.basicdata.domain.dto.ItemDTO;
import com.hk.basicdata.domain.excel.ItemExcel;
import com.hk.basicdata.mapper.ProductFamilyMapper;
import com.hk.basicdata.service.IItemService;
import com.hk.basicdata.service.impl.ItemServiceImpl;
import com.hk.common.core.annotation.Excel;
import com.hk.common.core.common.factory.CommonEnumFactory;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.processor.EasyExcelProcessor;
import com.hk.common.core.excel.processor.EasyExcelWriteHandlerRegistry;
import com.hk.common.core.excel.processor.ExcelFieldDefinition;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.security.utils.DictUtils;
import jakarta.validation.Validation;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentMatchers;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.bind.WebDataBinder;
import tools.jackson.databind.json.JsonMapper;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 验证物料请求约束、批量导入预查及枚举转换。
 *
 * @author hk
 * @date 2026-10-26 17:00:00
 */
class ItemValidationTest {

    /**
     * 验证业务枚举保留中文接口值，并兼容列表参数绑定。
     *
     * @param category 物料类别
     */
    @ParameterizedTest
    @EnumSource(MaterialCategory.class)
    void preservesCategoryCodesInJsonAndQuery(MaterialCategory category) {
        JsonMapper jsonMapper = JsonMapper.builder().build();
        String json = "\"" + category.getCode() + "\"";
        assertEquals(json, jsonMapper.writeValueAsString(category));
        assertEquals(category, jsonMapper.readValue(json, MaterialCategory.class));
        ItemDTO dto = jsonMapper.readValue("{\"itemCategory\":" + json + "}", ItemDTO.class);
        assertEquals(category, dto.getItemCategory());
        WebDataBinder binder = new WebDataBinder(new ItemDTO());
        new ItemController().initBinder(binder);
        assertEquals(category, binder.convertIfNecessary(category.getCode(), MaterialCategory.class));
        assertNull(binder.convertIfNecessary("", MaterialCategory.class));
        assertThrows(RuntimeException.class, () -> binder.convertIfNecessary("其他类别", MaterialCategory.class));
        assertThrows(RuntimeException.class, () -> jsonMapper.readValue("\"其他类别\"", MaterialCategory.class));
    }

    /**
     * 验证获取方式的中文编码、请求绑定和 Excel 双向转换。
     *
     * @param mode 获取方式
     * @throws Exception Excel 属性反射失败
     */
    @ParameterizedTest
    @EnumSource(ItemMakeOrBuy.class)
    void preservesMakeOrBuyCodesInJsonQueryAndExcel(ItemMakeOrBuy mode) throws Exception {
        JsonMapper jsonMapper = JsonMapper.builder().build();
        String json = "\"" + mode.getCode() + "\"";
        assertEquals(json, jsonMapper.writeValueAsString(mode));
        assertEquals(mode, jsonMapper.readValue(json, ItemMakeOrBuy.class));
        ItemDTO dto = jsonMapper.readValue("{\"makeOrBuy\":" + json + "}", ItemDTO.class);
        assertEquals(mode, dto.getMakeOrBuy());
        WebDataBinder binder = new WebDataBinder(new ItemDTO());
        new ItemController().initBinder(binder);
        assertEquals(mode, binder.convertIfNecessary(mode.getCode(), ItemMakeOrBuy.class));
        assertNull(binder.convertIfNecessary("", ItemMakeOrBuy.class));
        assertThrows(RuntimeException.class, () -> binder.convertIfNecessary("外购", ItemMakeOrBuy.class));
        assertThrows(RuntimeException.class, () -> jsonMapper.readValue("\"外购\"", ItemMakeOrBuy.class));
        Field field = ItemExcel.class.getDeclaredField("makeOrBuy");
        Excel annotation = field.getAnnotation(Excel.class);
        EnumExcelConverter converter = new EnumExcelConverter();
        assertEquals(mode.getValue(), converter.exportValue(mode, field, annotation));
        assertEquals(mode, converter.importValue(mode.getCode(), field, annotation));
        assertThrows(RuntimeException.class, () -> converter.importValue("外购", field, annotation));
    }

    /**
     * 验证普通 Controller 无需声明枚举，默认只保留日期绑定。
     */
    @Test
    void keepsDefaultBinderWithoutBusinessEnums() {
        WebDataBinder binder = new WebDataBinder(new ItemDTO());
        new BaseController().initBinder(binder);
        assertNull(binder.findCustomEditor(MaterialCategory.class, null));
        assertNull(binder.findCustomEditor(ItemMakeOrBuy.class, null));
        assertNotNull(binder.findCustomEditor(Date.class, null));
        assertNotNull(binder.convertIfNecessary("2026-10-27", Date.class));
    }

    /**
     * 验证公共枚举工厂可以发现基础数据模块的业务枚举。
     */
    @Test
    void discoversBusinessCategoryWithoutDuplicateEnum() {
        CommonEnumFactory factory = new CommonEnumFactory();
        factory.init();
        assertEquals(List.of(MaterialCategory.values()), factory.getByName("MaterialCategory"));
        assertTrue(factory.getByName("ItemCategory").isEmpty());
        assertEquals(List.of(ItemMakeOrBuy.values()), factory.getByName("ItemMakeOrBuy"));
    }

    /**
     * 验证真实 Excel 往返保留四位高精度成本、可空日期和布尔值。
     *
     * @throws Exception 文件处理或字段反射失败
     */
    @Test
    void roundTripsItemWorkbookWithoutPrecisionLoss() throws Exception {
        EasyExcelProcessor processor = new EasyExcelProcessor(new EasyExcelWriteHandlerRegistry());
        List<ExcelFieldDefinition> fields = Arrays.stream(ItemExcel.class.getDeclaredFields())
                .map(field -> new ExcelFieldDefinition(field.getName(), field.getAnnotation(Excel.class).name(),
                        field.getAnnotation(Excel.class).sort(), field, field.getAnnotation(Excel.class)))
                .toList();
        ItemExcel source = new ItemExcel();
        source.setItemCode("CODE");
        source.setItemName("物料");
        source.setProductFamilyId("1");
        source.setItemCategory(MaterialCategory.FINISHED);
        source.setUom("PCS");
        source.setMakeOrBuy(ItemMakeOrBuy.MAKE);
        source.setMfgLeadTimeDays(0);
        source.setPurLeadTimeDays(2);
        source.setSubstituteFlag("否");
        source.setStatus("0");
        source.setPhantomFlag(false);
        source.setPackagingFlag(true);
        source.setCriticalItemFlag(true);
        source.setExpiryCostRate(new BigDecimal("9.9999"));
        source.setUnitCost(new BigDecimal("9999999999999999.9999"));
        MockHttpServletResponse response = new MockHttpServletResponse();
        processor.exportExcel(response, List.of(source), ItemExcel.class, "物料", fields);
        List<ItemExcel> actual = processor.importExcel(
                new ByteArrayInputStream(response.getContentAsByteArray()), ItemExcel.class, fields);
        assertEquals(1, actual.size());
        assertEquals(MaterialCategory.FINISHED, actual.get(0).getItemCategory());
        assertEquals(ItemMakeOrBuy.MAKE, actual.get(0).getMakeOrBuy());
        assertEquals(source.getUnitCost(), actual.get(0).getUnitCost());
        assertEquals(source.getExpiryCostRate(), actual.get(0).getExpiryCostRate());
        assertNull(actual.get(0).getMaintainValidFrom());
        assertEquals(false, actual.get(0).getPhantomFlag());
        assertEquals(true, actual.get(0).getPackagingFlag());
        Field date = ItemExcel.class.getDeclaredField("maintainValidFrom");
        assertThrows(RuntimeException.class, () -> ReflectionTestUtils.invokeMethod(processor, "convertValue",
                "2026-02-30", date, date.getAnnotation(Excel.class)));
    }

    /**
     * 验证必填、长度、枚举、整数天数和成本精度边界。
     *
     * @param field 属性名称
     * @param value 非法属性值
     */
    @ParameterizedTest
    @CsvSource({
            "itemCode,123456789012345678901", "itemName,",
            "itemCategory,", "makeOrBuy,",
            "uom,123456789012345678901", "mfgLeadTimeDays,-1", "purLeadTimeDays,1000000000",
            "substituteFlag,1", "status,INVALID", "shelfLife,123",
            "expiryCostRate,10.0000", "expiryCostRate,0.00001",
            "unitCost,-0.0001", "unitCost,10000000000000000.0000"
    })
    void rejectsInvalidContractValues(String field, String value) {
        ItemDTO dto = validDto();
        new BeanWrapperImpl(dto).setPropertyValue(field, value);
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            assertFalse(factory.getValidator().validate(dto).isEmpty());
        }
    }

    /**
     * 验证可空日期、保质期字符串和四位成本边界。
     */
    @Test
    void acceptsFourDecimalCostsAndRejectsReversedDates() {
        ItemDTO dto = validDto();
        dto.setShelfLife("长期");
        dto.setExpiryCostRate(new BigDecimal("9.9999"));
        dto.setUnitCost(new BigDecimal("9999999999999999.9999"));
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            assertTrue(factory.getValidator().validate(dto).isEmpty());
            dto.setMaintainValidFrom(LocalDate.of(2026, 10, 26));
            dto.setMaintainValidTo(LocalDate.of(2026, 10, 25));
            assertTrue(factory.getValidator().validate(dto).stream()
                    .anyMatch(value -> value.getMessage().contains("不能早于")));
        }
    }

    /**
     * 验证新增、编辑与导入共用的请求契约不对产品组标识添加约束。
     *
     * @param productFamilyId 产品组标识
     */
    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "abc", "0", "999", "123456789012345678901"})
    void acceptsProductFamilyIdWithoutValidation(String productFamilyId) {
        ItemDTO dto = validDto();
        dto.setProductFamilyId(productFamilyId);
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            assertTrue(factory.getValidator().validate(dto).isEmpty());
        }
    }

    /**
     * 验证导入只预查一次，批次校验与数据库唯一性校验分离，支持更新时回填主键。
     */
    @Test
    void preloadsReferencesAndSeparatesUniqueChecks() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), Item.class);

        IItemService service = mock(IItemService.class);
        ItemConvert convert = Mappers.getMapper(ItemConvert.class);
        Item existing = convert.toEntity(validDto());
        existing.setId(88L);
        when(service.list(ArgumentMatchers.<Wrapper<Item>>any())).thenReturn(List.of(existing));
        ItemExcelService excel = new ItemExcelService(service, Mappers.getMapper(ItemConvert.class));
        ReflectionTestUtils.setField(excel, "itemConvert", convert);
        Item first = convert.toEntity(validDto());
        Item duplicate = convert.toEntity(validDto());
        duplicate.setItemCode("code");
        List<Item> rows = List.of(first, duplicate);

        ImportValidationContext<Item> validationData;
        try (var dictionary = mockStatic(DictUtils.class)) {
            dictionary.when(() -> DictUtils.getRequiredDictValues(ItemConstants.UOM_DICT_TYPE))
                    .thenReturn(Set.of("PCS"));
            validationData = new ImportValidationContext<>(0, true, "admin", rows);
            excel.prepareValidation(validationData);
            dictionary.verify(() -> DictUtils.getRequiredDictValues(ItemConstants.UOM_DICT_TYPE), times(1));
        }
        assertEquals(Set.of("PCS"), validationData.getDictionaryValues());
        List<String> errors = new ArrayList<>();
        ImportValidationContext<Item> firstContext = new ImportValidationContext<>(1, true, "admin", rows, validationData);
        ReflectionTestUtils.invokeMethod(excel, "validateBatchUnique", first, firstContext, errors);
        ReflectionTestUtils.invokeMethod(excel, "validateUniqueness", first, firstContext, errors);
        assertTrue(errors.isEmpty());
        assertEquals(88L, first.getId());
        ImportValidationContext<Item> secondContext = new ImportValidationContext<>(2, true, "admin", rows, validationData);
        ReflectionTestUtils.invokeMethod(excel, "validateBatchUnique", duplicate, secondContext, errors);
        assertFalse(errors.isEmpty());
        errors.clear();
        ReflectionTestUtils.invokeMethod(excel, "validateUniqueness", duplicate, secondContext, errors);
        assertTrue(errors.isEmpty(), "数据库唯一性校验不重复执行批次唯一性校验");
        ReflectionTestUtils.invokeMethod(excel, "validateUniqueness", duplicate, new ImportValidationContext<>(2, false, "admin", rows, validationData), errors);
        duplicate.setId(null);
        ReflectionTestUtils.invokeMethod(excel, "validateUniqueness", duplicate, new ImportValidationContext<>(2, false, "admin", rows, validationData), errors);
        assertTrue(errors.stream().anyMatch(error -> error.contains("已存在")));
        verify(service, times(1)).list(ArgumentMatchers.<Wrapper<Item>>any());
        verifyNoMoreInteractions(service);
    }

    /**
     * 验证新增、编辑只从字典缓存校验单位，不查询或校验产品组。
     */
    @Test
    void validatesUomUsingCachedDictionaryValues() {
        ItemServiceImpl service = new ItemServiceImpl();
        ProductFamilyMapper groups = mock(ProductFamilyMapper.class);
        ReflectionTestUtils.setField(service, "productFamilyMapper", groups);
        ItemDTO dto = validDto();

        try (var dictionary = mockStatic(DictUtils.class)) {
            dictionary.when(() -> DictUtils.getRequiredDictValues(ItemConstants.UOM_DICT_TYPE))
                    .thenReturn(Set.of("PCS"));
            for (String productFamilyId : Arrays.asList(null, "", "abc", "999")) {
                dto.setProductFamilyId(productFamilyId);
                assertDoesNotThrow(() -> service.validateReferences(dto));
            }

            dto.setUom("INVALID");
            assertEquals("计量单位不在启用的数据字典中",
                    assertThrows(ServiceException.class, () -> service.validateReferences(dto)).getMessage());

            ServiceException missing = new ServiceException("字典缓存未加载");
            dictionary.when(() -> DictUtils.getRequiredDictValues(ItemConstants.UOM_DICT_TYPE))
                    .thenThrow(missing);
            assertSame(missing, assertThrows(ServiceException.class, () -> service.validateReferences(dto)));
            verifyNoInteractions(groups);
        }
    }

    /**
     * 验证布尔枚举直接返回布尔类型，拒绝未知值。
     *
     * @throws Exception 字段反射失败
     */
    @Test
    void convertsBooleanExcelValuesStrictly() throws Exception {
        var field = ItemExcel.class.getDeclaredField("phantomFlag");
        Excel annotation = field.getAnnotation(Excel.class);
        EnumExcelConverter converter = new EnumExcelConverter();
        assertEquals(true, converter.importValue("是", field, annotation));
        assertEquals(false, converter.importValue("false", field, annotation));
        assertEquals("0", converter.exportValue(true, field, annotation));
        assertThrows(RuntimeException.class, () -> converter.importValue("未知", field, annotation));
    }

    /**
     * 创建满足物料约束的请求对象。
     *
     * @return 有效请求
     */
    private ItemDTO validDto() {
        ItemDTO dto = new ItemDTO();
        dto.setItemCode("CODE");
        dto.setItemName("物料");
        dto.setProductFamilyId("1");
        dto.setItemCategory(MaterialCategory.FINISHED);
        dto.setUom("PCS");
        dto.setMakeOrBuy(ItemMakeOrBuy.MAKE);
        dto.setMfgLeadTimeDays(0);
        dto.setPurLeadTimeDays(0);
        dto.setSubstituteFlag("否");
        dto.setStatus("0");
        dto.setPhantomFlag(false);
        dto.setPackagingFlag(false);
        dto.setCriticalItemFlag(false);
        return dto;
    }
}
