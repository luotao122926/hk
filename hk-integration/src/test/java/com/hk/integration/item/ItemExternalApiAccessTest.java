package com.hk.integration.item;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.integration.auth.IntegrationAuthService;
import com.hk.integration.core.IntegrationOutboundExecutor;
import com.hk.integration.core.IntegrationStagingDispatcher;
import com.hk.integration.core.IntegrationStrategyRegistry;
import com.hk.integration.enums.IntegrationDirection;
import com.hk.integration.enums.IntegrationOperationType;
import com.hk.integration.domain.IntegrationApiDefinition;
import com.hk.integration.domain.IntegrationLogRecord;
import com.hk.integration.model.context.IntegrationOutboundContext;
import com.hk.integration.model.request.IntegrationAssembledRequest;
import com.hk.integration.model.request.IntegrationOutboundRequest;
import com.hk.integration.model.response.IntegrationHandleResult;
import com.hk.integration.model.response.IntegrationPageResult;
import com.hk.integration.service.IntegrationApiDefinitionService;
import com.hk.integration.service.IntegrationAuthDefinitionService;
import com.hk.integration.service.IntegrationLogRecordService;
import com.hk.integration.spi.IntegrationOutboundHandler;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Item 第三方接口主动接入测试。
 *
 * @author hk
 * @date 2026-08-26 16:30:35
 */
@ExtendWith(MockitoExtension.class)
class ItemExternalApiAccessTest {

    /**
     * 第三方系统编码。
     */
    private static final String CHANNEL_CODE = "EXTERNAL_ERP";

    /**
     * 第三方 Item 接口编码。
     */
    private static final String API_CODE = "ITEM_LIST";

    /**
     * 测试 API Key。
     */
    private static final String API_KEY = "item-test-key";

    /**
     * 测试物料编码。
     */
    private static final String MATERIAL_CODE = "ITEM-001";

    /**
     * 第三方接口定义服务。
     */
    @Mock
    private IntegrationApiDefinitionService apiDefinitionService;

    /**
     * 第三方接口鉴权配置服务。
     */
    @Mock
    private IntegrationAuthDefinitionService authDefinitionService;

    /**
     * 第三方接口访问日志服务。
     */
    @Mock
    private IntegrationLogRecordService logRecordService;

    /**
     * 第三方接口鉴权服务。
     */
    @Mock
    private IntegrationAuthService authService;

    /**
     * 本地第三方 Item 模拟服务。
     */
    private HttpServer itemApiServer;

    /**
     * 模拟服务实际接收的 API Key。
     */
    private final AtomicReference<String> receivedApiKey = new AtomicReference<>();

    /**
     * 模拟服务实际接收的物料编码。
     */
    private final AtomicReference<String> receivedMaterialCode = new AtomicReference<>();

    /**
     * 启动本地第三方 Item 模拟服务。
     *
     * @throws IOException 模拟服务启动失败时抛出
     */
    @BeforeEach
    void startItemApiServer() throws IOException {
        itemApiServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        itemApiServer.createContext("/external/item/list", this::handleItemListRequest);
        itemApiServer.start();
    }

    /**
     * 停止本地第三方 Item 模拟服务。
     */
    @AfterEach
    void stopItemApiServer() {
        if (itemApiServer != null) {
            itemApiServer.stop(0);
        }
    }

    /**
     * 验证集成执行器能够携带鉴权信息和查询条件访问第三方 Item 接口。
     */
    @Test
    void shouldAccessExternalItemApi() {
        IntegrationApiDefinition definition = createApiDefinition();
        IntegrationAssembledRequest assembledRequest = createAssembledRequest();
        IntegrationOutboundRequest outboundRequest = createOutboundRequest();
        when(apiDefinitionService.findByCode(
                CHANNEL_CODE,
                API_CODE,
                IntegrationDirection.OUTBOUND,
                IntegrationOperationType.PULL)).thenReturn(Optional.of(definition));
        when(authDefinitionService.findByChannel(CHANNEL_CODE, IntegrationDirection.OUTBOUND))
                .thenReturn(Optional.empty());
        when(apiDefinitionService.buildRequest(
                eq(definition), anyMap(), isNull(), isNull(), isNull())).thenReturn(assembledRequest);

        ItemExternalApiHandler itemHandler = new ItemExternalApiHandler();
        IntegrationStrategyRegistry registry = new IntegrationStrategyRegistry(
                List.of(), List.of(itemHandler), List.of());
        IntegrationOutboundExecutor executor = new IntegrationOutboundExecutor(
                apiDefinitionService,
                authDefinitionService,
                logRecordService,
                authService,
                registry,
                new IntegrationStagingDispatcher(),
                Runnable::run);

        IntegrationHandleResult result = executor.execute(CHANNEL_CODE, API_CODE, outboundRequest);

        assertEquals(1, result.getRequestCount());
        assertEquals(1, result.getSuccessCount());
        assertEquals(0, result.getFailCount());
        assertEquals("主动获取第三方接口完成", result.getMessage());
        assertEquals(API_KEY, receivedApiKey.get());
        assertEquals(MATERIAL_CODE, receivedMaterialCode.get());
        verify(authService).applyOutboundAuth(isNull(), eq(definition), eq(assembledRequest));
        verify(logRecordService).save(any(IntegrationLogRecord.class));
    }

