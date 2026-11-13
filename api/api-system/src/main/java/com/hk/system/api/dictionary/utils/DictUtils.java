package com.hk.system.api.dictionary.utils;

import com.alibaba.fastjson2.JSON;
import com.hk.common.core.constant.CacheConstants;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.SpringUtils;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.redis.service.RedisService;
import com.hk.system.api.dictionary.domain.vo.DictCacheVO;
import com.hk.system.api.dictionary.domain.vo.DictDataVO;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * 字典工具类
 *
 * @author hk
 * @date 2026-09-29 16:17:00
 */
public class DictUtils {

    /**
     * 禁止创建字典工具类实例。
     */
    private DictUtils() {
    }

    /**
     * 设置字典缓存
     *
     * @param dictionary 字典缓存视图对象
     */
    public static void setDictCache(DictCacheVO dictionary) {
        SpringUtils.getBean(RedisService.class)
                .setCacheObject(getCacheKey(dictionary.getDictType()), dictionary);
    }

    /**
     * 获取字典缓存
     *
     * @param key 字典类型编码
     * @return 字典缓存视图对象，不存在或旧结构失效时返回空
     */
    public static DictCacheVO getDictCache(String key) {
        Object cache = SpringUtils.getBean(RedisService.class).getCacheObject(getCacheKey(key));
        if (StringUtils.isNotNull(cache)) {
            DictCacheVO dictionary = convertCache(cache);
            if (dictionary == null || !key.equals(dictionary.getDictType())) {
                removeDictCache(key);
                return null;
            }
            return dictionary;
        }
        return null;
    }

    /**
     * 从共享缓存读取启用字典的有效值，不通过远程接口或数据库补查。
     *
     * @param dictType 字典类型编码
     * @return 去重后的启用字典值
     * @throws ServiceException 字典缓存未加载、字典停用或无启用选项时抛出
     */
    public static Set<String> getRequiredDictValues(String dictType) {
        DictCacheVO dictionary = getDictCache(dictType);
        if (dictionary == null) {
            throw new ServiceException("字典缓存未加载，请在系统字典管理中刷新缓存：" + dictType);
        }
        if (!CommonStatus.ENABLED.getCode().equals(dictionary.getStatus())) {
            throw new ServiceException("字典已停用：" + dictType);
        }
        Set<String> values = new LinkedHashSet<>();
        for (DictDataVO option : dictionary.getDictDataList()) {
            if (option != null && CommonStatus.ENABLED.getCode().equals(option.getStatus())
                    && StringUtils.isNotBlank(option.getDictValue())) {
                values.add(option.getDictValue());
            }
        }
        if (values.isEmpty()) {
            throw new ServiceException("字典无启用选项，请在系统字典管理中维护：" + dictType);
        }
        return values;
    }

    /**
     * 将 Redis 反序列化得到的缓存对象转换为字典缓存视图对象。
     *
     * @param cache 缓存对象
     * @return 字典缓存视图对象；旧版裸列表缓存返回空
     */
    static DictCacheVO convertCache(Object cache) {
        if (cache instanceof Collection<?>) {
            return null;
        }
        return JSON.parseObject(JSON.toJSONString(cache), DictCacheVO.class);
    }

    /**
     * 删除指定字典缓存
     *
     * @param key 字典键
     */
    public static void removeDictCache(String key) {
        SpringUtils.getBean(RedisService.class).deleteObject(getCacheKey(key));
    }

    /**
     * 清空字典缓存
     */
    public static void clearDictCache() {
        Collection<String> keys = SpringUtils.getBean(RedisService.class).keys(CacheConstants.SYS_DICT_KEY + "*");
        SpringUtils.getBean(RedisService.class).deleteObject(keys);
    }

    /**
     * 设置cache key
     *
     * @param configKey 参数键
     * @return 缓存键key
     */
    public static String getCacheKey(String configKey) {
        return CacheConstants.SYS_DICT_KEY + configKey;
    }
}
