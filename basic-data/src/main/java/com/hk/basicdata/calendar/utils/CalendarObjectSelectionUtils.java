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
    /**
     * 校验并解析对象标识列表，保留标识与编码快照的原始对应顺序。
     *
     * @param value 英文逗号分隔的正整数标识或单独的全选符号
     * @return 按输入顺序排列的标识
     * @throws ServiceException 标识为空、重复、混合通配或超出整数范围时抛出
     */
    public static List<String> ids(String value) {
        if (value == null || value.isBlank()) {
            throw new ServiceException("对象选择不能为空");
        }
        List<String> values = Arrays.stream(value.split(",", -1)).map(String::trim).toList();
        if (values.stream().distinct().count() != values.size()) {
            throw new ServiceException("对象标识不能重复");
        }
        if (values.contains("*")) {
            if (values.size() != 1) {
                throw new ServiceException("全部对象不能与具体对象同时选择");
            }
            return values;
        }
        for (String id : values) {
            try {
                if (!id.matches("[1-9][0-9]{0,18}") || Long.parseLong(id) <= 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException exception) {
                throw new ServiceException("对象标识必须为正整数，多个标识使用英文逗号分隔");
            }
        }
        return values;
    }

}
