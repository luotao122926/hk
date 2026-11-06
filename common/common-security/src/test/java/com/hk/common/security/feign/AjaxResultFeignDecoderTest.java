package com.hk.common.security.feign;

import com.hk.common.core.web.domain.AjaxResult;
import com.hk.system.api.model.LoginUser;
import com.hk.system.api.RemoteUserService;
import com.hk.system.api.user.domain.vo.UserVO;
import feign.Request;
import feign.Response;
import feign.codec.Decoder;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * AjaxResult Feign 泛型响应解码器测试。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
class AjaxResultFeignDecoderTest {

    /**
     * 基础认证账号按真实 Feign 契约解码，不误作完整登录上下文。
     *
     * @throws Exception 响应解码失败时抛出
     */
    @Test
    void decodesBasicAccountUsingRemoteUserContract() throws Exception {
        AjaxResultFeignDecoder decoder = new AjaxResultFeignDecoder(JsonMapper.builder().build(),
                (response, type) -> null);
        Type returnType = RemoteUserService.class.getMethod("getLoginAccount", String.class, String.class)
                .getGenericReturnType();
        Response response = Response.builder().status(200).reason("OK")
                .headers(Map.of("Content-Type", List.of("application/json")))
                .request(Request.create(Request.HttpMethod.GET, "http://localhost/user/login-account/tester",
                        Map.of(), (byte[]) null, StandardCharsets.UTF_8))
                .body("{\"code\":200,\"msg\":\"操作成功\",\"data\":{\"id\":2,\"userName\":\"tester\","
                        + "\"password\":\"encoded-password\",\"status\":\"0\",\"delFlag\":\"0\"}}", StandardCharsets.UTF_8)
                .build();
        AjaxResult<?> result = (AjaxResult<?>) decoder.decode(response, returnType);
        assertThat(result.getData()).isInstanceOf(UserVO.class);
        UserVO account = (UserVO) result.getData();
        assertThat(account.getId()).isEqualTo(2L);
        assertThat(account.getPassword()).isEqualTo("encoded-password");
    }

    /**
     * 验证登录用户数据按照 Feign 方法声明的泛型类型完成反序列化。
     *
     * @throws Exception 响应解码失败时抛出
     */
    @Test
    void decodesLoginUserUsingDeclaredGenericType() throws Exception {
        Decoder delegate = (response, type) -> null;
        AjaxResultFeignDecoder decoder = new AjaxResultFeignDecoder(JsonMapper.builder().build(), delegate);
        Type returnType = GenericResponseApi.class.getMethod("loginUser").getGenericReturnType();
        Response response = Response.builder()
                .status(200)
                .reason("OK")
                .headers(Map.of("Content-Type", List.of("application/json")))
                .request(Request.create(Request.HttpMethod.GET, "http://localhost/user/info/admin",
                        Map.of(), (byte[]) null, StandardCharsets.UTF_8))
                .body("{\"code\":200,\"msg\":\"操作成功\",\"data\":{\"userid\":1,\"username\":\"admin\"}}",
                        StandardCharsets.UTF_8)
                .build();

        Object decoded = decoder.decode(response, returnType);

        assertThat(decoded).isInstanceOf(AjaxResult.class);
        AjaxResult<?> result = (AjaxResult<?>) decoded;
        assertThat(result.getData()).isInstanceOf(LoginUser.class);
        LoginUser loginUser = (LoginUser) result.getData();
        assertThat(loginUser.getUserid()).isEqualTo(1L);
        assertThat(loginUser.getUsername()).isEqualTo("admin");
    }

    /**
     * 定义用于获取完整泛型返回类型的测试接口。
     */
    private interface GenericResponseApi {

        /**
         * 返回登录用户响应。
         *
         * @return 登录用户响应
         */
        AjaxResult<LoginUser> loginUser();
    }
}
