package com.hk.integration.item;

import com.hk.integration.HkIntegrationApplication;
import com.hk.integration.core.IntegrationExecutor;
import com.hk.integration.domain.IntegrationApiDefinition;
import com.hk.integration.domain.IntegrationLogRecord;
import com.hk.integration.domain.dto.IntegrationLogRecordDTO;
import com.hk.integration.enums.IntegrationDirection;
import com.hk.integration.enums.IntegrationOperationType;
import com.hk.integration.enums.IntegrationStatus;
import com.hk.integration.model.request.IntegrationOutboundRequest;
import com.hk.integration.model.response.IntegrationHandleResult;
import com.hk.integration.service.IntegrationApiDefinitionService;
import com.hk.integration.service.IntegrationLogRecordService;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 主动访问基础数据物料列表接口集成测试。
 *
 * @author hk
 * @date 2026-08-27 11:00:00
 */
@SpringBootTest(
        classes = HkIntegrationApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
                "spring.cloud.bootstrap.enabled=false",
                "spring.cloud.nacos.config.enabled=false",
                "spring.cloud.nacos.discovery.enabled=false",
                "spring.config.import=",
                "spring.datasource.dynamic.datasource.master.driver-class-name=com.mysql.cj.jdbc.Driver",
                "spring.datasource.dynamic.datasource.master.url=${HK_TEST_DB_URL:jdbc:mysql://localhost:3306/ry-cloud?useUnicode=true&characterEncoding=utf8&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=GMT%2B8}",
                "spring.datasource.dynamic.datasource.master.username=${HK_TEST_DB_USERNAME:root}",
                "spring.datasource.dynamic.datasource.master.password=${HK_TEST_DB_PASSWORD:password}",
                "mybatis.mapper-locations=classpath:mapper/**/*.xml"
        })
class ItemExternalApiAccessTest {

    /**
     * 基础数据服务渠道编码。
     */
    private static final String CHANNEL_CODE = "BASIC_DATA_LOCAL";

    /**
     * 物料列表接口编码。
     */
    private static final String API_CODE = "ITEM_LIST";

    @Resource
    private IntegrationApiDefinitionService apiDefinitionService;

    @Resource
    private IntegrationLogRecordService logRecordService;

    @Resource
    private IntegrationExecutor integrationExecutor;

    /**
     * 验证数据库接口配置能够驱动无鉴权物料列表访问并持久化请求日志。
     */
    @Test
    void shouldAccessBasicDataItemListWithoutAuthentication() {
        IntegrationApiDefinition definition = apiDefinitionService.findByCode(
                        CHANNEL_CODE,
                        API_CODE,
                        IntegrationDirection.OUTBOUND,
                        IntegrationOperationType.PULL)
                .orElseThrow(() -> new AssertionError(
                        "数据库缺少基础数据物料列表接口配置，请先执行配置 SQL"));
        LocalDateTime executeStartTime = LocalDateTime.now();

        IntegrationHandleResult result = integrationExecutor.execute(
                CHANNEL_CODE,
                API_CODE,
                createOutboundRequest());

        assertTrue(definition.isEnabled());
        assertEquals("GET", definition.getRequestMethod());
        assertEquals("/item/list", definition.getRequestPath());
        assertTrue(result.getRequestCount() > 0, "基础数据物料列表应至少返回一条数据");
        assertEquals(result.getRequestCount(), result.getSuccessCount());
        assertEquals(0, result.getFailCount());
        assertEquals("主动获取第三方接口完成", result.getMessage());
        assertLogStored(executeStartTime);
    }

    /**
     * 创建主动访问请求。
     *
     * @return 主动访问请求
     */
    private IntegrationOutboundRequest createOutboundRequest() {
        IntegrationOutboundRequest request = new IntegrationOutboundRequest();
        request.setPageNo(1);
        request.setPageSize(20);
        return request;
    }

    /**
     * 校验本次主动访问日志已经写入数据库。
     *
     * @param executeStartTime 本次访问开始时间
     */
    private void assertLogStored(LocalDateTime executeStartTime) {
        IntegrationLogRecordDTO query = new IntegrationLogRecordDTO();
        query.setChannelCode(CHANNEL_CODE);
        query.setApiCode(API_CODE);
        query.setDirection(IntegrationDirection.OUTBOUND);
        query.setStatus(IntegrationStatus.SUCCESS.name());
        query.setStartTimeStart(executeStartTime);
        List<IntegrationLogRecord> logRecords = logRecordService.selectIntegrationLogRecordList(query);

        assertFalse(logRecords.isEmpty(), "本次主动访问日志未写入 sys_integration_log");
        assertTrue(logRecords.stream().anyMatch(logRecord ->
                        IntegrationStatus.SKIPPED == logRecord.getAuthStatus()
                                && logRecord.getRequestCount() > 0
                                && logRecord.getEndTime() != null),
                "未找到无鉴权且已完成的物料列表访问日志");
    }

}
