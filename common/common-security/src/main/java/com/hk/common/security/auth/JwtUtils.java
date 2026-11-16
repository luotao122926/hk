package com.hk.common.security.auth;

import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.core.constant.TokenConstants;
import com.hk.common.core.utils.text.Convert;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.MacAlgorithm;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;

/**
 * JWT 工具类。
 *
 * <p>JJWT 0.12 及以上版本要求显式提供密钥对象，并采用不同的解析器 API。
 * 将配置的密钥标准化为固定且兼容 HS512 的密钥，以兼容现有令牌创建和解析流程。</p>
 *
 * @author hk
 * @date 2026-08-26 11:08:39
 */
public class JwtUtils {
    private static final MacAlgorithm SIGNATURE_ALGORITHM = Jwts.SIG.HS512;

    private static final String JCA_ALGORITHM = "HmacSHA512";

    public static String secret = TokenConstants.SECRET;

    /**
     * 根据声明载荷创建令牌。
     *
     * @param claims 声明载荷
     * @return 已签名的 JWT 令牌
     */
    public static String createToken(Map<String, Object> claims) {
        return Jwts.builder()
                .claims(claims)
                .signWith(getSigningKey(), SIGNATURE_ALGORITHM)
                .compact();
    }

    /**
     * 从令牌中解析声明载荷。
     *
     * @param token JWT 令牌
     * @return 声明载荷
     */
    public static Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public static String getUserKey(String token) {
        Claims claims = parseToken(token);
        return getValue(claims, SecurityConstants.USER_KEY);
    }

    public static String getUserKey(Claims claims) {
        return getValue(claims, SecurityConstants.USER_KEY);
    }

    public static String getUserId(String token) {
        Claims claims = parseToken(token);
        return getValue(claims, SecurityConstants.DETAILS_USER_ID);
    }

    public static String getUserId(Claims claims) {
        return getValue(claims, SecurityConstants.DETAILS_USER_ID);
    }

    public static String getUserName(String token) {
        Claims claims = parseToken(token);
        return getValue(claims, SecurityConstants.DETAILS_USERNAME);
    }

    public static String getUserName(Claims claims) {
        return getValue(claims, SecurityConstants.DETAILS_USERNAME);
    }

    public static String getValue(Claims claims, String key) {
        return Convert.toStr(claims.get(key), "");
    }

    private static SecretKey getSigningKey() {
        try {
            byte[] secretBytes = secret.getBytes(StandardCharsets.UTF_8);
            byte[] normalizedKey = MessageDigest.getInstance("SHA-512").digest(secretBytes);
            return new SecretKeySpec(normalizedKey, JCA_ALGORITHM);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to initialize JWT signing key", e);
        }
    }
}
