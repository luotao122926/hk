package com.hk.common.security.utils;

import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.SpringUtils;
import com.hk.common.redis.service.RedisService;
import com.hk.system.api.domain.vo.DictCacheVO;
import com.hk.system.api.domain.vo.DictDataVO;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

/**
 * 字典缓存工具测试。
 *
 * @author hk
 * @date 2026-09-29 16:17:00
 */
class DictUtilsTest {

    /**
     * 验证只读取一次共享缓存，并排除停用、空白和重复的字典值。
     */
    @Test
    void shouldReadEnabledValuesFromSharedCache() {
        DictCacheVO dictionary = enabledDictionary();
        DictDataVO enabled = dictionary.getDictDataList().get(0);
        DictDataVO disabled = new DictDataVO();
        disabled.setStatus(CommonStatus.DISABLED.getCode());
        disabled.setDictValue("KG");
        DictDataVO blank = new DictDataVO();
        blank.setStatus(CommonStatus.ENABLED.getCode());
        blank.setDictValue(" ");
        dictionary.setDictDataList(List.of(enabled, enabled, disabled, blank));
        RedisService redis = mock(RedisService.class);
        when(redis.getCacheObject(DictUtils.getCacheKey("item_uom"))).thenReturn(dictionary);

        try (var spring = mockStatic(SpringUtils.class)) {
            spring.when(() -> SpringUtils.getBean(RedisService.class)).thenReturn(redis);
            assertEquals(Set.of("PCS"), DictUtils.getRequiredDictValues("item_uom"));
        }

        verify(redis).getCacheObject(DictUtils.getCacheKey("item_uom"));
        verifyNoMoreInteractions(redis);
    }

    /**
     * 验证缺失、停用或无有效选项的字典缓存明确报错，不触发远程补查。
     */
    @Test
    void shouldRejectUnavailableDictionaryCache() {
        RedisService redis = mock(RedisService.class);
        DictCacheVO disabled = enabledDictionary();
        disabled.setStatus(CommonStatus.DISABLED.getCode());
        DictCacheVO empty = enabledDictionary();
        empty.setDictDataList(List.of());
        when(redis.getCacheObject(DictUtils.getCacheKey("item_uom")))
                .thenReturn(null, disabled, empty);

        try (var spring = mockStatic(SpringUtils.class)) {
            spring.when(() -> SpringUtils.getBean(RedisService.class)).thenReturn(redis);
            assertEquals("字典缓存未加载，请在系统字典管理中刷新缓存：item_uom",
                    assertThrows(ServiceException.class, () -> DictUtils.getRequiredDictValues("item_uom")).getMessage());
            assertEquals("字典已停用：item_uom",
                    assertThrows(ServiceException.class, () -> DictUtils.getRequiredDictValues("item_uom")).getMessage());
            assertEquals("字典无启用选项，请在系统字典管理中维护：item_uom",
                    assertThrows(ServiceException.class, () -> DictUtils.getRequiredDictValues("item_uom")).getMessage());
        }

        verify(redis, times(3)).getCacheObject(DictUtils.getCacheKey("item_uom"));
        verifyNoMoreInteractions(redis);
    }

    /**
     * 创建包含一个启用单位的字典缓存。
     *
     * @return 启用的字典缓存
     */
    private DictCacheVO enabledDictionary() {
        DictCacheVO dictionary = new DictCacheVO();
        dictionary.setDictType("item_uom");
        dictionary.setStatus(CommonStatus.ENABLED.getCode());
        DictDataVO option = new DictDataVO();
        option.setStatus(CommonStatus.ENABLED.getCode());
        option.setDictValue("PCS");
        dictionary.setDictDataList(List.of(option));
        return dictionary;
    }

    /**
     * 验证旧版裸列表缓存会被识别为失效结构。
     */
    @Test
    void shouldRejectLegacyArrayListCache() {
        Map<String, Object> option = new LinkedHashMap<>();
        option.put("label", "采购流程");
        option.put("value", "PURCHASE");
        List<Map<String, Object>> cache = new ArrayList<>();
        cache.add(option);

        DictCacheVO result = DictUtils.convertCache(cache);

        assertNull(result);
    }

    /**
     * 验证字典缓存对象能够还原字典类型及其数据项集合。
     */
    @Test
    void shouldConvertDictionaryCacheObject() {
        Map<String, Object> option = new LinkedHashMap<>();
        option.put("dictLabel", "采购流程");
        option.put("dictValue", "PURCHASE");
        Map<String, Object> cache = new LinkedHashMap<>();
        cache.put("dictId", 1L);
        cache.put("dictName", "工作流业务类型");
        cache.put("dictType", "workflow_business_type");
        cache.put("dictDataList", List.of(option));

        DictCacheVO result = DictUtils.convertCache(cache);

        assertEquals(1L, result.getDictId());
        assertEquals("工作流业务类型", result.getDictName());
        assertEquals("workflow_business_type", result.getDictType());
        assertEquals(1, result.getDictDataList().size());
        assertEquals("PURCHASE", result.getDictDataList().get(0).getDictValue());
    }
}
