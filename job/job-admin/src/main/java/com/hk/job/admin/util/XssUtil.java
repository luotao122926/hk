package com.hk.job.admin.util;

import java.util.regex.Pattern;

/**
 * Job 输入内容安全校验工具。
 *
 * @author hk
 * @date 2026-09-15 10:20:00
 */
public final class XssUtil {

    /**
     * 常见 XSS 攻击模式。
     */
    private static final Pattern[] PATTERNS = {
            Pattern.compile("<(no)?script[^>]*>.*?</(no)?script>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL),
            Pattern.compile("javascript:", Pattern.CASE_INSENSITIVE),
            Pattern.compile("vbscript:", Pattern.CASE_INSENSITIVE),
            Pattern.compile("on(load|error|click|mouseover|focus|blur|submit|change|input)\\s*=", Pattern.CASE_INSENSITIVE),
            Pattern.compile("eval\\s*\\(", Pattern.CASE_INSENSITIVE),
            Pattern.compile("expression\\s*\\(", Pattern.CASE_INSENSITIVE),
            Pattern.compile("url\\s*\\(", Pattern.CASE_INSENSITIVE),
            Pattern.compile("<iframe[^>]*>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("<object[^>]*>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("<embed[^>]*>", Pattern.CASE_INSENSITIVE)
    };

    /**
     * 禁止实例化工具类。
     */
    private XssUtil() {
    }

    /**
     * 判断文本是否包含常见 XSS 攻击模式。
     *
     * @param value 待校验文本
     * @return 包含攻击模式时返回 true
     */
    public static boolean hasXss(String value) {
        if (value == null || value.isEmpty()) {
            return false;
        }
        for (Pattern pattern : PATTERNS) {
            if (pattern.matcher(value).find()) {
                return true;
            }
        }
        return false;
    }
}
