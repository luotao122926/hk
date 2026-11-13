package com.hk.common.core.utils.codec;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * 摘要计算工具。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
public final class DigestUtils {

    /**
     * MD5 摘要算法名称。
     */
    private static final String MD5 = "MD5";

    /**
     * 禁止实例化工具类。
     */
    private DigestUtils() {
    }

    /**
     * 计算字符串的 UTF-8 MD5 十六进制摘要。
     *
     * @param value 待计算字符串
     * @return 小写十六进制摘要
     * @throws IllegalArgumentException 字符串为空时抛出
     */
    public static String md5Hex(String value) {
        if (value == null) {
            throw new IllegalArgumentException("待计算字符串不能为空");
        }
        try {
            MessageDigest digest = MessageDigest.getInstance(MD5);
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("当前运行环境不支持 MD5 算法", exception);
        }
    }
}
