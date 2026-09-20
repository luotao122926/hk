package com.hk.job.core.util;

import com.hk.common.core.web.domain.AjaxResult;
import com.hk.job.core.constant.Const;
import com.hk.job.core.openapi.executor.ExecutorBiz;
import com.hk.job.core.openapi.executor.dto.LogData;
import com.hk.job.core.openapi.executor.dto.LogRequest;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Job HTTP 动态代理客户端测试。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
class JobHttpClientTest {

    /**
     * 测试 HTTP 服务。
     */
    private HttpServer server;

    /**
     * 停止测试 HTTP 服务。
     */
    @AfterEach
    void stopServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    /**
     * 验证方法路由、固定请求头和泛型响应反序列化。
     *
     * @throws IOException 启动或调用测试 HTTP 服务失败时抛出
     */
    @Test
    void deserializesGenericResponseAndSendsProtocolHeaders() throws IOException {
        AtomicReference<String> requestBody = new AtomicReference<>();
        AtomicReference<String> accessToken = new AtomicReference<>();
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/log", exchange -> respondToLogRequest(exchange, requestBody, accessToken));
        server.start();

        ExecutorBiz client = JobHttpClient.create()
                .url("http://127.0.0.1:" + server.getAddress().getPort())
                .timeout(3000)
                .header(Const.JOB_ACCESS_TOKEN, "test-token")
                .proxy(ExecutorBiz.class);

        AjaxResult<LogData> result = client.log(new LogRequest(12L, 34L, 5));

        assertEquals(200, result.getCode());
        assertInstanceOf(LogData.class, result.getData());
        assertEquals(5, result.getData().getFromLineNum());
        assertEquals(8, result.getData().getToLineNum());
        assertEquals("test-token", accessToken.get());
        assertTrue(requestBody.get().contains("\"logId\":12"));
    }

    /**
     * 记录协议请求并返回包含泛型日志数据的响应。
     *
     * @param exchange HTTP 交换对象
     * @param requestBody 请求体记录器
     * @param accessToken 访问令牌记录器
     * @throws IOException 读取请求或写入响应失败时抛出
     */
    private void respondToLogRequest(HttpExchange exchange, AtomicReference<String> requestBody,
                                     AtomicReference<String> accessToken) throws IOException {
        requestBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
        accessToken.set(exchange.getRequestHeaders().getFirst(Const.JOB_ACCESS_TOKEN));
        byte[] response = ("{\"code\":200,\"msg\":\"Success\",\"data\":{"
                + "\"fromLineNum\":5,\"toLineNum\":8,\"logContent\":\"done\",\"isEnd\":true}}")
                .getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json;charset=UTF-8");
        exchange.sendResponseHeaders(200, response.length);
        exchange.getResponseBody().write(response);
        exchange.close();
    }
}
