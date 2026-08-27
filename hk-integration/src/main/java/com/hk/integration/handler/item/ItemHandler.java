package com.hk.integration.handler.item;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.basicdata.api.RemoteBasicDataCommonService;
import com.hk.basicdata.api.domain.dto.ItemDTO;
import com.hk.basicdata.api.domain.vo.ItemVO;
import com.hk.common.core.domain.R;
import com.hk.integration.core.AbstractIntegrationDataHandler;
import com.hk.integration.enums.IntegrationOperationType;
import com.hk.integration.model.context.IntegrationInboundContext;
import com.hk.integration.model.context.IntegrationOutboundContext;
import com.hk.integration.model.response.IntegrationHandleResult;
import com.hk.integration.model.response.IntegrationPageResult;
import com.hk.integration.spi.IntegrationInboundHandler;
import com.hk.integration.spi.IntegrationOutboundHandler;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;

/**
 * 基础数据物料对内接入和对外访问处理器。
 *
 * @author hk
 * @date 2026-08-27 13:00:00
 */
@Component
public class ItemHandler implements IntegrationInboundHandler, IntegrationOutboundHandler {

    /**
     * 基础数据服务渠道编码。
     */
    private static final String CHANNEL_CODE = "BASIC_DATA_LOCAL";

    /**
     * 物料列表接口编码。
     */
    private static final String API_CODE = "ITEM_LIST";

    private final ObjectMapper objectMapper;

    private final RemoteBasicDataCommonService remoteBasicDataCommonService;

    /**
     * 创建基础数据物料处理器。
     *
     * @param objectMapper                 JSON 处理器
     * @param remoteBasicDataCommonService 基础数据通用对象远程服务
     */
    public ItemHandler(
            ObjectMapper objectMapper,
            RemoteBasicDataCommonService remoteBasicDataCommonService) {
        this.objectMapper = objectMapper;
        this.remoteBasicDataCommonService = remoteBasicDataCommonService;
    }

    /**
     * 获取基础数据服务渠道编码。
     *
     * @return 基础数据服务渠道编码
     */
    @Override
    public String getChannelCode() {
        return CHANNEL_CODE;
    }

    /**
     * 获取物料列表接口编码。
     *
     * @return 物料列表接口编码
     */
    @Override
    public String getApiCode() {
        return API_CODE;
    }

    /**
     * 获取物料列表对外访问操作类型。
     *
     * @return 主动拉取操作类型
     */
    @Override
    public IntegrationOperationType getOperationType() {
        return IntegrationOperationType.PULL;
    }

    /**
     * 获取物料接口数据落地处理器。
     *
     * @return 当前物料接口不使用中间表，固定返回空
     */
    @Override
    public AbstractIntegrationDataHandler<?> getDataHandler() {
        return null;
    }

    /**
     * 接收并校验物料列表请求报文。
     *
     * @param context 对内接入上下文
     * @return 物料数据处理结果
     */
    @Override
    public IntegrationHandleResult handle(IntegrationInboundContext context) {
        int itemCount = countItems(context.getRequestBody());
        IntegrationHandleResult result = IntegrationHandleResult.success(itemCount);
        result.setMessage("物料数据接收成功");
        return result;
    }

    /**
     * 通过基础数据 Feign 接口查询物料列表。
     *
     * @param context 主动访问上下文
     * @return 物料分页结果
     */
    @Override
    public IntegrationPageResult<ItemVO> pull(IntegrationOutboundContext context) {
        ItemDTO query = objectMapper.convertValue(context.getRequest().getParameters(), ItemDTO.class);
        R<List<ItemVO>> response = remoteBasicDataCommonService.queryByDto(ItemDTO.class, query);
        if (response == null || R.isError(response)) {
            throw new IllegalStateException(response == null ? "基础数据物料接口无响应" : response.getMsg());
        }
        List<ItemVO> records = response.getData() == null ? Collections.emptyList() : response.getData();
        IntegrationPageResult<ItemVO> result = new IntegrationPageResult<>();
        result.setRecords(records);
        result.setPageNo(context.getRequest().getPageNo());
        result.setPageSize(context.getRequest().getPageSize());
        result.setTotal((long) records.size());
        result.setHasNext(false);
        return result;
    }

    /**
     * 解析请求报文并统计物料数量。
     *
     * @param requestBody 请求报文
     * @return 物料数量
     */
    private int countItems(String requestBody) {
        if (!StringUtils.hasText(requestBody)) {
            return 0;
        }
        try {
            JsonNode root = objectMapper.readTree(requestBody);
            if (root.isArray()) {
                return root.size();
            }
            if (root.path("rows").isArray()) {
                return root.path("rows").size();
            }
            if (root.path("data").isArray()) {
                return root.path("data").size();
            }
            return root.isObject() ? 1 : 0;
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("物料列表请求报文格式不正确", exception);
        }
    }
}
