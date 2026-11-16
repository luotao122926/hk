package com.hk.integration.model.staging;

import com.hk.integration.domain.IntegrationApiDefinition;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 第三方接口中间表处理载荷。
 *
 * @author hk
 * @date 2026-08-04 18:00:00
 */
@Data
public class IntegrationStagingPayload {

    /**
     * 第三方接口定义。
     */
    private IntegrationApiDefinition apiDefinition;

    /**
     * 当前入站请求体，仅用于本次数据转换。
     */
    private String requestBody;

    /**
     * 主动拉取返回的数据列表。
     */
    private List<?> records = new ArrayList<>();
}
