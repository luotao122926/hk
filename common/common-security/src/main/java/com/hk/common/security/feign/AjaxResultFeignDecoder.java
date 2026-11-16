package com.hk.common.security.feign;

import com.hk.common.core.web.domain.AjaxResult;
import feign.FeignException;
import feign.Response;
import feign.Types;
import feign.codec.Decoder;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.lang.reflect.Type;

/**
 * AjaxResult 泛型响应解码器。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
public class AjaxResultFeignDecoder implements Decoder {

    private final ObjectMapper objectMapper;

    private final Decoder delegate;

    /**
     * 创建 AjaxResult 泛型响应解码器。
     *
     * @param objectMapper Jackson 对象转换器
     * @param delegate     非 AjaxResult 响应的默认解码器
     */
    public AjaxResultFeignDecoder(ObjectMapper objectMapper, Decoder delegate) {
        this.objectMapper = objectMapper;
        this.delegate = delegate;
    }

    /**
     * 根据 Feign 方法声明的完整泛型类型解码响应。
     *
     * @param response Feign 响应
     * @param type     方法声明的返回类型
     * @return 解码后的响应对象
     * @throws IOException    响应读取或 JSON 反序列化失败时抛出
     * @throws FeignException Feign 响应处理失败时抛出
     */
    @Override
    public Object decode(Response response, Type type) throws IOException, FeignException {
        if (!AjaxResult.class.equals(Types.getRawType(type))) {
            return delegate.decode(response, type);
        }
        if (response.body() == null) {
            return null;
        }
        JavaType javaType = objectMapper.getTypeFactory().constructType(type);
        return objectMapper.readValue(response.body().asInputStream(), javaType);
    }
}
