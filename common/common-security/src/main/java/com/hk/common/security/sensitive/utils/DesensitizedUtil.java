package com.hk.common.security.sensitive.utils;

import com.hk.common.core.utils.StringUtils;

/**
 * 数据脱敏工具类。
 *
 * @author hk
 * @date 2026-07-30 15:15:00
 */
public final class DesensitizedUtil {

    /**
     * 禁止创建数据脱敏工具类实例。
     */
    private DesensitizedUtil() {
    }

    /**
     * 将密码全部字符替换为星号。
     *
     * @param password 密码
     * @return 脱敏后的密码
     */
    public static String password(String password) {
        if (StringUtils.isBlank(password)) {
            return StringUtils.EMPTY;
        }
        return StringUtils.repeat('*', password.length());
    }

    /**
     * 隐藏车牌号码中间部分，长度不合法时返回原值。
     *
     * @param carLicense 完整的车牌号
     * @return 脱敏后的车牌
     */
    public static String carLicense(String carLicense) {
        if (StringUtils.isBlank(carLicense)) {
            return StringUtils.EMPTY;
        }
        if (carLicense.length() == 7) {
            carLicense = StringUtils.hide(carLicense, 3, 6);
        } else if (carLicense.length() == 8) {
            carLicense = StringUtils.hide(carLicense, 3, 7);
        }
        return carLicense;
    }
}
