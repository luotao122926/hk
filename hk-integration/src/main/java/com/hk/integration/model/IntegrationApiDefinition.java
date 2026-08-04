package com.hk.integration.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.hk.common.core.web.domain.BaseEntity;
import com.hk.integration.enums.IntegrationDirection;
import com.hk.integration.enums.IntegrationParameterPosition;
import com.hk.integration.enums.IntegrationOperationType;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 第三方接口定义信息。
 *
 * @author hk
 * @date 2026-08-04 09:41:34
 */
@TableName(value = "sys_integration_api", autoResultMap = true)
public class IntegrationApiDefinition extends BaseEntity {

    /**
     * 第三方接口定义标识。
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 第三方系统编码。
     */
    private String channelCode;

    /**
     * 第三方系统名称。
     */
    private String channelName;

    /**
     * 第三方接口编码。
     */
    private String apiCode;

    /**
     * 第三方接口名称。
     */
    private String apiName;

    /**
     * 第三方接口调用方向。
     */
    private IntegrationDirection direction;

    /**
     * 主动访问操作类型。
     */
    private IntegrationOperationType operationType = IntegrationOperationType.PULL;

    /**
     * 第三方接口请求方式。
     */
    private String requestMethod;

    /**
     * 第三方接口请求路径。
     */
    private String requestPath;

    /**
     * 第三方系统基础地址。
     */
    private String baseUrl;

    /**
     * 请求头参数模板，Content-Type 也在此处配置。
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> requestHeaderParams = new LinkedHashMap<>();

    /**
     * 请求体参数模板。
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> requestBodyParams = new LinkedHashMap<>();

    /**
     * 是否分批访问第三方接口。
     */
    private boolean batchEnabled;

    /**
     * 分批参数放置位置。
     */
    private IntegrationParameterPosition batchParamPosition = IntegrationParameterPosition.BODY;

    /**
     * 批次序号参数名称。
     */
    private String batchNoParam = "pageNo";

    /**
     * 单批数量参数名称。
     */
    private String batchSizeParam = "pageSize";

    /**
     * 起始批次序号。
     */
    private Integer batchStartNo = 1;

    /**
     * 单批访问数据数量。
     */
    private Integer batchSize = 100;

    /**
     * 最大批次数。
     */
    private Integer maxBatchCount = 1000;

    /**
     * 连接超时时间，单位为毫秒。
     */
    private Integer connectTimeout = 5000;

    /**
     * 读取超时时间，单位为毫秒。
     */
    private Integer readTimeout = 30000;

    /**
     * 主动拉取接口执行顺序。
     */
    private Integer sortOrder = 0;

    /**
     * 接口是否启用。
     */
    private boolean enabled = true;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getChannelCode() {
        return channelCode;
    }

    public void setChannelCode(String channelCode) {
        this.channelCode = channelCode;
    }

    public String getChannelName() {
        return channelName;
    }

    public void setChannelName(String channelName) {
        this.channelName = channelName;
    }

    public String getApiCode() {
        return apiCode;
    }

    public void setApiCode(String apiCode) {
        this.apiCode = apiCode;
    }

    public String getApiName() {
        return apiName;
    }

    public void setApiName(String apiName) {
        this.apiName = apiName;
    }

    public IntegrationDirection getDirection() {
        return direction;
    }

    public void setDirection(IntegrationDirection direction) {
        this.direction = direction;
    }

    public IntegrationOperationType getOperationType() {
        return operationType;
    }

    public void setOperationType(IntegrationOperationType operationType) {
        this.operationType = operationType;
    }

    public String getRequestMethod() {
        return requestMethod;
    }

    public void setRequestMethod(String requestMethod) {
        this.requestMethod = requestMethod;
    }

    public String getRequestPath() {
        return requestPath;
    }

    public void setRequestPath(String requestPath) {
        this.requestPath = requestPath;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public Map<String, Object> getRequestHeaderParams() {
        return requestHeaderParams;
    }

    public void setRequestHeaderParams(Map<String, Object> requestHeaderParams) {
        this.requestHeaderParams = requestHeaderParams;
    }

    public Map<String, Object> getRequestBodyParams() {
        return requestBodyParams;
    }

    public void setRequestBodyParams(Map<String, Object> requestBodyParams) {
        this.requestBodyParams = requestBodyParams;
    }

    public boolean isBatchEnabled() {
        return batchEnabled;
    }

    public void setBatchEnabled(boolean batchEnabled) {
        this.batchEnabled = batchEnabled;
    }

    public IntegrationParameterPosition getBatchParamPosition() {
        return batchParamPosition;
    }

    public void setBatchParamPosition(IntegrationParameterPosition batchParamPosition) {
        this.batchParamPosition = batchParamPosition;
    }

    public String getBatchNoParam() {
        return batchNoParam;
    }

    public void setBatchNoParam(String batchNoParam) {
        this.batchNoParam = batchNoParam;
    }

    public String getBatchSizeParam() {
        return batchSizeParam;
    }

    public void setBatchSizeParam(String batchSizeParam) {
        this.batchSizeParam = batchSizeParam;
    }

    public Integer getBatchStartNo() {
        return batchStartNo;
    }

    public void setBatchStartNo(Integer batchStartNo) {
        this.batchStartNo = batchStartNo;
    }

    public Integer getBatchSize() {
        return batchSize;
    }

    public void setBatchSize(Integer batchSize) {
        this.batchSize = batchSize;
    }

    public Integer getMaxBatchCount() {
        return maxBatchCount;
    }

    public void setMaxBatchCount(Integer maxBatchCount) {
        this.maxBatchCount = maxBatchCount;
    }

    public Integer getConnectTimeout() {
        return connectTimeout;
    }

    public void setConnectTimeout(Integer connectTimeout) {
        this.connectTimeout = connectTimeout;
    }

    public Integer getReadTimeout() {
        return readTimeout;
    }

    public void setReadTimeout(Integer readTimeout) {
        this.readTimeout = readTimeout;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
