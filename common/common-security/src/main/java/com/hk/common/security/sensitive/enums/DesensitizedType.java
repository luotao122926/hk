package com.hk.common.security.sensitive.enums;

import com.hk.common.security.sensitive.utils.DesensitizedUtil;

import java.util.function.Function;

/**
 * 数据脱敏类型。
 *
 * @author hk
 * @date 2026-07-30 15:15:00
 */
public enum DesensitizedType {
    /**
     * 姓名脱敏，第 2 位使用星号替换。
     */
    USERNAME(s -> s.replaceAll("(\\S)\\S(\\S*)", "$1*$2")),

    /**
     * 密码脱敏，全部字符使用星号替换。
     */
    PASSWORD(DesensitizedUtil::password),

    /**
     * 身份证脱敏，中间 10 位使用星号替换。
     */
    ID_CARD(s -> s.replaceAll("(\\d{4})\\d{10}(\\d{3}[Xx]|\\d{4})", "$1** **** ****$2")),

    /**
     * 手机号脱敏，中间 4 位使用星号替换。
     */
    PHONE(s -> s.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2")),

    /**
     * 电子邮箱脱敏，仅保留首字母和域名。
     */
    EMAIL(s -> s.replaceAll("(^.)[^@]*(@.*$)", "$1****$2")),

    /**
     * 银行卡号脱敏，保留最后 4 位。
     */
    BANK_CARD(s -> s.replaceAll("\\d{15}(\\d{3})", "**** **** **** **** $1")),

    /**
     * 车牌号码脱敏，支持普通车辆和新能源车辆。
     */
    CAR_LICENSE(DesensitizedUtil::carLicense);

    /**
     * 当前类型对应的脱敏函数。
     */
    private final Function<String, String> desensitizer;

    /**
     * 创建脱敏类型。
     *
     * @param desensitizer 脱敏函数
     */
    DesensitizedType(Function<String, String> desensitizer) {
        this.desensitizer = desensitizer;
    }

    /**
     * 获取脱敏函数。
     *
     * @return 脱敏函数
     */
    public Function<String, String> desensitizer() {
        return desensitizer;
    }
}