    /**
     * 创建测试用第三方 Item 接口定义。
     *
     * @return 第三方 Item 接口定义
     */
    private IntegrationApiDefinition createApiDefinition() {
        IntegrationApiDefinition definition = new IntegrationApiDefinition();
        definition.setChannelCode(CHANNEL_CODE);
        definition.setChannelName("外部 ERP");
        definition.setApiCode(API_CODE);
        definition.setApiName("物料列表");
        definition.setDirection(IntegrationDirection.OUTBOUND);
        definition.setOperationType(IntegrationOperationType.PULL);
        definition.setRequestMethod("GET");
        definition.setBaseUrl("http://127.0.0.1:" + itemApiServer.getAddress().getPort());
        definition.setRequestPath("/external/item/list");
        definition.setEnabled(true);
        return definition;
    }

    /**
     * 创建测试用组装请求。
     *
     * @return 已组装请求
     */
    private IntegrationAssembledRequest createAssembledRequest() {
        IntegrationAssembledRequest request = new IntegrationAssembledRequest();
        request.getHeaders().put("X-API-Key", API_KEY);
        return request;
    }

    /**
     * 创建测试用主动访问请求。
     *
     * @return 主动访问请求
     */
    private IntegrationOutboundRequest createOutboundRequest() {
        IntegrationOutboundRequest request = new IntegrationOutboundRequest();
        request.setParameters(Map.of("materialCode", MATERIAL_CODE));
        return request;
    }

    /**
     * 处理模拟的第三方 Item 列表请求。
     *
     * @param exchange HTTP 请求交换对象
     * @throws IOException 响应写入失败时抛出
     */
    private void handleItemListRequest(HttpExchange exchange) throws IOException {
        receivedApiKey.set(exchange.getRequestHeaders().getFirst("X-API-Key"));
        receivedMaterialCode.set(UriComponentsBuilder.fromUri(exchange.getRequestURI())
                .build()
                .getQueryParams()
                .getFirst("materialCode"));
        byte[] responseBody = ("{\"code\":200,\"rows\":[{\"id\":1,"
                + "\"materialCode\":\"ITEM-001\",\"materialName\":\"测试物料\"}],\"total\":1}")
                .getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", MediaType.APPLICATION_JSON_VALUE);
        exchange.sendResponseHeaders(200, responseBody.length);
        try (var outputStream = exchange.getResponseBody()) {
            outputStream.write(responseBody);
        }
    }

    /**
     * 测试用 Item 第三方接口主动访问处理器。
     *
     * @author hk
     * @date 2026-08-26 16:30:35
     */
    private static class ItemExternalApiHandler implements IntegrationOutboundHandler {

        /**
         * 第三方 Item 响应解析器。
         */
        private final ObjectMapper objectMapper = new ObjectMapper();

        /**
         * 获取第三方系统编码。
         *
         * @return 第三方系统编码
         */
        @Override
        public String getChannelCode() {
            return CHANNEL_CODE;
        }

        /**
         * 获取第三方 Item 接口编码。
         *
         * @return 第三方 Item 接口编码
         */
        @Override
        public String getApiCode() {
            return API_CODE;
        }

        /**
         * 获取主动访问操作类型。
         *
         * @return 主动拉取操作类型
         */
        @Override
        public IntegrationOperationType getOperationType() {
            return IntegrationOperationType.PULL;
        }

        /**
         * 访问第三方 Item 列表接口并转换分页结果。
         *
         * @param context 主动访问上下文
         * @return 第三方 Item 分页结果
         */
        @Override
        public IntegrationPageResult<JsonNode> pull(IntegrationOutboundContext context) {
            URI requestUri = buildRequestUri(context);
            String responseBody = RestClient.create()
                    .get()
                    .uri(requestUri)
                    .headers(headers -> context.getAssembledRequest().getHeaders().forEach(headers::set))
                    .retrieve()
                    .body(String.class);
            JsonNode response = parseResponse(responseBody);
            List<JsonNode> records = new ArrayList<>();
            if (response != null && response.path("rows").isArray()) {
                response.path("rows").forEach(records::add);
            }
            IntegrationPageResult<JsonNode> result = new IntegrationPageResult<>();
            result.setRecords(records);
            result.setPageNo(context.getRequest().getPageNo());
            result.setPageSize(context.getRequest().getPageSize());
            result.setTotal(response == null ? 0L : response.path("total").asLong());
            result.setHasNext(false);
            return result;
        }

        /**
         * 将第三方 Item 响应文本解析为 JSON 节点。
         *
         * @param responseBody 第三方 Item 响应文本
         * @return 第三方 Item 响应节点
         */
        private JsonNode parseResponse(String responseBody) {
            try {
                return objectMapper.readTree(responseBody);
            } catch (IOException exception) {
                throw new IllegalStateException("第三方 Item 接口响应格式不正确", exception);
            }
        }

        /**
         * 根据接口定义和业务参数构建第三方 Item 请求地址。
         *
         * @param context 主动访问上下文
         * @return 第三方 Item 请求地址
         */
        private URI buildRequestUri(IntegrationOutboundContext context) {
            IntegrationApiDefinition definition = context.getApiDefinition();
            Object materialCode = context.getRequest().getParameters().get("materialCode");
            return UriComponentsBuilder
                    .fromUriString(definition.getBaseUrl() + definition.getRequestPath())
                    .queryParam("materialCode", materialCode)
                    .build()
                    .encode()
                    .toUri();
        }
    }
}
