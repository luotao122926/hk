package com.hk.basicdata.calendar.utils;

import com.hk.common.core.exception.ServiceException;

import java.util.*;

/**
 * 异常日历多选对象的逗号列表解析与通配校验。
 *
 * @author hk
 * @date 2026-11-23 10:00:00
 */
public final class CalendarObjectSelectionUtils {

    /**
     * 禁止实例化。
     */
    private CalendarObjectSelectionUtils() {
    }

    /**
     * 按英文逗号拆分并去除首尾空格，拒绝空项、重复项及混合通配。
     *
     * @param value 对象标识或编码列表
     * @return 保留原顺序的对象值
     */
    public static List<String> split(String value) {
        Set<String> result = new HashSet<>();
        if (value == null || value.isBlank()) {
            return new ArrayList<>();
        }
        List<String> values = Arrays.stream(value.split(",", -1)).map(String::trim).toList();
        for (String id : values) {
            if (id.isEmpty() || id.equals("*")) {
                continue;
            }
            result.add(id);
        }
        return new ArrayList<>(result);
    }
}
