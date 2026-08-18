package com.hk.integration.model.dto;

import com.hk.common.core.web.domain.BaseDTO;
import com.hk.integration.enums.IntegrationDirection;
import com.hk.integration.enums.IntegrationOperationType;
import com.hk.integration.enums.IntegrationParameterPosition;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 第三方接口定义请求数据传输对象。
 *
 * @author hk
 * @date 2026-08-17 16:30:00
 */
@Getter
@Setter
public class IntegrationApiDefinitionDTO extends BaseDTO {

    /**
     * 接口定义标识。
     */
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
     * 接口编码。
     */
    private String apiCode;

    /**
     * 接口名称。
     */
    private String apiName;

    /**
     * 接口调用方向。
     */
    private IntegrationDirection direction;

    /**
     * 主动访问操作类型。
     */
    private IntegrationOperationType operationType = IntegrationOperationType.PULL;

    /**
     * HTTP 请求方式。
     */
    private String requestMethod;

    /**
     * 接口请求路径。
     */
    private String requestPath;

    /**
     * 第三方系统基础地址。
     */
    private String baseUrl;

    /**
     * 请求头参数模板。
     */
    private Map<String, Object> requestHeaderParams = new LinkedHashMap<>();

    /**
     * 请求体参数模板。
     */
    private Map<String, Object> requestBodyParams = new LinkedHashMap<>();

    /**
     * 是否启用分批访问。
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
     * 主动拉取执行顺序。
     */
    private Integer sortOrder = 0;

    /**
     * 是否启用接口。
     */
    private boolean enabled = true;

    /**
     * 创建者账号。
     */
    private String createBy;

    /**
     * 创建时间。
     */
    private Date createTime;

    /**
     * 更新者账号。
     */
    private String updateBy;

    /**
     * 更新时间。
     */
    private Date updateTime;

    /**
     * 备注信息。
     */
    private String remark;
}
