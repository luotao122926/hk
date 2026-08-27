package com.hk.integration.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.hk.common.core.web.domain.BaseEntity;
import com.hk.integration.enums.IntegrationDirection;
import com.hk.integration.enums.IntegrationOperationType;
import com.hk.integration.enums.IntegrationParameterPosition;
import lombok.Getter;
import lombok.Setter;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 第三方接口定义实体。
 *
 * @author hk
 * @date 2026-08-27 09:38:13
 */
@Getter
@Setter
@TableName(value = "sys_integration_api", autoResultMap = true)
public class IntegrationApiDefinition extends BaseEntity {

    /**
     * 序列化版本标识。
     */
    private static final long serialVersionUID = 1L;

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
}
