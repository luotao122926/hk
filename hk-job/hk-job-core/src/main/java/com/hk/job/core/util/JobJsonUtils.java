package com.hk.job.core.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;

/**
 * Job 协议 JSON 转换工具。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
public final class JobJsonUtils {

    /**
     * 保持 Job 协议既有日期格式和 HTML 字符行为的 Gson 实例。
     */
    private static final Gson GSON = new GsonBuilder()
            .setDateFormat("yyyy-MM-dd HH:mm:ss")
            .disableHtmlEscaping()
            .create();

    /**
     * 禁止实例化工具类。
     */
    private JobJsonUtils() {
    }

    /**
     * 将对象转换为 JSON 文本。
     *
     * @param value 待转换对象
     * @return JSON 文本
     */
    public static String toJson(Object value) {
        return GSON.toJson(value);
    }

    /**
     * 将 JSON 文本转换为指定类型。
     *
     * @param json JSON 文本
     * @param type 目标类型
     * @param <T>  目标类型
     * @return 转换结果
     */
    public static <T> T fromJson(String json, Type type) {
        return GSON.fromJson(json, type);
    }

    /**
     * 将 JSON 文本转换为指定类。
     *
     * @param json JSON 文本
     * @param type 目标类
     * @param <T>  目标类型
     * @return 转换结果
     */
    public static <T> T fromJson(String json, Class<T> type) {
        return GSON.fromJson(json, type);
    }

    /**
     * 将 JSON 数组转换为指定元素类型的列表。
     *
     * @param json        JSON 数组文本
     * @param elementType 元素类型
     * @param <T>         元素类型
     * @return 转换后的列表
     */
    public static <T> ArrayList<T> fromJsonList(String json, Class<T> elementType) {
        Type listType = TypeToken.getParameterized(ArrayList.class, elementType).getType();
        return GSON.fromJson(json, listType);
    }
}
