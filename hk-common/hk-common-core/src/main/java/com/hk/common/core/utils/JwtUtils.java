package com.hk.common.core.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.core.constant.TokenConstants;
import com.hk.common.core.text.Convert;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.MacAlgorithm;

/**
 * Jwt tool class.
 *
 * <p>JJWT 0.12+ requires an explicit key object and uses a different parser API.
 * We normalize the configured secret into a fixed HS512-compatible key so the
 * existing token creation and parsing flow can continue to work.</p>
 */
public class JwtUtils
{
    private static final MacAlgorithm SIGNATURE_ALGORITHM = Jwts.SIG.HS512;

    public static String secret = TokenConstants.SECRET;

    /**
     * Create token from claims.
     *
     * @param claims claims payload
     * @return signed jwt token
     */
    public static String createToken(Map<String, Object> claims)
    {
        return Jwts.builder()
                .claims(claims)
                .signWith(getSigningKey(), SIGNATURE_ALGORITHM)
                .compact();
    }

    /**
     * Parse claims from token.
     *
     * @param token jwt token
     * @return claims payload
     */
    public static Claims parseToken(String token)
    {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public static String getUserKey(String token)
    {
        Claims claims = parseToken(token);
        return getValue(claims, SecurityConstants.USER_KEY);
    }

    public static String getUserKey(Claims claims)
    {
        return getValue(claims, SecurityConstants.USER_KEY);
    }

    public static String getUserId(String token)
    {
        Claims claims = parseToken(token);
        return getValue(claims, SecurityConstants.DETAILS_USER_ID);
    }

    public static String getUserId(Claims claims)
    {
        return getValue(claims, SecurityConstants.DETAILS_USER_ID);
    }

    public static String getUserName(String token)
    {
        Claims claims = parseToken(token);
        return getValue(claims, SecurityConstants.DETAILS_USERNAME);
    }

    public static String getUserName(Claims claims)
    {
        return getValue(claims, SecurityConstants.DETAILS_USERNAME);
    }

    public static String getValue(Claims claims, String key)
    {
        return Convert.toStr(claims.get(key), "");
    }

    private static SecretKey getSigningKey()
    {
        try
        {
            byte[] secretBytes = secret.getBytes(StandardCharsets.UTF_8);
            byte[] normalizedKey = MessageDigest.getInstance("SHA-512").digest(secretBytes);
            return new SecretKeySpec(normalizedKey, SIGNATURE_ALGORITHM.getId());
        }
        catch (Exception e)
        {
            throw new IllegalStateException("Failed to initialize JWT signing key", e);
        }
    }
}
