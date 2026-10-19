package com.hk.common.security.utils;

import com.hk.system.api.domain.vo.DictCacheVO;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * 字典缓存工具测试。
 *
 * @author hk
 * @date 2026-09-29 16:17:00
 */
class DictUtilsTest {

    /**
     * 验证旧版裸列表缓存会被识别为失效结构。
     */
    @Test
    void shouldRejectLegacyArrayListCache() {
        Map<String, Object> option = new LinkedHashMap<>();
        option.put("label", "系统用户");
        option.put("value", "USER");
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
        option.put("dictLabel", "系统用户");
        option.put("dictValue", "USER");
        Map<String, Object> cache = new LinkedHashMap<>();
        cache.put("dictId", 1L);
        cache.put("dictName", "系统用户类型");
        cache.put("dictType", "sys_user_type");
        cache.put("dictDataList", List.of(option));

        DictCacheVO result = DictUtils.convertCache(cache);

        assertEquals(1L, result.getDictId());
        assertEquals("系统用户类型", result.getDictName());
        assertEquals("sys_user_type", result.getDictType());
        assertEquals(1, result.getDictDataList().size());
        assertEquals("USER", result.getDictDataList().get(0).getDictValue());
    }
}
